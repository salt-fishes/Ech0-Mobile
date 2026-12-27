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
import top.saltfish.ech0.data.MusicLookupResult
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

private data class MusicCacheEntry(val track: MusicTrack, val at: Long)

private val musicCache = java.util.concurrent.ConcurrentHashMap<String, MusicCacheEntry>()
private val musicFailedAt = java.util.concurrent.ConcurrentHashMap<String, Long>()
private const val MusicCacheTtlMs = 5 * 60 * 1000L
private const val MusicFailureCooldownMs = 2 * 60 * 1000L


@Composable
internal fun MusicExtensionCard(
    rawUrl: String,
    metingSourceBase: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val lowData = !NetworkPolicy.canLoadExtensionMeta()
    val link = remember(rawUrl) { MusicLinks.parse(rawUrl) }
    val shortLink = remember(rawUrl) { MusicLinks.isKnownShortLink(rawUrl) }
    // 短链先算作支持，等 OkHttp 跟随 302 后再解析；未知链接才直接交给浏览器
    val supported = link != null || shortLink
    val cacheKey = remember(rawUrl, metingSourceBase) {
        rawUrl + "|" + metingSourceBase.orEmpty()
    }
    val cachedTrack = remember(cacheKey) {
        musicCache[cacheKey]
            ?.takeIf { System.currentTimeMillis() - it.at < MusicCacheTtlMs }
            ?.track
    }
    val recentFailure = remember(cacheKey) {
        musicFailedAt[cacheKey]?.let {
            System.currentTimeMillis() - it < MusicFailureCooldownMs
        } == true
    }
    var track by remember(cacheKey) { mutableStateOf<MusicTrack?>(cachedTrack) }
    var loading by remember(cacheKey) { mutableStateOf(false) }
    var failed by remember(cacheKey) { mutableStateOf(cachedTrack == null && recentFailure) }
    var noSourceMessage by remember(cacheKey) { mutableStateOf<String?>(null) }
    var blocked by remember(cacheKey) { mutableStateOf(false) }
    var preparing by remember(cacheKey) { mutableStateOf(false) }
    var playError by remember(cacheKey) { mutableStateOf<String?>(null) }
    var player by remember(cacheKey) { mutableStateOf<MediaPlayer?>(null) }
    var playing by remember(cacheKey) { mutableStateOf(false) }
    var position by remember(cacheKey) { mutableLongStateOf(0L) }
    var duration by remember(cacheKey) { mutableLongStateOf(0L) }
    // -1 表示没有在拖动；拖动时 UI 跟手，松手后再 seek，避免进度被播放器覆盖
    var seekPosition by remember(cacheKey) { mutableLongStateOf(-1L) }

    val platform = when (link?.server) {
        "netease" -> "网易云音乐"
        "tencent" -> "QQ 音乐"
        "apple" -> "Apple Music"
        else -> if (shortLink) "网易云音乐" else "音乐"
    }

    fun releasePlayer() {
        runCatching { player?.release() }
        player = null
        playing = false
    }

    suspend fun loadTrack(): MusicTrack? {
        loading = true
        val result = try {
            Ech0Api.lookupMusic(rawUrl, sourceBase = metingSourceBase)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            MusicLookupResult.Failed
        } finally {
            loading = false
        }
        return when (result) {
            is MusicLookupResult.Track -> {
                val fetched = result.track
                musicCache[cacheKey] = MusicCacheEntry(fetched, System.currentTimeMillis())
                musicFailedAt.remove(cacheKey)
                track = fetched
                failed = false
                noSourceMessage = null
                playError = null
                fetched
            }
            is MusicLookupResult.NoSource -> {
                musicFailedAt.remove(cacheKey)
                failed = false
                noSourceMessage = if (result.remote) "来源实例未配置音乐源" else "当前实例未配置音乐源"
                null
            }
            MusicLookupResult.Failed -> {
                musicFailedAt[cacheKey] = System.currentTimeMillis()
                failed = true
                noSourceMessage = null
                null
            }
        }
    }

    fun preparePlayer(t: MusicTrack, localFile: File?) {
        val mp = runCatching { MediaPlayer() }.getOrNull()
        if (mp == null) {
            playError = "无法创建播放器"
            return
        }
        player = mp
        val ready = runCatching {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            mp.setOnPreparedListener {
                duration = it.duration.toLong().coerceAtLeast(0L)
                runCatching { it.start() }
                    .onSuccess {
                        playing = true
                        playError = null
                    }
                    .onFailure {
                        playing = false
                        playError = "播放失败"
                    }
            }
            mp.setOnCompletionListener {
                playing = false
                position = 0L
                seekPosition = -1L
                runCatching { it.seekTo(0) }
            }
            mp.setOnErrorListener { _, what, extra ->
                playing = false
                seekPosition = -1L
                playError = "播放失败（$what/$extra）"
                // 缓存文件损坏时删掉，下次点重试会重新下载
                if (localFile != null) runCatching { localFile.delete() }
                runCatching { mp.release() }
                if (player === mp) player = null
                true
            }
            if (localFile != null) {
                mp.setDataSource(localFile.absolutePath)
            } else {
                mp.setDataSource(
                    context,
                    Uri.parse(t.url),
                    mapOf(
                        "User-Agent" to HttpClients.BrowserUserAgent,
                        "Referer" to "https://music.163.com/"
                    )
                )
            }
            mp.prepareAsync()
        }
        if (ready.isFailure) {
            releasePlayer()
            playError = ready.exceptionOrNull()?.message ?: "播放失败"
        }
    }

    fun startOrToggle() {
        if (!NetworkPolicy.canPlayMedia()) {
            blocked = true
            return
        }
        blocked = false
        val existing = player
        if (existing != null) {
            runCatching {
                if (existing.isPlaying) {
                    existing.pause()
                    playing = false
                } else {
                    existing.start()
                    playing = true
                    playError = null
                }
            }.onFailure { playError = "播放失败" }
            return
        }
        if (!supported) {
            openUri(uriHandler, rawUrl)
            return
        }
        if (noSourceMessage != null) {
            openUri(uriHandler, rawUrl)
            return
        }
        val t = track
        if (t == null) {
            if (link?.server == "apple") {
                openUri(uriHandler, rawUrl)
                return
            }
            if (!loading && !preparing) {
                scope.launch {
                    if (loadTrack() != null) startOrToggle()
                }
            }
            return
        }
        if (preparing) return
        preparing = true
        playError = null
        scope.launch {
            val local = try {
                downloadMusicFile(context, t.url)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
            preparing = false
            if (!NetworkPolicy.canPlayMedia()) {
                blocked = true
                return@launch
            }
            // 优先播放 OkHttp 下载好的本地文件：和网页一样走应用网络栈，
            // 避免 MediaPlayer 自己联网时不走代理、不跟随重定向、IPv6 卡住等问题。
            preparePlayer(t, local)
        }
    }

    val serverVersion = Ech0Store.current.serverVersion
    LaunchedEffect(rawUrl, metingSourceBase, lowData, serverVersion) {
        if (!supported || link?.server == "apple") {
            loading = false
            failed = false
            noSourceMessage = null
            return@LaunchedEffect
        }
        if (track != null) {
            loading = false
            return@LaunchedEffect
        }
        // 低流量模式不预取元数据；用户点播放时再取
        if (lowData) {
            loading = false
            return@LaunchedEffect
        }
        val failedAt = musicFailedAt[cacheKey]
        if (failedAt != null && System.currentTimeMillis() - failedAt < MusicFailureCooldownMs) {
            loading = false
            failed = true
            return@LaunchedEffect
        }
        loadTrack()
    }

    LaunchedEffect(playing) {
        while (playing) {
            position = runCatching { player?.currentPosition?.toLong() ?: 0L }.getOrDefault(0L)
            delay(500)
        }
    }

    DisposableEffect(rawUrl) {
        onDispose {
            releasePlayer()
        }
    }

    CardShell("音乐 · $platform", Icons.Filled.MusicNote, modifier, action = { OpenAction(rawUrl) }) {
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, end = 8.dp, top = 4.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                val cover = track?.cover.orEmpty()
                if (NetworkPolicy.canLoadExtensionCovers() && cover.isNotBlank()) {
                    AsyncImage(
                        model = cover,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        Icons.Filled.MusicNote, contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    track?.name?.takeIf { it.isNotBlank() }
                        ?: if (loading) "正在获取音乐…" else platform,
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    when {
                        !supported -> "无法识别这个音乐链接，点按打开"
                        noSourceMessage != null -> "$noSourceMessage，点按打开"
                        blocked -> "仅 Wi-Fi 播放已开启"
                        preparing -> "正在缓冲…"
                        playError != null -> "播放失败，点按重试"
                        track?.artist?.takeIf { it.isNotBlank() } != null -> track?.artist.orEmpty()
                        failed -> "音乐信息加载失败，点按重试"
                        else -> platform
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (track != null && duration > 0L) {
                    val shownPosition = (if (seekPosition >= 0L) seekPosition else position)
                        .coerceIn(0L, duration)
                    Ech0Slider(
                        value = shownPosition.toFloat(),
                        onValueChange = { seekPosition = it.toLong() },
                        onValueChangeFinished = {
                            val target = seekPosition.coerceIn(0L, duration)
                            runCatching { player?.seekTo(target.toInt()) }
                            position = target
                            seekPosition = -1L
                        },
                        valueRange = 0f..duration.toFloat(),
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
                    )
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            formatMillis(shownPosition),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.weight(1f))
                        Text(
                            formatMillis(duration),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.width(6.dp))
            FilledIconButton(
                onClick = { startOrToggle() },
                enabled = !preparing && (!loading || track != null)
            ) {
                if (preparing || (loading && track == null)) {
                    Ech0Loading(
                        size = 20.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        when {
                            !supported || noSourceMessage != null -> Icons.Filled.OpenInNew
                            playing -> Icons.Filled.Pause
                            failed && track == null -> Icons.Filled.PlayCircle
                            else -> Icons.Filled.PlayArrow
                        },
                        contentDescription = when {
                            !supported || noSourceMessage != null -> "打开"
                            playing -> "暂停"
                            else -> "播放"
                        }
                    )
                }
            }
        }
    }
}

private const val MusicFileMinBytes = 32 * 1024L

/**
 * 网页端把 meting 的 url 直接交给 <audio>，由浏览器网络栈处理 302 / 代理 / IPv6。
 * Android 的 MediaPlayer 自己联网时这些行为都不一致，所以这里先用 OkHttp
 * （和站点 API 同一套代理、DNS、重定向）把音频完整取到本地，再交给 MediaPlayer 解码。
 */
private suspend fun downloadMusicFile(context: Context, rawUrl: String): File? =
    withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "music").apply { mkdirs() }
        val key = MessageDigest.getInstance("SHA-256")
            .digest(rawUrl.toByteArray())
            .joinToString("") { "%02x".format(it.toInt() and 0xff) }
        val target = File(dir, "$key.audio")
        if (target.length() > MusicFileMinBytes) return@withContext target
        val tmp = File(dir, "$key.part")
        val request = Request.Builder()
            .url(rawUrl)
            .header("Referer", "https://music.163.com/")
            .get()
            .build()

        suspend fun attempt(client: OkHttpClient): Boolean = try {
            client.newCall(request).await().use { resp ->
                if (!resp.isSuccessful) return@use false
                val type = resp.header("Content-Type").orEmpty().lowercase(Locale.ROOT)
                if (type.isNotBlank() &&
                    !type.startsWith("audio/") &&
                    !type.contains("octet-stream")
                ) {
                    return@use false
                }
                val body = resp.body ?: return@use false
                body.byteStream().use { input ->
                    tmp.outputStream().use { output -> input.copyTo(output) }
                }
                tmp.length() > MusicFileMinBytes
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            false
        }

        var ok = attempt(HttpClients.media)
        // 国内音频 CDN 在代理下经常不通；配了代理时再直连试一次
        if (!ok && Ech0Store.current.proxyUrl.isNotBlank()) {
            ok = attempt(HttpClients.mediaDirect)
        }
        if (!ok) {
            runCatching { tmp.delete() }
            return@withContext null
        }
        if (!tmp.renameTo(target)) {
            runCatching { tmp.copyTo(target, overwrite = true) }
            runCatching { tmp.delete() }
        }
        // 缓存目录里只保留最近 20 首
        runCatching {
            dir.listFiles()
                ?.filter { it.extension == "audio" }
                ?.sortedByDescending { it.lastModified() }
                ?.drop(20)
                ?.forEach { it.delete() }
        }
        target.takeIf { it.length() > MusicFileMinBytes }
    }

private fun formatMillis(value: Long): String {
    if (value <= 0L) return "00:00"
    val total = value / 1000
    return String.format(Locale.US, "%02d:%02d", total / 60, total % 60)
}

// ---------- 视频 ----------
