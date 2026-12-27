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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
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

/** 全屏图片查看的转场阶段：Hero 放大/缩小，Open 可交互 */
private enum class ViewerPhase { Closed, Hero, Open }

/**
 * 根布局里的图片查看器：
 * - 页面始终保留在下面，关闭时不会重建、不会跳回顶部
 * - 用缩略图 bounds 做自定义 hero 放大，进入/退出都是连续动画
 */
@Composable
fun ImageViewerHost() {
    val request = ImageViewerBus.request
    val reduceMotion = LocalReduceMotion.current
    var active by remember { mutableStateOf<ImageViewerRequest?>(null) }
    var phase by remember { mutableStateOf(ViewerPhase.Closed) }
    var page by remember { mutableIntStateOf(0) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(request) {
        if (request != null) {
            active = request
            page = request.initialIndex
            if (request.origins.getOrNull(page) == null) {
                progress.snapTo(1f)
                phase = ViewerPhase.Open
            } else {
                phase = ViewerPhase.Hero
                progress.snapTo(0f)
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = if (reduceMotion) 0 else 300,
                        easing = FastOutSlowInEasing
                    )
                )
                if (phase == ViewerPhase.Hero) phase = ViewerPhase.Open
            }
        } else if (active != null) {
            phase = ViewerPhase.Hero
            progress.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = if (reduceMotion) 0 else 240,
                    easing = FastOutSlowInEasing
                )
            )
            active = null
            phase = ViewerPhase.Closed
        }
    }

    BackHandler(enabled = active != null) { ImageViewerBus.close() }

    val shown = active ?: return
    BoxWithConstraints(Modifier.fillMaxSize().zIndex(30f)) {
        val density = LocalDensity.current
        val widthPx = constraints.maxWidth.toFloat()
        val heightPx = constraints.maxHeight.toFloat()
        val viewport = rememberEchoViewportPx()
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = progress.value))
        )
        if (phase == ViewerPhase.Open && progress.value >= 0.999f) {
            ImageViewerOverlay(
                urls = shown.urls,
                initialIndex = shown.initialIndex,
                onDismiss = { ImageViewerBus.close() },
                onPageChanged = { page = it }
            )
        } else {
            val origin = shown.origins.getOrNull(page)
                ?: shown.origins.firstOrNull { it != null }
                ?: Rect(widthPx / 2f - 1f, heightPx / 2f - 1f, widthPx / 2f + 1f, heightPx / 2f + 1f)
            val aspect = shown.aspects.getOrNull(page)
                ?: (origin.width / origin.height.coerceAtLeast(1f))
            val padding = with(density) { 8.dp.toPx() }
            val target = fitViewerRect(aspect, widthPx, heightPx, padding)
            val p = progress.value.coerceIn(0f, 1f)
            val rect = lerpRect(origin, target, p)
            // 过渡主阶段：图片始终裁在「顶栏下沿 ~ dock 上沿」的内容视口内，圆角保持缩略图圆角；
            // 收尾阶段才平滑放开视口裁剪并把圆角收为直角，与全屏查看器（无圆角、全屏适配）无缝衔接。
            val release = smoothStep(0.72f, 1f, p)
            val clipTop = lerpFloat(viewport.topPx, 0f, release)
            val clipBottom = lerpFloat(viewport.bottomPx, heightPx, release)
            val mediumCornerPx = with(density) {
                (MaterialTheme.shapes.medium as? RoundedCornerShape)
                    ?.topStart
                    ?.toPx(androidx.compose.ui.geometry.Size(100f, 100f), this)
                    ?: 12.dp.toPx()
            }
            val radius = mediumCornerPx * (1f - release)
            Box(
                Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        clipRect(top = clipTop, bottom = clipBottom) {
                            this@drawWithContent.drawContent()
                        }
                    }
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(shown.urls[page])
                        .size(feedImageSize())
                        .crossfade(false)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .offset { IntOffset(rect.left.roundToInt(), rect.top.roundToInt()) }
                        .size(
                            width = with(density) { rect.width.toDp() },
                            height = with(density) { rect.height.toDp() }
                        )
                        .clip(RoundedCornerShape(radius / density.density))
                )
            }
        }
    }
}

private fun smoothStep(edge0: Float, edge1: Float, x: Float): Float {
    if (edge1 <= edge0) return if (x >= edge1) 1f else 0f
    val t = ((x - edge0) / (edge1 - edge0)).coerceIn(0f, 1f)
    return t * t * (3f - 2f * t)
}

