package top.saltfish.ech0.data.api

import java.io.File
import java.security.MessageDigest
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject
import top.saltfish.ech0.data.*
import top.saltfish.ech0.data.api.ApiCore.executePublic
import top.saltfish.ech0.data.api.ApiCore.executePublicUnit
import top.saltfish.ech0.data.api.ApiCore.json
import top.saltfish.ech0.data.api.ApiCore.jsonBody
import top.saltfish.ech0.data.api.ApiCore.solveCaptchaAt
import top.saltfish.ech0.data.net.HttpClients
import top.saltfish.ech0.data.net.await
import top.saltfish.ech0.data.net.bodyText
import top.saltfish.ech0.data.repo.SiteStore

internal object RemoteApi {

/** 拉取远端实例时间线（Hub 聚合用） */
    suspend fun remoteEchoPage(remoteBase: String, page: Int, pageSize: Int): PageResult<Echo> {
        val body = """{"page":$page,"pageSize":$pageSize}"""
        return executePublic(
            PageResult.serializer(Echo.serializer()),
            Request.Builder()
                .url(remoteBase.trimEnd('/') + "/api/echo/page")
                .post(jsonBody(body))
                .header("X-Timezone", deviceTimezoneId)
                .build()
        )
    }

    /** 远端单条说说（Hub 详情用） */
    suspend fun remoteEchoDetail(remoteBase: String, id: String): Echo {
        return executePublic(
            Echo.serializer(),
            Request.Builder()
                .url(remoteBase.trimEnd('/') + "/api/echo/$id")
                .header("X-Timezone", deviceTimezoneId)
                .get()
                .build()
        )
    }

    /** 远端实例信息（友链详情页头像 / 站名） */
    suspend fun remoteConnect(remoteBase: String): ConnectInfo {
        return executePublic(
            ConnectInfo.serializer(),
            Request.Builder()
                .url(remoteBase.trimEnd('/') + "/api/connect")
                .header("X-Timezone", deviceTimezoneId)
                .get()
                .build()
        )
    }

    /** 远端说说点赞（旧版服务端公开接口，< 5.9.5） */
    suspend fun remoteLikeEcho(remoteBase: String, id: String) {
        executePublicUnit(
            Request.Builder()
                .url(remoteBase.trimEnd('/') + "/api/echo/like/$id")
                .header("X-Timezone", deviceTimezoneId)
                .put(jsonBody("{}"))
                .build()
        )
    }

    /** 5.9.5+ 远端说说表情回应（公开接口，点赞使用 emoji = "like"） */
    suspend fun remoteAddReaction(
        remoteBase: String,
        id: String,
        emoji: String = "like"
    ): List<ReactionCount> {
        return executePublic(
            ListSerializer(ReactionCount.serializer()),
            Request.Builder()
                .url(remoteBase.trimEnd('/') + "/api/echo/$id/reactions/$emoji")
                .header("X-Timezone", deviceTimezoneId)
                .put(jsonBody("{}"))
                .build()
        )
    }

    suspend fun remoteRemoveReaction(
        remoteBase: String,
        id: String,
        emoji: String = "like"
    ): List<ReactionCount> {
        return executePublic(
            ListSerializer(ReactionCount.serializer()),
            Request.Builder()
                .url(remoteBase.trimEnd('/') + "/api/echo/$id/reactions/$emoji")
                .header("X-Timezone", deviceTimezoneId)
                .delete()
                .build()
        )
    }

    /** 远端评论表单元信息 */
    suspend fun remoteCommentsForm(remoteBase: String, echoId: String): FormMeta {
        return executePublic(
            FormMeta.serializer(),
            Request.Builder()
                .url(remoteBase.trimEnd('/') + "/api/comments/form?echo_id=$echoId")
                .header("X-Timezone", deviceTimezoneId)
                .get()
                .build()
        )
    }

    /** 远端发评论 */
    suspend fun remotePostComment(remoteBase: String, dto: CreateCommentDto): CommentResult {
        return executePublic(
            CommentResult.serializer(),
            Request.Builder()
                .url(remoteBase.trimEnd('/') + "/api/comments")
                .header("X-Timezone", deviceTimezoneId)
                .post(jsonBody(json.encodeToString(CreateCommentDto.serializer(), dto)))
                .build()
        )
    }

    /** 远端验证码：与本站相同的 gocap PoW，但 challenge/redeem 走远端地址 */
    suspend fun solveRemoteCaptcha(remoteBase: String, endpoint: String): String =
        solveCaptchaAt(remoteBase, endpoint)

    /** 远端评论列表（只读） */
    suspend fun remoteComments(remoteBase: String, echoId: String): List<PublicComment> {
        return executePublic(
            ListSerializer(PublicComment.serializer()),
            Request.Builder()
                .url(remoteBase.trimEnd('/') + "/api/comments?echo_id=$echoId")
                .get()
                .build()
        )
    }
}
