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
import top.saltfish.ech0.data.api.ApiCore.base
import top.saltfish.ech0.data.api.ApiCore.cookieJar
import top.saltfish.ech0.data.api.ApiCore.execute
import top.saltfish.ech0.data.api.ApiCore.executePublic
import top.saltfish.ech0.data.api.ApiCore.executeUnit
import top.saltfish.ech0.data.api.ApiCore.json
import top.saltfish.ech0.data.api.ApiCore.jsonBody
import top.saltfish.ech0.data.api.ApiCore.requireBase
import top.saltfish.ech0.data.net.HttpClients
import top.saltfish.ech0.data.net.await
import top.saltfish.ech0.data.net.bodyText
import top.saltfish.ech0.data.repo.SiteStore

internal object SiteApi {

    suspend fun hello(): Hello {
        requireBase()
        return execute(Hello.serializer(), Request.Builder().url(base() + "/api/hello").get().build())
    }

    suspend fun settings(): SiteSettings {
        requireBase()
        return execute(SiteSettings.serializer(), Request.Builder().url(base() + "/api/settings").get().build())
    }

    /** 设置页“测试连接”：只探测目标实例，不写入 baseUrl、不带本站登录态 */
    suspend fun probeHello(rawBase: String): Hello {
        val target = normalizeProbeBase(rawBase)
        return executePublic(
            Hello.serializer(),
            Request.Builder().url("$target/api/hello").get().build()
        )
    }

    suspend fun probeSettings(rawBase: String): SiteSettings {
        val target = normalizeProbeBase(rawBase)
        return executePublic(
            SiteSettings.serializer(),
            Request.Builder().url("$target/api/settings").get().build()
        )
    }

    /** 校验实例地址；只接受 http/https，并去掉末尾斜杠 */
    fun normalizeProbeBase(rawBase: String): String {
        val normalized = canonicalBaseUrl(rawBase)
        val url = normalized.toHttpUrlOrNull()
            ?: throw ApiException("BAD_BASE_URL", "实例地址格式不正确，请包含 http:// 或 https://")
        if (url.scheme != "http" && url.scheme != "https") {
            throw ApiException("BAD_BASE_URL", "实例地址必须以 http:// 或 https:// 开头")
        }
        if (url.host.isBlank()) throw ApiException("BAD_BASE_URL", "实例地址缺少域名")
        return normalized
    }

    suspend fun initStatus(): InitStatus {
        requireBase()
        return execute(InitStatus.serializer(), Request.Builder().url(base() + "/api/init/status").get().build())
    }

    // ---------- 认证 ----------

    suspend fun login(username: String, password: String): TokenPair {
        requireBase()
        val dto = json.encodeToString(LoginDto.serializer(), LoginDto(username, password))
        val pair = execute(
            TokenPair.serializer(),
            Request.Builder().url(base() + "/api/login").post(jsonBody(dto)).build()
        )
        val expiresAt = System.currentTimeMillis() / 1000 + pair.expires_in
        Ech0Store.setToken(pair.access_token, expiresAt)
        runCatching { currentUser() }.getOrNull()?.let { u ->
            Ech0Store.setUser(u.username, u.is_admin, u.avatar.orEmpty(), u.id)
        }
        // 登录后立即刷新服务端版本，自动启用对应协议/权限（失败不影响登录）
        runCatching { SiteStore.hello(force = true) }
        return pair
    }

    suspend fun logout() {
        runCatching {
            executeUnit(Request.Builder().url(base() + "/api/auth/logout").post(jsonBody("{}")).build())
        }
        Ech0Store.setToken(null, 0)
        Ech0Store.setUser("", false)
        Ech0Store.clearLiked()
        Ech0Store.clearContentCache()
        cookieJar.clear()
    }

    suspend fun currentUser(): User {
        requireBase()
        return execute(User.serializer(), Request.Builder().url(base() + "/api/user").get().build())
    }

    suspend fun connectSelf(): ConnectInfo {
        requireBase()
        return execute(
            ConnectInfo.serializer(),
            Request.Builder().url(base() + "/api/connect").get().build()
        )
    }

    suspend fun connectsInfo(): List<ConnectInfo> {
        requireBase()
        return execute(
            ListSerializer(ConnectInfo.serializer()),
            Request.Builder().url(base() + "/api/connects/info").get().build()
        )
    }

    /** 原始 Connect 配置列表（含不可达实例）；用于区分「没配置」和「配置了但当前不可达」 */
    suspend fun connectList(): List<ConnectedSite> {
        requireBase()
        return execute(
            ListSerializer(ConnectedSite.serializer()),
            Request.Builder().url(base() + "/api/connect/list").get().build()
        )
    }

    
}
