package top.saltfish.ech0.data

import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import top.saltfish.ech0.data.api.ApiCore
import top.saltfish.ech0.data.api.CommentApi
import top.saltfish.ech0.data.api.EchoApi
import top.saltfish.ech0.data.api.ExtensionApi
import top.saltfish.ech0.data.api.MediaApi
import top.saltfish.ech0.data.api.MusicApi
import top.saltfish.ech0.data.api.RemoteApi
import top.saltfish.ech0.data.api.SiteApi
import top.saltfish.ech0.data.net.HttpClients
import java.io.File

/** 兼容 data 包内的旧调用；实现统一在 data/net/UrlUtils.kt */
fun canonicalBaseUrl(raw: String): String = top.saltfish.ech0.data.net.canonicalBaseUrl(raw)

/**
 * Ech0 REST API 统一门面（对照上游 internal/router 与 web/src/service/api 逐一核实）。
 * 实现按领域拆分在 data/api/ 下：ApiCore / SiteApi / EchoApi / CommentApi /
 * MediaApi / ExtensionApi / MusicApi / RemoteApi。
 * 信封 {code,msg,data}；code=0 抛 ApiException；401 TOKEN_* 自动 refresh 重放一次。
 */
object Ech0Api {

    /** 兼容旧调用点；新代码使用 HttpClients.BrowserUserAgent */
    const val BrowserUserAgent = HttpClients.BrowserUserAgent

    val json: Json get() = ApiCore.json

    val cookieJar: PersistentCookieJar get() = ApiCore.cookieJar

    val client: OkHttpClient get() = ApiCore.client

    val uploadClient: OkHttpClient get() = ApiCore.uploadClient

    val publicClient: OkHttpClient get() = ApiCore.publicClient

    fun base(): String = ApiCore.base()

    fun requireBase() = ApiCore.requireBase()

    /** 相对 /api/files/<key> 等本地存储 URL 拼 base */
    fun resolveUrl(url: String?): String = ApiCore.resolveUrl(url)

    /** 指定实例的 URL 解析（友链远端图片用） */
    fun resolveUrlWithBase(baseUrl: String, url: String?): String =
        top.saltfish.ech0.data.net.resolveUrlWithBase(baseUrl, url)

    // ---------- 实例 / 站点 / 认证 ----------

    suspend fun hello(): Hello = SiteApi.hello()

    suspend fun settings(): SiteSettings = SiteApi.settings()

    /** 设置页“测试连接”：只探测目标实例，不写入 baseUrl、不带本站登录态 */
    suspend fun probeHello(rawBase: String): Hello = SiteApi.probeHello(rawBase)

    suspend fun probeSettings(rawBase: String): SiteSettings = SiteApi.probeSettings(rawBase)

    /** 校验实例地址；只接受 http/https，并去掉末尾斜杠 */
    fun normalizeProbeBase(rawBase: String): String = SiteApi.normalizeProbeBase(rawBase)

    suspend fun initStatus(): InitStatus = SiteApi.initStatus()

    suspend fun login(username: String, password: String): TokenPair =
        SiteApi.login(username, password)

    suspend fun logout() = SiteApi.logout()

    suspend fun currentUser(): User = SiteApi.currentUser()

    // ---------- 时间线 / 发布 / 标签 / 发现 ----------

    suspend fun queryEchos(query: EchoQueryDto): PageResult<Echo> = EchoApi.queryEchos(query)

    suspend fun echoById(id: String): Echo = EchoApi.echoById(id)

    suspend fun todayEchos(): List<Echo> = EchoApi.todayEchos()

    suspend fun hotEchos(limit: Int = 5): List<Echo> = EchoApi.hotEchos(limit)

    suspend fun randomEcho(): Echo = EchoApi.randomEcho()

    suspend fun onThisDay(): List<Echo> = EchoApi.onThisDay()

    suspend fun likeEcho(id: String) = EchoApi.likeEcho(id)

    /** 5.9.5+：表情回应（点赞使用 emoji = "like"），返回最新聚合列表 */
    suspend fun addReaction(id: String, emoji: String = "like"): List<ReactionCount> =
        EchoApi.addReaction(id, emoji)

    suspend fun removeReaction(id: String, emoji: String = "like"): List<ReactionCount> =
        EchoApi.removeReaction(id, emoji)

    suspend fun createEcho(dto: EchoUpsertDto) = EchoApi.createEcho(dto)

    suspend fun updateEcho(dto: EchoUpsertDto) = EchoApi.updateEcho(dto)

    suspend fun deleteEcho(id: String) = EchoApi.deleteEcho(id)

    suspend fun tags(): List<Tag> = EchoApi.tags()

    suspend fun createTag(name: String): Tag = EchoApi.createTag(name)

    suspend fun deleteTag(id: String) = EchoApi.deleteTag(id)

    suspend fun heatmap(): List<HeatmapDay> = EchoApi.heatmap()

    // ---------- 评论 ----------

    suspend fun commentsForm(echoId: String): FormMeta = CommentApi.commentsForm(echoId)

    suspend fun comments(echoId: String): List<PublicComment> = CommentApi.comments(echoId)

    suspend fun postComment(dto: CreateCommentDto): CommentResult = CommentApi.postComment(dto)

