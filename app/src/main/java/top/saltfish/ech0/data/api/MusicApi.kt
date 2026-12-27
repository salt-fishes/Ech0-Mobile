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
import top.saltfish.ech0.data.api.ApiCore.recordDiag
import top.saltfish.ech0.data.api.SiteApi.probeSettings
import top.saltfish.ech0.data.net.HttpClients
import top.saltfish.ech0.data.net.await
import top.saltfish.ech0.data.net.bodyText
import top.saltfish.ech0.data.repo.SiteStore

internal object MusicApi {

    /**
     * 最近一次成功读到的 meting 地址。
     * 这不是永久缓存：每次仍优先读站点当前设置，只在设置请求失败时用它兜底，
     * 避免像网页端那样退回到已经不可达的 meting.soopy.cn。
     */
    @Volatile
    private var lastKnownMetingApi: String? = null

    private data class MetingCacheEntry(val api: String?, val ok: Boolean, val at: Long)

    private data class VersionCacheEntry(val version: String?, val at: Long)

    private const val MetingCacheTtlMs = 10 * 60 * 1000L

    /** 旧版服务端（< 6.0.0）没有配置 meting_api 时的兜底；6.0.0+ 与网页端一致，不再回退公共实例 */
    private const val DefaultMetingApi =
        "https://api.injahow.cn/meting/?server=:server&type=:type&id=:id&auth=:auth&r=:r"

    /** 友链帖子的 meting_api 属于来源实例，按来源地址缓存，不能复用当前实例的配置 */
    private val remoteMetingCache =
        java.util.concurrent.ConcurrentHashMap<String, MetingCacheEntry>()

    private val remoteVersionCache =
        java.util.concurrent.ConcurrentHashMap<String, VersionCacheEntry>()

    private sealed interface MetingApiResult {
        data class Ready(val api: String) : MetingApiResult
        data class Unconfigured(val remote: Boolean) : MetingApiResult
        object Failed : MetingApiResult
    }

    /** 163cn.tv 这类短链解析一次后复用最终地址 */
    private val musicShortLinkCache =
        java.util.concurrent.ConcurrentHashMap<String, String>()

    /** 切换实例时清掉上一个实例的记忆值 */
    fun invalidateInstanceCaches() {
        lastKnownMetingApi = null
        remoteMetingCache.clear()
        remoteVersionCache.clear()
    }

    /**
     * meting API：参数、请求头和失败行为对齐网页端 MusicPlayerCard。
     * 网页把 meting 返回的 url 直接交给 <audio>，由浏览器跟随 302；
     * 这里也保留原始 url，音频下载/播放时再由 OkHttp 跟随重定向。
     */
    suspend fun musicTrack(rawUrl: String, sourceBase: String? = null): MusicTrack? =
        (lookupMusic(rawUrl, sourceBase) as? MusicLookupResult.Track)?.track

