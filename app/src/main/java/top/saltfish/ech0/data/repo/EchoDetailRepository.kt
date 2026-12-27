package top.saltfish.ech0.data.repo

import android.content.Context
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import top.saltfish.ech0.data.CreateCommentDto
import top.saltfish.ech0.data.DiskCache
import top.saltfish.ech0.data.Ech0Api
import top.saltfish.ech0.data.Ech0Store
import top.saltfish.ech0.data.Echo
import top.saltfish.ech0.data.PublicComment
import top.saltfish.ech0.data.isCancellationLike
import top.saltfish.ech0.data.rememberRemoteServerVersion
import top.saltfish.ech0.data.rethrowCancellationLike
import top.saltfish.ech0.data.userMessage

/** 说说详情的数据来源：本站帖子或友链远端实例帖子 */
sealed interface EchoDetailTarget {
    val echoId: String

    /** 详情缓存 key（磁盘缓存） */
    val cacheKey: String

    /** 评论草稿 key（Ech0Store 草稿按此隔离） */
    val draftKey: String

    /** 从卡片评论入口进入时的自动聚焦 key */
    val focusKey: String

    data class Local(override val echoId: String) : EchoDetailTarget {
        override val cacheKey: String get() = "local:$echoId"
        override val draftKey: String get() = "local:$echoId"
        override val focusKey: String get() = "local:$echoId"
    }

    data class Remote(val sourceUrl: String, override val echoId: String) : EchoDetailTarget {
        val base: String get() = sourceUrl.trimEnd('/')
        override val cacheKey: String get() = "remote:$base:$echoId"
        override val draftKey: String get() = "remote:$sourceUrl:$echoId"
        override val focusKey: String get() = "remote:$base:$echoId"
        val pageUrl: String get() = "$base/echo/$echoId"
    }
}

/** 一次详情加载的结果；comments 为 null 表示评论拉取失败（保留缓存/空态） */
data class DetailFetch(
    val echo: Echo,
    val comments: List<PublicComment>?,
    val serverName: String? = null,
    val serverLogo: String? = null,
    val serverVersion: String? = null
)

/** 详情页数据访问：缓存、并行请求、远端实例信息解析，供本地/友链共用 */
object EchoDetailRepository {

    fun loadCache(context: Context, target: EchoDetailTarget): DiskCache.DetailCache? =
        DiskCache.loadDetail(context, target.cacheKey)

    /**
     * 正文与其他信息并行拉取；正文失败向上抛出，评论/实例信息失败只降级为空。
     * 请求期间切换了实例时返回 null（丢弃旧实例结果）。
     */
    suspend fun fetch(target: EchoDetailTarget): DetailFetch? = when (target) {
        is EchoDetailTarget.Local -> {
            val requestBase = Ech0Api.base()
            val (echo, comments) = coroutineScope {
                val echoDeferred = async { Ech0Api.echoById(target.echoId) }
                val commentsDeferred = async {
                    runCatching { Ech0Api.comments(target.echoId) }
                        .rethrowCancellationLike()
                        .getOrNull()
                }
                echoDeferred.await() to commentsDeferred.await()
            }
            if (requestBase != Ech0Api.base()) {
                null
            } else {
                DetailFetch(echo = echo, comments = comments)
            }
        }

        is EchoDetailTarget.Remote -> {
            val base = target.base
            val (echo, info, comments) = coroutineScope {
                val echoDeferred = async { Ech0Api.remoteEchoDetail(base, target.echoId) }
                val infoDeferred = async {
                    runCatching { Ech0Api.remoteConnect(base) }
                        .rethrowCancellationLike()
                        .getOrNull()
                }
                val commentsDeferred = async {
                    runCatching { Ech0Api.remoteComments(base, target.echoId) }
                        .rethrowCancellationLike()
                        .getOrNull()
                }
                Triple(echoDeferred.await(), infoDeferred.await(), commentsDeferred.await())
            }
            val resolvedLogo = info?.logo?.takeIf { it.isNotBlank() }
                ?.let { logo -> Ech0Api.resolveUrlWithBase(base, logo) }
            val remoteVersion = info?.version?.takeIf { it.isNotBlank() }
            if (remoteVersion != null) rememberRemoteServerVersion(base, remoteVersion)
            DetailFetch(
                echo = echo,
                comments = comments,
                serverName = info?.server_name,
                serverLogo = resolvedLogo,
                serverVersion = remoteVersion
            )
        }
    }

