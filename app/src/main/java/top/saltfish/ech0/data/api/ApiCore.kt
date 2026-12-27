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
import top.saltfish.ech0.data.net.HttpClients
import top.saltfish.ech0.data.net.await
import top.saltfish.ech0.data.net.bodyText
import top.saltfish.ech0.data.net.resolveUrlWithBase
import top.saltfish.ech0.data.repo.SiteStore

internal val deviceTimezoneId: String get() = TimeZone.getDefault().id

/**
 * HTTP 基础设施：OkHttp 客户端、登录态拦截器、统一信封解析、诊断记录。
 * 业务接口见 SiteApi / EchoApi / CommentApi / MediaApi / ExtensionApi / MusicApi / RemoteApi，
 * 对外统一由 Ech0Api 门面暴露。
 */
internal object ApiCore {

    /** 兼容旧调用点；新代码使用 HttpClients.BrowserUserAgent */
    const val BrowserUserAgent = HttpClients.BrowserUserAgent

    val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        explicitNulls = false
        encodeDefaults = true
    }

    val cookieJar: PersistentCookieJar = PersistentCookieJar()

    private val refreshLock = Any()

    /**
     * 本站 API：Cookie + Authorization；读请求允许 20 秒，避免弱网下一直转圈。
     * 具体超时统一放在 HttpClients 里，这里只附加业务拦截器。
     */
    val client: OkHttpClient by lazy {
        HttpClients.base.newBuilder()
            .cookieJar(cookieJar)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(::headersInterceptor)
            .addInterceptor(::authRetryInterceptor)
            .build()
    }

    /** 上传专用：写超时放宽，但仍有整体 callTimeout 兜底 */
    val uploadClient: OkHttpClient by lazy {
        client.newBuilder()
            .writeTimeout(180, TimeUnit.SECONDS)
            .callTimeout(300, TimeUnit.SECONDS)
            .build()
    }

    /** 友链 / 远端实例请求不能带本站 Token；图片下载也不应带 */
    val publicClient: OkHttpClient
        get() = HttpClients.remote

    fun base(): String = Ech0Store.current.baseUrl.trimEnd('/')

    fun requireBase() {
        if (base().isBlank()) throw ApiException("NO_BASE_URL", "请先在设置中配置实例地址")
    }

    /** 相对 /api/files/<key> 等本地存储 URL 拼 base */
    fun resolveUrl(url: String?): String = resolveUrlWithBase(base(), url)

    private fun headersInterceptor(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val b = request.newBuilder()
            .header("X-Timezone", deviceTimezoneId)
            .header("X-Locale", "zh-CN")
            .header(
                "User-Agent",
                Ech0Store.current.customUserAgent.takeIf { it.isNotBlank() }
                    ?: HttpClients.BrowserUserAgent
            )

        // 只给当前实例的 host 附加 token，避免未来误用 client 时把 token 发给第三方
        val baseHost = base().toHttpUrlOrNull()?.host
        if (baseHost != null && request.url.host.equals(baseHost, ignoreCase = true)) {
            Ech0Store.current.accessToken?.let { b.header("Authorization", "Bearer $it") }
        }
        return chain.proceed(b.build())
    }

    /** 401 且 TOKEN_* → 尝试 refresh 后重放一次 */
    private fun authRetryInterceptor(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        if (response.code != 401) return response
        val bodyText = runCatching { response.peekBody(1 shl 16).string() }.getOrDefault("")
        val errorCode = runCatching { JSONObject(bodyText).optString("error_code") }.getOrDefault("")
        if (!errorCode.startsWith("TOKEN_")) return response
        if (request.header("X-No-Retry") != null) return response

        val requestToken = request.header("Authorization")
            ?.removePrefix("Bearer ")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
        val refreshed = synchronized(refreshLock) {
            val latest = Ech0Store.current.accessToken
            // 另一个并发 401 已经刷新过：直接用它重放，避免重复消耗 refresh 流程
            if (!requestToken.isNullOrBlank() && !latest.isNullOrBlank() && latest != requestToken) {
                true
            } else {
                runCatching { doRefresh() }.isSuccess
            }
        }
        if (!refreshed) return response
        response.close()
        val replay = request.newBuilder().header("X-No-Retry", "1").build()
        return chain.proceed(replay)
    }

    @Synchronized
    private fun doRefresh(): String {
        val req = Request.Builder()
            .url(base() + "/api/auth/refresh")
            .post("{}".toRequestBody("application/json".toMediaType()))
            .header("X-No-Retry", "1")
            .build()
        client.newCall(req).execute().use { resp ->
            val text = resp.body?.string().orEmpty()
            val env = runCatching { json.decodeFromString(Envelope.serializer(TokenPair.serializer()), text) }.getOrNull()
            val token = env?.data?.access_token
            if (!resp.isSuccessful || env == null || env.code != 1 || token.isNullOrBlank()) {
                // refresh 失效：清登录态，上层引导重登
                kotlinx.coroutines.runBlocking {
                    Ech0Store.setToken(null, 0)
                    Ech0Store.setUser("", false)
                }
                throw ApiException("REFRESH_TOKEN_INVALID", "登录状态已失效，请重新登录", resp.code)
            }
            val expiresAt = System.currentTimeMillis() / 1000 + (env.data.expires_in.takeIf { it > 0 } ?: 900)
            kotlinx.coroutines.runBlocking { Ech0Store.setToken(token, expiresAt) }
            return token
        }
    }

    // ---------- 基础请求 ----------

    internal suspend fun <T> execute(serializer: KSerializer<T>, request: Request): T =
        executeWith(client, serializer, request, slowAware = true)

    /** 无本站登录态的请求（友链公共 API） */
    internal suspend fun <T> executePublic(serializer: KSerializer<T>, request: Request): T =
        executeWith(publicClient, serializer, request, slowAware = false)

    fun recordDiag(
        request: Request,
        status: Int,
        started: Long,
        bytes: Int,
        error: String? = null
    ) {
        top.saltfish.ech0.data.net.RequestDiagnostics.record(
            top.saltfish.ech0.data.net.RequestRecord(
                at = System.currentTimeMillis(),
                method = request.method,
                host = request.url.host,
                path = request.url.encodedPath,
                status = status,
                durationMs = (System.nanoTime() - started) / 1_000_000,
                bytes = bytes,
                error = error
            )
        )
    }

    private suspend fun <T> executeWith(
        httpClient: OkHttpClient,
        serializer: KSerializer<T>,
        request: Request,
        slowAware: Boolean
    ): T {
        val started = System.nanoTime()
        val call = httpClient.newCall(request)
        if (slowAware && Ech0Store.current.slowInstanceMode) {
            call.timeout().timeout(90, TimeUnit.SECONDS)
        }
        return try {
            call.await().use { resp ->
                val text = resp.bodyText()
                recordDiag(request, resp.code, started, text.length)
                if (!resp.isSuccessful) {
                    val errCode = runCatching { JSONObject(text).optString("error_code") }.getOrDefault("")
                    val errMsg = runCatching { JSONObject(text).optString("msg") }.getOrDefault("")
                    throw ApiException(
                        errCode.ifBlank { "HTTP_${resp.code}" },
                        errMsg.ifBlank { "请求失败 (${resp.code})" },
                        resp.code
                    )
                }
                val env = json.decodeFromString(Envelope.serializer(serializer), text)
                if (env.code != 1) throw ApiException(env.error_code, env.msg.ifBlank { "请求失败" }, resp.code)
                env.data ?: throw ApiException("EMPTY_DATA", env.msg.ifBlank { "响应为空" }, resp.code)
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            recordDiag(request, 0, started, 0, e.message)
            throw e
        }
    }

    /** data:null 的 void 端点 */
    internal suspend fun executeUnit(request: Request) {
        val started = System.nanoTime()
        val call = client.newCall(request)
        if (Ech0Store.current.slowInstanceMode) {
            call.timeout().timeout(90, TimeUnit.SECONDS)
        }
        try {
            call.await().use { resp ->
                val text = resp.bodyText()
                recordDiag(request, resp.code, started, text.length)
                if (!resp.isSuccessful) {
                    val errCode = runCatching { JSONObject(text).optString("error_code") }.getOrDefault("")
                    val errMsg = runCatching { JSONObject(text).optString("msg") }.getOrDefault("")
                    throw ApiException(
                        errCode.ifBlank { "HTTP_${resp.code}" },
                        errMsg.ifBlank { "请求失败 (${resp.code})" },
                        resp.code
                    )
                }
                if (resp.code == 204 || text.isBlank()) return@use
                val env = json.decodeFromString(Envelope.serializer(JsonObject.serializer()), text)
                if (env.code != 1) throw ApiException(env.error_code, env.msg.ifBlank { "请求失败" }, resp.code)
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            recordDiag(request, 0, started, 0, e.message)
            throw e
        }
    }

    /** data:null 的公共端点（友链远端接口，不带本站登录态） */
    internal suspend fun executePublicUnit(request: Request) {
        val started = System.nanoTime()
        val call = publicClient.newCall(request)
        try {
            call.await().use { resp ->
                val text = resp.bodyText()
                recordDiag(request, resp.code, started, text.length)
                if (!resp.isSuccessful) {
                    val errCode = runCatching { JSONObject(text).optString("error_code") }.getOrDefault("")
                    val errMsg = runCatching { JSONObject(text).optString("msg") }.getOrDefault("")
                    throw ApiException(
                        errCode.ifBlank { "HTTP_${resp.code}" },
                        errMsg.ifBlank { "请求失败 (${resp.code})" },
                        resp.code
                    )
                }
                if (resp.code == 204 || text.isBlank()) return@use
                val env = json.decodeFromString(Envelope.serializer(JsonObject.serializer()), text)
                if (env.code != 1) throw ApiException(env.error_code, env.msg.ifBlank { "请求失败" }, resp.code)
            }
        } catch (e: Exception) {
            if (e is kotlinx.coroutines.CancellationException) throw e
            recordDiag(request, 0, started, 0, e.message)
            throw e
        }
    }

    internal fun jsonBody(body: String) = body.toRequestBody("application/json".toMediaType())

    internal suspend fun solveCaptchaAt(baseUrl: String, endpoint: String): String {
        val root = if (endpoint.startsWith("http")) endpoint else baseUrl.trimEnd('/') + endpoint
        val challengeUrl = root.trimEnd('/') + "/challenge"
        val redeemUrl = root.trimEnd('/') + "/redeem"

        val challengeResp = HttpClients.thirdParty.newCall(
            Request.Builder().url(challengeUrl).get().build()
        ).await().use { r ->
            if (!r.isSuccessful) throw ApiException("CAPTCHA_CHALLENGE_FAILED", "获取验证码挑战失败", r.code)
            r.bodyText()
        }
        val challenges = runCatching { JSONArray(challengeResp) }.getOrElse {
            JSONArray().put(JSONObject(challengeResp))
        }
        val first = challenges.optJSONObject(0)
            ?: throw ApiException("CAPTCHA_EMPTY", "验证码挑战为空")

        val salt = first.getString("salt")
        val challenge = first.optString("challenge", first.optString("token"))
        val difficulty = first.optInt("difficulty", 4)

        // PoW 是 CPU 密集循环，放在 Default 上，避免占用主线程或网络线程
        val nonce = withContext(Dispatchers.Default) {
            val prefix = "0".repeat(difficulty)
            var nonce = 0L
            val md = MessageDigest.getInstance("SHA-256")
            while (true) {
                val digest = md.digest((salt + challenge + nonce).toByteArray())
                val hex = buildString {
                    digest.forEach { b ->
                        append(((b.toInt() shr 4) and 0xF).toString(16))
                        append((b.toInt() and 0xF).toString(16))
                    }
                }
                if (hex.startsWith(prefix)) break
                nonce++
            }
            nonce
        }

        val redeemBody = JSONObject()
            .put(
                "solutions", JSONArray().put(
                    JSONObject().put("challenge", challenge).put("salt", salt)
                        .put("nonce", nonce).put("difficulty", difficulty)
                )
            ).toString()
        val redeemResp = HttpClients.thirdParty.newCall(
            Request.Builder().url(redeemUrl).post(jsonBody(redeemBody)).build()
        ).await().use { r ->
            if (!r.isSuccessful) throw ApiException("CAPTCHA_REDEEM_FAILED", "验证码校验失败", r.code)
            r.bodyText()
        }
        return JSONObject(redeemResp).optString("token")
            .ifBlank { throw ApiException("CAPTCHA_NO_TOKEN", "验证码未返回令牌") }
    }
}