private fun lerpFloat(start: Float, end: Float, fraction: Float): Float =
    start + (end - start) * fraction

private fun fitViewerRect(aspect: Float, width: Float, height: Float, padding: Float): Rect {
    val safeAspect = aspect.coerceIn(0.1f, 10f)
    val availableW = (width - padding * 2f).coerceAtLeast(1f)
    val availableH = (height - padding * 2f).coerceAtLeast(1f)
    val rectW = if (availableW / availableH > safeAspect) availableH * safeAspect else availableW
    val rectH = rectW / safeAspect
    return Rect(
        left = (width - rectW) / 2f,
        top = (height - rectH) / 2f,
        right = (width + rectW) / 2f,
        bottom = (height + rectH) / 2f
    )
}

private fun lerpRect(start: Rect, end: Rect, fraction: Float): Rect = Rect(
    left = start.left + (end.left - start.left) * fraction,
    top = start.top + (end.top - start.top) * fraction,
    right = start.right + (end.right - start.right) * fraction,
    bottom = start.bottom + (end.bottom - start.bottom) * fraction
)

/** 全屏图片查看：双指缩放、拖动、双击放大；长按保存 / 分享 */
@Composable
fun ImageViewerOverlay(
    urls: List<String>,
    initialIndex: Int,
    onDismiss: () -> Unit,
    onPageChanged: (Int) -> Unit = {}
) {
    if (urls.isEmpty()) return
    val pager = rememberPagerState(
        initialPage = initialIndex.coerceIn(0, urls.lastIndex),
        pageCount = { urls.size }
    )
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lowData = !top.saltfish.ech0.data.net.NetworkPolicy.canLoadBodyImages()
    var currentScale by remember { mutableFloatStateOf(1f) }
    LaunchedEffect(pager.currentPage) {
        currentScale = 1f
        onPageChanged(pager.currentPage)
    }
    var controlsVisible by remember { mutableStateOf(false) }
    var controlsToken by remember { mutableIntStateOf(0) }
    var chromeVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(240)
        chromeVisible = true
    }
    var toast by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    LaunchedEffect(controlsToken) {
        if (controlsToken > 0) {
            kotlinx.coroutines.delay(2600)
            controlsVisible = false
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
            if (lowData) {
                Column(
                    Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Filled.Image,
                        contentDescription = null,
                        tint = Color.White.copy(0.7f),
                        modifier = Modifier.size(46.dp)
                    )
                    Text(
                        "低流量模式已开启 · 图片未加载",
                        color = Color.White.copy(0.85f),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 10.dp)
                    )
                }
            } else {
                HorizontalPager(
                    state = pager,
                    userScrollEnabled = currentScale <= 1.02f,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    ZoomableImage(
                        url = urls[page],
                        modifier = Modifier,
                        onScaleChanged = { if (page == pager.currentPage) currentScale = it },
                        onLongPress = {
                            controlsVisible = true
                            controlsToken++
                        },
                        onTap = { controlsVisible = false }
                    )
                }
            }
            AnimatedVisibility(
                visible = controlsVisible,
                enter = fadeIn(tween(120)),
                exit = fadeOut(tween(140)),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(12.dp)
            ) {
                VerticalFloatingToolbar(
                    expanded = true,
                    colors = FloatingToolbarDefaults.vibrantFloatingToolbarColors()
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "关闭")
                    }
                    IconButton(
                        enabled = !busy,
                        onClick = {
                            val url = urls.getOrNull(pager.currentPage) ?: return@IconButton
                            scope.launch {
                                busy = true
                                toast = saveImageToGallery(context, url)
                                busy = false
                            }
                        }
                    ) {
                        Icon(
                            Icons.Filled.Download,
                            contentDescription = "保存到相册"
                        )
                    }
                    IconButton(
                        enabled = !busy,
                        onClick = {
                            val url = urls.getOrNull(pager.currentPage) ?: return@IconButton
                            scope.launch {
                                busy = true
                                val message = shareImage(context, url)
                                busy = false
                                if (message != null) toast = message
                            }
                        }
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "分享")
                    }
                }
            }
            if (urls.size > 1 && !lowData && chromeVisible) {
                Text(
                    "${pager.currentPage + 1} / ${urls.size}",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(24.dp)
                )
            }
            toast?.let { message ->
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 72.dp)
                ) { Text(message) }
                androidx.compose.runtime.LaunchedEffect(message) {
                    kotlinx.coroutines.delay(1800)
                    toast = null
                }
            }
        }
}

