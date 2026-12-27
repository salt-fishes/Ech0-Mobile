package top.saltfish.ech0.ui.common

import top.saltfish.ech0.ui.events.ImageViewerRequest
import top.saltfish.ech0.ui.events.ImageViewerBus
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.SuggestionChipDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalFloatingToolbar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Size
import kotlinx.coroutines.launch
import okhttp3.Request
import top.saltfish.ech0.data.EchoFile
import top.saltfish.ech0.data.Ech0Api
import top.saltfish.ech0.data.Ech0Store
import top.saltfish.ech0.data.net.HttpClients
import top.saltfish.ech0.data.net.await
import top.saltfish.ech0.data.net.bodyBytes
import java.io.File
import kotlin.math.roundToInt
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun imageUrlsOf(files: List<EchoFile>, baseUrl: String = ""): List<String> = files.mapNotNull { ef ->
    ef.file?.takeIf {
        (it.category ?: "image") == "image" || (it.content_type ?: "").startsWith("image/")
    }?.let {
        if (baseUrl.isBlank()) Ech0Api.resolveUrl(it.url)
        else Ech0Api.resolveUrlWithBase(baseUrl, it.url)
    }
}

@Composable
private fun mediaCorner() = MaterialTheme.shapes.medium

@Composable
private fun BoundedNetImage(
    url: String,
    modifier: Modifier,
    index: Int,
    bounds: MutableMap<Int, Rect>,
    onClick: (Int) -> Unit
) {
    NetImage(
        url = url,
        modifier = modifier
            .onGloballyPositioned { coordinates ->
                bounds[index] = coordinates.boundsInRoot()
            }
            .clickable { onClick(index) }
    )
}

