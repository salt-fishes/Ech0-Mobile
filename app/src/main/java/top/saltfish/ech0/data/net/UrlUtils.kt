package top.saltfish.ech0.data.net

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.net.URI

/**
 * 统一实例地址写法：
 * - 修复手输/历史数据里丢失的 `//`（`https:/host`、`https:host`）
 * - 交给 OkHttp 规范化 host/端口/路径
 * - 去掉末尾斜杠，保持和设置页、分享文案一致
 */
fun canonicalBaseUrl(raw: String): String {
    val trimmed = raw.trim()
    val repaired = when {
        trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true) -> trimmed
        trimmed.startsWith("https:", ignoreCase = true) ->
            "https://" + trimmed.substringAfter(':').trimStart('/')
        trimmed.startsWith("http:", ignoreCase = true) ->
            "http://" + trimmed.substringAfter(':').trimStart('/')
        else -> trimmed
    }
    val parsed = repaired.toHttpUrlOrNull() ?: return repaired.trimEnd('/')
    return parsed.newBuilder().build().toString().trimEnd('/')
}

/** 相对 /api/files/<key> 等本地存储 URL 拼 base；友链远端图片用指定 base */
fun resolveUrlWithBase(baseUrl: String, url: String?): String {
    if (url.isNullOrBlank()) return ""
    val base = baseUrl.trimEnd('/')
    return when {
        url.startsWith("http://") || url.startsWith("https://") -> url
        // 协议相对 URL：//cdn.example.com/a.jpg
        url.startsWith("//") -> {
            val scheme = base.substringBefore("://", "https")
            "$scheme:$url"
        }
        url.startsWith("/") -> base + url
        else -> "$base/$url"
    }
}

/** 取 URL 的 host；非法地址回退为空字符串 */
fun hostOf(url: String): String = runCatching { URI(url).host ?: "" }.getOrDefault("")

/** 去掉协议和末尾斜杠，用于展示实例地址 */
fun displayUrl(url: String): String =
    url.trimEnd('/').removePrefix("https://").removePrefix("http://")