@Composable
private fun ZoomableImage(
    url: String,
    modifier: Modifier = Modifier,
    onScaleChanged: (Float) -> Unit,
    onLongPress: () -> Unit,
    onTap: () -> Unit = {}
) {
    var scale by remember(url) { mutableFloatStateOf(1f) }
    var offset by remember(url) { mutableStateOf(Offset.Zero) }
    val context = LocalContext.current
    val previewModel = remember(url) {
        ImageRequest.Builder(context)
            .data(url)
            .size(feedImageSize())
            .crossfade(false)
            .build()
    }
    val fullModel = remember(url) {
        ImageRequest.Builder(context)
            .data(url)
            .crossfade(false)
            .build()
    }
    var showFull by remember(url) { mutableStateOf(false) }
    LaunchedEffect(url) {
        kotlinx.coroutines.delay(240)
        showFull = true
    }
    val fullAlpha by animateFloatAsState(
        targetValue = if (showFull) 1f else 0f,
        animationSpec = tween(200),
        label = "fullImage"
    )

    LaunchedEffect(url) { onScaleChanged(1f) }

    Box(
        modifier
            .fillMaxSize()
            // 1x 时不消费单指拖动，让外层 HorizontalPager 负责左右翻页；
            // 双指缩放 / 放大后的单指拖动才由这里消费。
            .pointerInput(url) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var zooming = false
                    do {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.count { it.pressed }
                        val zoomChange = event.calculateZoom()
                        val panChange = event.calculatePan()
                        val isPinch = pressed > 1 || zoomChange != 1f
                        if (isPinch) {
                            zooming = true
                            val next = (scale * zoomChange).coerceIn(1f, 5f)
                            if (next != scale) {
                                scale = next
                                onScaleChanged(next)
                            }
                            offset = if (next > 1f) offset + panChange else Offset.Zero
                            event.changes.forEach { it.consume() }
                        } else if (zooming || scale > 1f) {
                            offset += panChange
                            event.changes.forEach { it.consume() }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
            .pointerInput(url) {
                detectTapGestures(
                    onDoubleTap = {
                        if (scale > 1f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2.5f
                        }
                        onScaleChanged(scale)
                    },
                    onLongPress = { onLongPress() },
                    onTap = { onTap() }
                )
            }
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    translationX = offset.x,
                    translationY = offset.y
                )
        ) {
            AsyncImage(
                model = previewModel,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize().padding(8.dp)
            )
            AsyncImage(
                model = fullModel,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
                    .graphicsLayer(alpha = fullAlpha)
            )
        }
    }
}

private suspend fun downloadImage(url: String): Pair<ByteArray, String>? = runCatching {
    HttpClients.image.newCall(Request.Builder().url(url).get().build()).await().use { resp ->
        if (!resp.isSuccessful) return@use null
        val contentType = resp.body?.contentType()?.toString()
            ?: resp.header("Content-Type")
            ?: "image/jpeg"
        resp.bodyBytes() to contentType.substringBefore(';')
    }
}.getOrNull()

private fun extensionFor(contentType: String): String = when {
    contentType.contains("png", true) -> "png"
    contentType.contains("webp", true) -> "webp"
    contentType.contains("gif", true) -> "gif"
    contentType.contains("heic", true) -> "heic"
    else -> "jpg"
}

private suspend fun saveImageToGallery(
    context: android.content.Context,
    url: String
): String {
    val (bytes, contentType) = downloadImage(url) ?: return "下载失败，请稍后重试"
    return runCatching {
        val ext = extensionFor(contentType)
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "ech0_${System.currentTimeMillis()}.$ext")
            put(MediaStore.Images.Media.MIME_TYPE, contentType)
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Ech0")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return "无法写入相册"
        resolver.openOutputStream(uri)?.use { it.write(bytes) } ?: return "无法写入相册"
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        "已保存到相册"
    }.getOrElse { "保存失败：${it.message ?: "未知错误"}" }
}

private suspend fun shareImage(
    context: android.content.Context,
    url: String
): String? {
    val (bytes, contentType) = downloadImage(url) ?: return "下载失败，请稍后重试"
    return runCatching {
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "ech0_${System.currentTimeMillis()}.${extensionFor(contentType)}")
        file.writeBytes(bytes)
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = contentType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "分享图片"))
        null
    }.getOrElse { "分享失败：${it.message ?: "未知错误"}" }
}