@Composable
fun MediaGrid(
    files: List<EchoFile>,
    layout: String?,
    modifier: Modifier = Modifier,
    baseUrl: String = "",
    imageModifier: @Composable (Int) -> Modifier = { Modifier },
    onImageClick: (Int, List<Rect?>) -> Unit = { _, _ -> }
) {
    val images = files.mapNotNull { ef ->
        ef.file?.takeIf { (it.category ?: "image") == "image" || (it.content_type ?: "").startsWith("image/") }
    }
    if (images.isEmpty()) {
        // 音频/视频附件展示
        files.firstOrNull()?.file?.let { f ->
            val isVideo = f.category == "video" || (f.content_type ?: "").startsWith("video/")
            MediaPlaceholder(icon = if (isVideo) "▶" else "♪", label = f.name ?: "附件")
        }
        return
    }

    val urls = images.map {
        if (baseUrl.isBlank()) Ech0Api.resolveUrl(it.url)
        else Ech0Api.resolveUrlWithBase(baseUrl, it.url)
    }
    // 没有显式布局时跟随设置里的默认布局；none 直接隐藏媒体
    val effectiveLayout = layout ?: Ech0Store.current.defaultLayout
    if (effectiveLayout == "none") return
    val corner = mediaCorner()
    val imageBounds = remember { mutableMapOf<Int, Rect>() }
    val onBoundClick: (Int) -> Unit = { index ->
        onImageClick(index, images.indices.map { imageBounds[it] })
    }
    val aspect = { f: top.saltfish.ech0.data.FileDto ->
        val fw = f.width ?: 0
        val fh = f.height ?: 0
        if (fw > 0 && fh > 0) fw.toFloat() / fh else 4f / 3f
    }

    when {
        urls.size == 1 -> {
            val ar = aspect(images[0]).coerceIn(0.7f, 1.9f)
            BoundedNetImage(
                url = urls[0],
                modifier = modifier
                    .fillMaxWidth()
                    .aspectRatio(ar)
                    .clip(corner)
                    .then(imageModifier(0)),
                index = 0,
                bounds = imageBounds,
                onClick = onBoundClick
            )
        }

        effectiveLayout == "waterfall" && urls.size >= 2 -> {
            Row(modifier.fillMaxWidth()) {
                val cols = listOf(
                    images.indices.filter { it % 2 == 0 },
                    images.indices.filter { it % 2 == 1 }
                )
                cols.forEachIndexed { ci, idxList ->
                    Column(
                        Modifier.weight(1f).padding(horizontal = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val limit = if (ci == 0) (images.size + 1) / 2 else images.size / 2
                        idxList.take(limit).forEach { i ->
                            val ar = aspect(images[i]).coerceIn(0.7f, 1.4f)
                            BoundedNetImage(
                                url = urls[i],
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(ar)
                                    .padding(vertical = 3.dp)
                                    .clip(corner)
                                    .then(imageModifier(i)),
                                index = i,
                                bounds = imageBounds,
                                onClick = onBoundClick
                            )
                        }
                    }
                }
            }
        }

        effectiveLayout == "carousel" -> {
            val pager = rememberPagerState(pageCount = { urls.size })
            Column(modifier.fillMaxWidth()) {
                HorizontalPager(
                    state = pager,
                    pageSpacing = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    BoundedNetImage(
                        url = urls[page],
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(aspect(images[page]).coerceIn(0.75f, 1.6f))
                            .clip(corner)
                            .then(imageModifier(page)),
                        index = page,
                        bounds = imageBounds,
                        onClick = onBoundClick
                    )
                }
                if (urls.size > 1) {
                    Row(
                        Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(urls.size) { dot ->
                            Box(
                                Modifier
                                    .padding(horizontal = 2.dp)
                                    .size(if (dot == pager.currentPage) 7.dp else 5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (dot == pager.currentPage) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(0.35f)
                                    )
                            )
                        }
                    }
                }
            }
        }

        effectiveLayout == "horizontal" -> {
            androidx.compose.foundation.lazy.LazyRow(modifier.fillMaxWidth()) {
                items(urls.size) { i ->
                    BoundedNetImage(
                        url = urls[i],
                        modifier = Modifier
                            .height(200.dp)
                            .aspectRatio(aspect(images[i]).coerceIn(0.75f, 1.4f))
                            .padding(horizontal = 3.dp)
                            .clip(corner)
                            .then(imageModifier(i)),
                        index = i,
                        bounds = imageBounds,
                        onClick = onBoundClick
                    )
                }
            }
        }

        effectiveLayout == "stack" -> {
            Box {
                BoundedNetImage(
                    url = urls[0],
                    modifier = modifier
                        .fillMaxWidth()
                        .aspectRatio(aspect(images[0]).coerceIn(0.75f, 1.6f))
                        .clip(corner)
                        .then(imageModifier(0)),
                    index = 0,
                    bounds = imageBounds,
                    onClick = onBoundClick
                )
                if (urls.size > 1) {
                    Text(
                        "+${urls.size - 1}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(0.45f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        urls.size == 2 -> {
            Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                BoundedNetImage(
                    urls[0],
                    Modifier.weight(1f).aspectRatio(1f).padding(horizontal = 3.dp)
                        .clip(corner).then(imageModifier(0)),
                    index = 0,
                    bounds = imageBounds,
                    onClick = onBoundClick
                )
                BoundedNetImage(
                    urls[1],
                    Modifier.weight(1f).aspectRatio(1f).padding(horizontal = 3.dp)
                        .clip(corner),
                    index = 1,
                    bounds = imageBounds,
                    onClick = onBoundClick
                )
            }
        }

        urls.size == 4 -> {
            Column(modifier.fillMaxWidth()) {
                listOf(0 to 1, 2 to 3).forEach { (a, b) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                        BoundedNetImage(urls[a], Modifier.weight(1f).aspectRatio(1f).padding(horizontal = 3.dp).clip(corner).then(imageModifier(a)), a, imageBounds, onBoundClick)
                        BoundedNetImage(urls[b], Modifier.weight(1f).aspectRatio(1f).padding(horizontal = 3.dp).clip(corner), b, imageBounds, onBoundClick)
                    }
                }
            }
        }

        else -> {
            // 2/3 与 5..9：三列方格
            Column(modifier.fillMaxWidth()) {
                var idx = 0
                urls.chunked(3).forEach { row ->
                    Row(Modifier.fillMaxWidth()) {
                        row.forEach { url ->
                            val index = idx++
                            BoundedNetImage(
                                url,
                                Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(3.dp)
                                    .clip(corner)
                                    .then(imageModifier(index)),
                                index = index,
                                bounds = imageBounds,
                                onClick = onBoundClick
                            )
                        }
                        // 补齐空位
                        repeat(3 - row.size) {
                            Box(Modifier.weight(1f).aspectRatio(1f).padding(3.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NetImage(url: String, modifier: Modifier = Modifier) {
    if (!top.saltfish.ech0.data.net.NetworkPolicy.canLoadBodyImages()) {
        Box(
            modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Image,
                contentDescription = "低流量模式",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f),
                modifier = Modifier.size(24.dp)
            )
        }
        return
    }
    AsyncImage(
        model = ImageRequest.Builder(androidx.compose.ui.platform.LocalContext.current)
            .data(url)
            .size(feedImageSize())
            .crossfade(220)
            .build(),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

@Composable
fun MediaPlaceholder(icon: String, label: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, style = MaterialTheme.typography.titleLarge)
        Text(
            "  $label",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}