    /** gocap PoW：challenge → 本地算 nonce → redeem 换 captcha_token */
    suspend fun solveCaptcha(endpoint: String): String = CommentApi.solveCaptcha(endpoint)

    // ---------- 上传 ----------

    /** multipart 上传；onProgress 0f..1f */
    suspend fun uploadFile(
        file: File,
        contentType: String,
        category: String,
        onProgress: (Float) -> Unit = {}
    ): FileDto = MediaApi.uploadFile(file, contentType, category, onProgress)

    /** 登记外链图片（不搬运字节），返回可用 file_id；content_type 等元信息用于服务端正确识别文件 */
    suspend fun registerExternalImage(
        url: String,
        contentType: String? = null,
        name: String? = null,
        width: Int? = null,
        height: Int? = null
    ): FileDto = MediaApi.registerExternalImage(url, contentType, name, width, height)

    /** 删除刚上传但最终没有使用的文件；已发布帖子的附件只解除关系，不调用这里 */
    suspend fun deleteFile(id: String) = MediaApi.deleteFile(id)

    // ---------- 扩展卡片数据 / 音乐 ----------

    /** 切换实例时清掉上一个实例的记忆值 */
    fun invalidateInstanceCaches() = MusicApi.invalidateInstanceCaches()

    /** GitHub 仓库实时信息（网页版直接请求 GitHub API，这里保持一致） */
    suspend fun githubRepo(owner: String, repo: String): GithubRepo? =
        ExtensionApi.githubRepo(owner, repo)

    /** B 站视频封面 / 标题 */
    suspend fun bilibiliVideo(bvid: String): BiliVideo? = ExtensionApi.bilibiliVideo(bvid)

    /** X / Twitter oEmbed，用于显示推文正文 */
    suspend fun tweetEmbed(url: String): TweetEmbed? = ExtensionApi.tweetEmbed(url)

    /**
     * meting API：参数、请求头和失败行为对齐网页端 MusicPlayerCard。
     * 网页把 meting 返回的 url 直接交给 <audio>，由浏览器跟随 302；
     * 这里也保留原始 url，音频下载/播放时再由 OkHttp 跟随重定向。
     */
    suspend fun musicTrack(rawUrl: String, sourceBase: String? = null): MusicTrack? =
        MusicApi.musicTrack(rawUrl, sourceBase)

    /** 区分「未配置音乐源」与网络/解析失败；音乐扩展卡据此展示不同提示 */
    suspend fun lookupMusic(rawUrl: String, sourceBase: String? = null): MusicLookupResult =
        MusicApi.lookupMusic(rawUrl, sourceBase)

    // ---------- Connect / Hub ----------

    suspend fun connectSelf(): ConnectInfo = SiteApi.connectSelf()

    suspend fun connectsInfo(): List<ConnectInfo> = SiteApi.connectsInfo()

    /** 原始 Connect 配置列表（含不可达实例）；用于区分「没配置」和「配置了但当前不可达」 */
    suspend fun connectList(): List<ConnectedSite> = SiteApi.connectList()

    /** 拉取远端实例时间线（Hub 聚合用） */
    suspend fun remoteEchoPage(remoteBase: String, page: Int, pageSize: Int): PageResult<Echo> =
        RemoteApi.remoteEchoPage(remoteBase, page, pageSize)

    /** 远端单条说说（Hub 详情用） */
    suspend fun remoteEchoDetail(remoteBase: String, id: String): Echo =
        RemoteApi.remoteEchoDetail(remoteBase, id)

    /** 远端实例信息（友链详情页头像 / 站名） */
    suspend fun remoteConnect(remoteBase: String): ConnectInfo =
        RemoteApi.remoteConnect(remoteBase)

    /** 远端说说点赞（旧版服务端公开接口，< 5.9.5） */
    suspend fun remoteLikeEcho(remoteBase: String, id: String) =
        RemoteApi.remoteLikeEcho(remoteBase, id)

    /** 5.9.5+ 远端说说表情回应（公开接口，点赞使用 emoji = "like"） */
    suspend fun remoteAddReaction(remoteBase: String, id: String, emoji: String = "like"): List<ReactionCount> =
        RemoteApi.remoteAddReaction(remoteBase, id, emoji)

    suspend fun remoteRemoveReaction(remoteBase: String, id: String, emoji: String = "like"): List<ReactionCount> =
        RemoteApi.remoteRemoveReaction(remoteBase, id, emoji)

    /** 远端评论表单元信息 */
    suspend fun remoteCommentsForm(remoteBase: String, echoId: String): FormMeta =
        RemoteApi.remoteCommentsForm(remoteBase, echoId)

    /** 远端发评论 */
    suspend fun remotePostComment(remoteBase: String, dto: CreateCommentDto): CommentResult =
        RemoteApi.remotePostComment(remoteBase, dto)

    /** 远端验证码：与本站相同的 gocap PoW，但 challenge/redeem 走远端地址 */
    suspend fun solveRemoteCaptcha(remoteBase: String, endpoint: String): String =
        RemoteApi.solveRemoteCaptcha(remoteBase, endpoint)

    /** 远端评论列表（只读） */
    suspend fun remoteComments(remoteBase: String, echoId: String): List<PublicComment> =
        RemoteApi.remoteComments(remoteBase, echoId)
}