    suspend fun lookupMusic(rawUrl: String, sourceBase: String? = null): MusicLookupResult {
        val directLink = MusicLinks.parse(rawUrl)
        // 163cn.tv 是网易云 App 分享出来的短链，先跟随 302 再按正式链接解析
        val resolvedUrl = if (directLink == null && MusicLinks.isKnownShortLink(rawUrl)) {
            resolveMusicShortLink(rawUrl)
        } else {
            rawUrl
        }
        val link = directLink ?: MusicLinks.parse(resolvedUrl) ?: return MusicLookupResult.Failed
        if (link.server == "apple") return MusicLookupResult.Failed

        suspend fun fetch(base: String, direct: Boolean = false): MusicTrack? {
            if (base.isBlank()) return null
            var request: Request? = null
            var status = 0
            var bytes = 0
            var error: String? = null
            val started = System.nanoTime()
            return try {
                val params = linkedMapOf(
                    "server" to link.server,
                    "type" to link.type,
                    "id" to link.id,
                    "auth" to "",
                    "r" to (Math.random() * 1_000_000).toLong().toString()
                )
                val placeholder = Regex(""":(server|type|id|auth|r)\b""")
                val url = if (placeholder.containsMatchIn(base)) {
                    params.entries.fold(base) { acc, (key, value) ->
                        acc.replace(":$key", java.net.URLEncoder.encode(value, "UTF-8"))
                    }
                } else {
                    val query = params.entries.joinToString("&") { (key, value) ->
                        "$key=" + java.net.URLEncoder.encode(value, "UTF-8")
                    }
                    base + (if (base.contains('?')) "&" else "?") + query
                }
                // 网页端是跨域 fetch，会带 Origin / Referer；远程帖用来源实例的地址
                val siteBase = (sourceBase ?: Ech0Store.current.baseUrl).trimEnd('/')
                val siteOrigin = siteBase.toHttpUrlOrNull()?.let { u ->
                    buildString {
                        append(u.scheme).append("://").append(u.host)
                        val defaultPort = if (u.isHttps) 443 else 80
                        if (u.port != defaultPort) append(':').append(u.port)
                    }
                }
                val req = runCatching {
                    Request.Builder().url(url)
                        .header("Accept", "application/json")
                        .header("Accept-Language", "zh-CN,zh;q=0.9")
                        .apply {
                            if (siteOrigin != null) {
                                header("Origin", siteOrigin)
                                header("Referer", "$siteBase/")
                            }
                        }
                        .get()
                        .build()
                }.getOrNull() ?: return null
                request = req
                val client = if (direct) HttpClients.thirdPartyDirect else HttpClients.thirdParty
                client.newCall(req).await().use { resp ->
                    status = resp.code
                    if (!resp.isSuccessful) {
                        error = "HTTP ${resp.code}"
                        return@use null
                    }
                    val text = resp.bodyText()
                    bytes = text.length
                    runCatching {
                        val obj = runCatching { JSONArray(text).optJSONObject(0) }.getOrNull()
                            ?: JSONObject(text)
                        val playUrl = obj.optString("url").trim()
                        if (playUrl.isBlank()) return@runCatching null
                        MusicTrack(
                            name = obj.optString("name").trim()
                                .ifBlank { obj.optString("title").trim() },
                            artist = obj.optString("artist").trim()
                                .ifBlank { obj.optString("author").trim() },
                            url = playUrl,
                            cover = obj.optString("cover").trim()
                                .ifBlank { obj.optString("pic").trim() },
                            lrc = obj.optString("lrc").trim()
                                .ifBlank { obj.optString("lyric").trim() }
                        )
                    }.getOrNull().also { if (it == null) error = "响应里没有可播放地址" }
                }
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.message ?: e.javaClass.simpleName
                null
            } finally {
                request?.let { recordDiag(it, status, started, bytes, error) }
            }
        }

        val resolved = metingApi(sourceBase = sourceBase)
        val base = when (resolved) {
            is MetingApiResult.Ready -> resolved.api
            is MetingApiResult.Unconfigured -> return MusicLookupResult.NoSource(resolved.remote)
            MetingApiResult.Failed -> return MusicLookupResult.Failed
        }
        fetch(base)?.let { return MusicLookupResult.Track(it) }
        // 站点刚更新过 meting_api 时 SiteStore 可能还是旧值；失败后强制刷新一次再试
        val refreshedResult = metingApi(force = true, sourceBase = sourceBase)
        if (refreshedResult is MetingApiResult.Unconfigured) {
            return MusicLookupResult.NoSource(refreshedResult.remote)
        }
        val refreshed = (refreshedResult as? MetingApiResult.Ready)?.api
        if (refreshed != null && refreshed != base) {
            fetch(refreshed)?.let { return MusicLookupResult.Track(it) }
        }
        // 配了代理的用户，国内 meting / 音频 CDN 往往反而直连才通
        if (Ech0Store.current.proxyUrl.isNotBlank()) {
            fetch(refreshed ?: base, direct = true)?.let { return MusicLookupResult.Track(it) }
        }
        return MusicLookupResult.Failed
    }

