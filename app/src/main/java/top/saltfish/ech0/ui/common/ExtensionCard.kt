package top.saltfish.ech0.ui.common

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.CallSplit
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.OkHttpClient
import okhttp3.Request
import top.saltfish.ech0.data.BiliVideo
import top.saltfish.ech0.data.Ech0Api
import top.saltfish.ech0.data.Ech0Store
import top.saltfish.ech0.data.Echo
import top.saltfish.ech0.data.EchoExtension
import top.saltfish.ech0.data.GithubRepo
import top.saltfish.ech0.data.MusicLinks
import top.saltfish.ech0.data.MusicTrack
import top.saltfish.ech0.data.TweetEmbed
import top.saltfish.ech0.data.net.HttpClients
import top.saltfish.ech0.data.net.hostOf
import top.saltfish.ech0.data.net.NetworkPolicy
import top.saltfish.ech0.data.net.await
import java.io.File
import java.net.URI
import java.security.MessageDigest
import java.util.Locale

private val urlPattern = Regex("""https?://[^\s<>()\[\]{}，。；、""']+""")

internal fun JsonObject.str(key: String): String =
    runCatching { this[key]?.jsonPrimitive?.contentOrNull.orEmpty() }.getOrDefault("")

/** 从链接识别扩展卡；编辑器粘贴链接和正文自动识别共用 */
fun detectExtension(url: String): EchoExtension? {
    val lower = url.lowercase(Locale.ROOT)
    return when {
        lower.contains("github.com/") && lower.split("github.com/").getOrNull(1)
            ?.trim('/')?.split('/')?.size?.let { it >= 2 } == true -> {
            EchoExtension("GITHUBPROJ", buildJson { put("repoUrl", url) })
        }
        lower.contains("bilibili.com/video/") -> {
            val id = url.substringAfter("bilibili.com/video/").substringBefore('?').trim('/')
            id.takeIf { it.startsWith("BV", true) }
                ?.let { EchoExtension("VIDEO", buildJson { put("videoId", it) }) }
        }
        lower.contains("youtu.be/") -> {
            val id = url.substringAfter("youtu.be/").substringBefore('?').substringBefore('&')
            id.takeIf { it.isNotBlank() }
                ?.let { EchoExtension("VIDEO", buildJson { put("videoId", id) }) }
        }
        lower.contains("youtube.com/watch") -> {
            val id = url.substringAfter("v=", "").substringBefore('&')
            id.takeIf { it.isNotBlank() }
                ?.let { EchoExtension("VIDEO", buildJson { put("videoId", id) }) }
        }
        lower.contains("youtube.com/shorts/") -> {
            val id = url.substringAfter("/shorts/").substringBefore('?').substringBefore('/')
            id.takeIf { it.isNotBlank() }
                ?.let { EchoExtension("VIDEO", buildJson { put("videoId", id) }) }
        }
        listOf("music.163.com", "y.qq.com", "spotify.com", "music.apple.com")
            .any { lower.contains(it) } -> EchoExtension("MUSIC", buildJson { put("url", url) })
        lower.contains("/status/") && (lower.contains("twitter.com/") || lower.contains("x.com/")) -> {
            val user = url.substringAfter("://").substringAfter('/').substringBefore('/')
            val status = url.substringAfter("/status/").substringBefore('?').substringBefore('/')
            EchoExtension(
                "TWEET",
                buildJson {
                    put("url", url)
                    put("username", user)
                    put("statusId", status)
                }
            )
        }
        else -> null
    }
}

/** 帖子里的扩展卡：优先用服务端 extension，其次从正文链接自动识别 */
fun resolveExtension(echo: Echo): EchoExtension? {
    val explicit = echo.extension
    if (explicit != null && explicit.type.isNotBlank() && explicit.payload != null) return explicit
    val urls = urlPattern.findAll(echo.content).map { it.value.trimEnd('.', ',', '，', '。') }.toList()
    urls.forEach { url -> detectExtension(url)?.let { return it } }
    // 正文就是一条链接时，退化成网站卡
    if (urls.size == 1 && echo.content.trim() == urls.first()) {
        val host = hostOf(urls.first())
        if (host.isNotBlank()) {
            return EchoExtension(
                "WEBSITE",
                buildJson {
                    put("site", urls.first())
                    put("title", host)
                }
            )
        }
    }
    return null
}

private fun buildJson(block: kotlinx.serialization.json.JsonObjectBuilder.() -> Unit): JsonObject =
    kotlinx.serialization.json.buildJsonObject(block)

// ---------- 扩展卡数据缓存（避免列表滚动重复请求） ----------

internal val githubCache = java.util.concurrent.ConcurrentHashMap<String, GithubRepo>()
internal val githubFailedAt = java.util.concurrent.ConcurrentHashMap<String, Long>()
internal val biliCache = java.util.concurrent.ConcurrentHashMap<String, BiliVideo>()
internal val tweetCache = java.util.concurrent.ConcurrentHashMap<String, TweetEmbed>()

internal fun openUri(uriHandler: androidx.compose.ui.platform.UriHandler, url: String) {
    if (url.isNotBlank()) runCatching { uriHandler.openUri(url) }
}

@Composable
fun EchoExtensionCard(
    echo: Echo,
    modifier: Modifier = Modifier,
    metingSourceBase: String? = null
) {
    val extension = resolveExtension(echo) ?: return
    val payload = extension.payload ?: return
    when (extension.type.uppercase(Locale.ROOT)) {
        "GITHUBPROJ" -> GithubRepoCard(payload.str("repoUrl"), modifier)
        "MUSIC" -> MusicExtensionCard(
            rawUrl = payload.str("url"),
            metingSourceBase = metingSourceBase,
            modifier = modifier
        )
        "VIDEO" -> VideoExtensionCard(payload.str("videoId"), modifier)
        "TWEET" -> TweetExtensionCard(
            url = payload.str("url"),
            username = payload.str("username"),
            statusId = payload.str("statusId"),
            modifier = modifier
        )
        "LOCATION" -> LocationExtensionCard(
            name = payload.str("placeholder"),
            lat = payload.str("latitude").toDoubleOrNull(),
            lng = payload.str("longitude").toDoubleOrNull(),
            modifier = modifier
        )
        "WEBSITE" -> WebsiteExtensionCard(
            site = payload.str("site"),
            title = payload.str("title"),
            modifier = modifier
        )
        else -> Unit
    }
}

// ---------- 通用外壳 ----------

@Composable
internal fun CardShell(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    icon, contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                action?.invoke()
            }
            content()
        }
    }
}

@Composable
internal fun OpenAction(url: String) {
    val uriHandler = LocalUriHandler.current
    if (url.isBlank()) return
    TextButton(
        onClick = { openUri(uriHandler, url) },
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
    ) {
        Text("打开", style = MaterialTheme.typography.labelSmall)
        Icon(
            Icons.Filled.OpenInNew, contentDescription = null,
            modifier = Modifier.padding(start = 2.dp).size(13.dp)
        )
    }
}

// ---------- 网站 ----------

@Composable
private fun WebsiteExtensionCard(site: String, title: String, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val host = hostOf(site)
    CardShell("网站", Icons.Filled.Language, modifier) {
        Row(
            Modifier.fillMaxWidth()
                .clickable { openUri(uriHandler, site) }
                .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        (host.ifBlank { site }).trim().take(1).uppercase(),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title.ifBlank { host.ifBlank { site } },
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    host.ifBlank { site },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ---------- GitHub 仓库 ----------
