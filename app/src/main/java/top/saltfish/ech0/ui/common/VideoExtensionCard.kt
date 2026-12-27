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

@Composable
internal fun VideoExtensionCard(videoId: String, modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val lowDataMeta = !NetworkPolicy.canLoadExtensionMeta()
    val lowDataCover = !NetworkPolicy.canLoadExtensionCovers()
    val isBili = videoId.startsWith("BV", ignoreCase = true)
    val watchUrl = if (isBili) {
        "https://www.bilibili.com/video/$videoId"
    } else {
        "https://www.youtube.com/watch?v=$videoId"
    }
    val embedUrl = if (isBili) {
        "https://www.bilibili.com/blackboard/html5mobileplayer.html?bvid=$videoId&as_wide=1&high_quality=1&danmaku=0"
    } else {
        "https://www.youtube.com/embed/$videoId?autoplay=1"
    }
    var expanded by remember(videoId) { mutableStateOf(false) }
    var blocked by remember(videoId) { mutableStateOf(false) }
    var biliInfo by remember(videoId) { mutableStateOf(biliCache[videoId]) }

    LaunchedEffect(videoId, lowDataMeta) {
        if (lowDataMeta) return@LaunchedEffect
        if (isBili && biliInfo == null && videoId.isNotBlank()) {
            val fetched = Ech0Api.bilibiliVideo(videoId)
            if (fetched != null) {
                biliCache[videoId] = fetched
                biliInfo = fetched
            }
        }
    }

    // 自动播放视频：仅在用户开启、允许网络且未省流时自动展开内嵌播放器
    LaunchedEffect(videoId, lowDataMeta, lowDataCover) {
        if (!Ech0Store.current.autoPlayVideo) return@LaunchedEffect
        if (lowDataMeta || lowDataCover) return@LaunchedEffect
        if (!NetworkPolicy.canPlayMedia()) return@LaunchedEffect
        expanded = true
    }

    CardShell(
        if (isBili) "Bilibili 视频" else "YouTube 视频",
        Icons.Filled.PlayCircle,
        modifier,
        action = {
            if (expanded) {
                TextButton(
                    onClick = { expanded = false },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) { Text("收起", style = MaterialTheme.typography.labelSmall) }
            } else {
                OpenAction(watchUrl)
            }
        }
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(bottom = 10.dp)
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            if (expanded) {
                InlineWebView(embedUrl, Modifier.fillMaxSize())
            } else {
                val thumb = if (isBili) {
                    biliInfo?.cover.orEmpty().replaceFirst("http://", "https://")
                } else {
                    "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
                }
                if (!lowDataCover && thumb.isNotBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(thumb)
                            .apply {
                                if (isBili) {
                                    addHeader("Referer", "https://www.bilibili.com/")
                                }
                            }
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                    Modifier
                        .fillMaxSize()
                        .clickable {
                            if (NetworkPolicy.canPlayMedia()) {
                                blocked = false
                                expanded = true
                            } else {
                                blocked = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = "播放",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }
        }
        val infoText = when {
            blocked -> "仅 Wi-Fi 播放已开启"
            isBili -> biliInfo?.title.orEmpty().ifBlank { "Bilibili · $videoId" }
            else -> "YouTube · youtu.be/$videoId"
        }
        Text(
            infoText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 10.dp)
        )
    }
}

// ---------- X 推文 ----------