    /** 解析网易云 163cn.tv 短链，失败时返回原地址让上层继续报错 */
    private suspend fun resolveMusicShortLink(rawUrl: String): String {
        musicShortLinkCache[rawUrl]?.let { return it }
        val resolved = try {
            val head = Request.Builder().url(rawUrl).head().build()
            HttpClients.thirdParty.newCall(head).await().use { resp ->
                if (resp.isSuccessful || resp.code in 300..399) {
                    resp.request.url.toString()
                } else {
                    null
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        } ?: try {
            val probe = Request.Builder()
                .url(rawUrl)
                .header("Range", "bytes=0-0")
                .get()
                .build()
            HttpClients.thirdParty.newCall(probe).await().use { resp ->
                if (resp.isSuccessful || resp.code in 300..399) {
                    resp.request.url.toString()
                } else {
                    null
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
        if (!resolved.isNullOrBlank() && resolved != rawUrl) {
            musicShortLinkCache[rawUrl] = resolved
            return resolved
        }
        return rawUrl
    }

    private suspend fun metingApi(force: Boolean = false, sourceBase: String? = null): MetingApiResult {
        val sourceKey = sourceBase?.let { raw ->
            runCatching { canonicalBaseUrl(raw) }.getOrDefault(raw.trim().trimEnd('/'))
        }?.trimEnd('/')?.takeIf { it.isNotBlank() }
        // 友链帖子必须优先用来源实例的配置，当前实例可能没配 meting_api
        if (sourceKey != null) {
            val remoteCaps = remoteCapsForMeting(sourceKey)
            val remote = remoteMetingSetting(sourceKey, force)
            if (remote.api != null) return MetingApiResult.Ready(remote.api)
            if (!remote.ok) {
                // 来源实例信息请求失败：6.0+ 不能冒用公共源，直接按失败处理；旧版沿用原来的兜底
                if (remoteCaps.metingRequiresConfig) return MetingApiResult.Failed
            } else if (remoteCaps.metingRequiresConfig) {
                // 6.0+ 来源实例明确没配置 meting_api：不回退当前实例/公共实例
                return MetingApiResult.Unconfigured(remote = true)
            }
        }
        // 每次都优先读站点当前设置，和网页端一致；失败时才用最近一次成功的值
        val settingsResult = runCatching { SiteStore.settings(force) }
        val caps = localServerCaps()
        if (settingsResult.isSuccess) {
            val configured = settingsResult.getOrNull()?.meting_api
                ?.trim()
                ?.takeIf { it.isNotBlank() }
            if (configured != null) {
                lastKnownMetingApi = configured
                return MetingApiResult.Ready(configured)
            }
            if (caps.metingRequiresConfig) {
                return MetingApiResult.Unconfigured(remote = false)
            }
            // 旧版服务端：站点没配时允许用可用默认值
            return MetingApiResult.Ready(DefaultMetingApi)
        }
        // 站点设置请求失败：确认配置过则用记忆值；否则 6.0+ 视为失败，旧版用默认源
        lastKnownMetingApi?.let { return MetingApiResult.Ready(it) }
        return if (caps.metingRequiresConfig) {
            MetingApiResult.Failed
        } else {
            MetingApiResult.Ready(DefaultMetingApi)
        }
    }

    private suspend fun remoteCapsForMeting(key: String): ServerCaps {
        remoteServerVersion(key)?.takeIf { it.isNotBlank() }?.let {
            return serverCapsForVersion(it)
        }
        val now = System.currentTimeMillis()
        remoteVersionCache[key]
            ?.takeIf { now - it.at < MetingCacheTtlMs }
            ?.let { return serverCapsForVersion(it.version) }
        val version = runCatching { SiteApi.probeHello(key) }.getOrNull()
            ?.version
            ?.takeIf { it.isNotBlank() }
        if (version != null) rememberRemoteServerVersion(key, version)
        remoteVersionCache[key] = VersionCacheEntry(version, now)
        return serverCapsForVersion(version)
    }

    private suspend fun remoteMetingSetting(key: String, force: Boolean): MetingCacheEntry {
        val now = System.currentTimeMillis()
        if (!force) {
            remoteMetingCache[key]
                ?.takeIf { now - it.at < MetingCacheTtlMs }
                ?.let { return it }
        }
        val result = runCatching { probeSettings(key) }
        val api = result.getOrNull()
            ?.meting_api
            ?.trim()
            ?.takeIf { it.isNotBlank() }
        val entry = MetingCacheEntry(api = api, ok = result.isSuccess, at = now)
        remoteMetingCache[key] = entry
        return entry
    }

    
}