    suspend fun saveCache(
        context: Context,
        target: EchoDetailTarget,
        echo: Echo,
        comments: List<PublicComment>,
        serverName: String = "",
        serverLogo: String? = null
    ) {
        DiskCache.saveDetail(
            context,
            target.cacheKey,
            DiskCache.DetailCache(
                savedAt = System.currentTimeMillis(),
                echo = echo,
                comments = comments,
                serverName = if (target is EchoDetailTarget.Remote) serverName else "",
                serverLogo = if (target is EchoDetailTarget.Remote) serverLogo else null
            )
        )
    }
}

sealed interface CommentSubmitOutcome {
    data class Success(val status: String) : CommentSubmitOutcome
    data class Closed(val remote: Boolean) : CommentSubmitOutcome
    data class Failure(val message: String) : CommentSubmitOutcome
}

/** 表单 token 过期 / 蜜罐「过快」错误可以刷新后重试一次 */
internal fun isRetryableCommentTokenError(message: String): Boolean =
    message.contains("过快") || message.contains("失效") ||
        message.contains("过期") || message.contains("token", ignoreCase = true)

/**
 * 评论提交：本站与友链共用同一套流程
 * 表单 → 关闭检查 → 验证码 → 蜜罐等待 → 提交；token 过期自动刷新重试一次。
 */
object CommentSubmitter {
    suspend fun submit(
        target: EchoDetailTarget,
        parentId: String?,
        nickname: String,
        email: String,
        website: String,
        content: String,
        onHint: (String) -> Unit
    ): CommentSubmitOutcome {
        for (attempt in 0..1) {
            try {
                val formStarted = System.currentTimeMillis()
                val form = when (target) {
                    is EchoDetailTarget.Local -> Ech0Api.commentsForm(target.echoId)
                    is EchoDetailTarget.Remote -> Ech0Api.remoteCommentsForm(target.base, target.echoId)
                }
                if (!form.enable_comment) {
                    return CommentSubmitOutcome.Closed(target is EchoDetailTarget.Remote)
                }
                val captchaToken = if (form.captcha_enabled && !form.captcha_api_endpoint.isNullOrBlank()) {
                    onHint("正在完成验证码…")
                    when (target) {
                        is EchoDetailTarget.Local -> Ech0Api.solveCaptcha(form.captcha_api_endpoint)
                        is EchoDetailTarget.Remote ->
                            Ech0Api.solveRemoteCaptcha(target.base, form.captcha_api_endpoint)
                    }
                } else {
                    null
                }
                // token 的签发时间在服务端，本地等待要多留一点余量，避免网络延迟导致「提交过快」
                val waitMs = form.min_submit_ms - (System.currentTimeMillis() - formStarted)
                if (waitMs > 0) delay(waitMs + 700)

                if (target is EchoDetailTarget.Local) Ech0Store.setCommentEmail(email)
                val dto = CreateCommentDto(
                    echo_id = target.echoId,
                    parent_id = parentId,
                    nickname = nickname.ifBlank { "游客" },
                    email = email,
                    website = website.ifBlank { null },
                    content = content,
                    form_token = form.form_token,
                    captcha_token = captchaToken
                )
                val result = when (target) {
                    is EchoDetailTarget.Local -> Ech0Api.postComment(dto)
                    is EchoDetailTarget.Remote -> Ech0Api.remotePostComment(target.base, dto)
                }
                return CommentSubmitOutcome.Success(result.status)
            } catch (e: Exception) {
                if (e.isCancellationLike()) throw e
                val message = e.userMessage()
                if (!isRetryableCommentTokenError(message) || attempt == 1) {
                    return CommentSubmitOutcome.Failure(message)
                }
                onHint("表单已刷新，正在重试…")
                delay(300)
            }
        }
        return CommentSubmitOutcome.Failure("评论失败，请稍后重试")
    }
}
