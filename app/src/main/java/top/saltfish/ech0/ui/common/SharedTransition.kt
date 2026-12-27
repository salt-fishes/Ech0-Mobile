package top.saltfish.ech0.ui.common

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import top.saltfish.ech0.data.Echo
import top.saltfish.ech0.data.net.NetworkPolicy

/** 共享元素注入；未接入共享元素时为空，调用方自动退回淡入淡出 */
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

/** 当前 AnimatedContent 的可见性作用域，必须和 SharedTransitionLayout 同一次转场 */
val LocalSharedVisibilityScope = compositionLocalOf<AnimatedVisibilityScope?> { null }

/** 时间线说说共享 key；需要列表稳定 key，不用列表 index */
fun echoCardKey(echo: Echo): String = "echo:local:${echo.id}"

/** 封面图 key；没有图片时用 id/url 兜底，完全为空则返回 null */
fun echoCoverKey(echo: Echo): String? {
    val file = echo.echo_files.firstOrNull()?.file ?: return null
    val id = file.id.ifBlank { file.url }
    return id.takeIf { it.isNotBlank() }?.let { "image:local:$it" }
}

/** 友链远端说说的共享 key：带实例地址，避免不同实例 id 冲突 */
fun echoRemoteCardKey(remoteBase: String, echo: Echo): String =
    "echo:remote:${remoteBase.trimEnd('/')}:${echo.id}"

fun echoRemoteCoverKey(remoteBase: String, echo: Echo): String? {
    val file = echo.echo_files.firstOrNull()?.file ?: return null
    val id = file.id.ifBlank { file.url }
    return id.takeIf { it.isNotBlank() }
        ?.let { "image:remote:${remoteBase.trimEnd('/')}:$it" }
}

/** 说说内所有图片的共享 key，顺序与 MediaGrid / imageUrlsOf 一致 */
fun echoImageKeys(echo: Echo, remoteBase: String = ""): List<String?> {
    val files = echo.echo_files.mapNotNull { item ->
        item.file?.takeIf { file ->
            (file.category ?: "image") == "image" ||
                (file.content_type ?: "").startsWith("image/")
        }
    }
    val firstFileId = echo.echo_files.firstOrNull()?.file?.id?.ifBlank {
        echo.echo_files.firstOrNull()?.file?.url.orEmpty()
    }
    return files.mapIndexed { index, file ->
        val id = file.id.ifBlank { file.url }
        if (id.isBlank()) {
            null
        } else if (index == 0 && id == firstFileId) {
            if (remoteBase.isBlank()) echoCoverKey(echo)
            else echoRemoteCoverKey(remoteBase, echo)
        } else if (remoteBase.isBlank()) {
            "image:local:$id"
        } else {
            "image:remote:${remoteBase.trimEnd('/')}:$id"
        }
    }
}

/** 说说内所有图片的宽高比，顺序与 echoImageKeys / MediaGrid 一致 */
fun echoImageAspects(echo: Echo): List<Float?> = echo.echo_files.mapNotNull { item ->
    item.file?.takeIf { file ->
        (file.category ?: "image") == "image" ||
            (file.content_type ?: "").startsWith("image/")
    }
}.map { file ->
    val width = file.width ?: 0
    val height = file.height ?: 0
    if (width > 0 && height > 0) width.toFloat() / height else null
}

/**
 * 共享元素在 overlay 里的裁剪：
 * - 保留卡片 / 图片自己的圆角，避免转场时出现直角
 * - 同时按「顶栏下沿 ~ dock 上沿」裁切，帖子被栏位遮挡时不会先浮到栏位上面再闪下去
 */
@OptIn(ExperimentalSharedTransitionApi::class)
private class EchoOverlayClip(
    private val shape: Shape,
    private val topPx: Float,
    private val bottomPx: Float
) : SharedTransitionScope.OverlayClip {
    private val clipPath = Path()
    private val viewportPath = Path()

    override fun getClipPath(
        sharedContentState: SharedTransitionScope.SharedContentState,
        bounds: Rect,
        layoutDirection: LayoutDirection,
        density: Density
    ): Path {
        clipPath.reset()
        when (val outline = shape.createOutline(bounds.size, layoutDirection, density)) {
            is Outline.Rectangle -> clipPath.addRect(outline.rect)
            is Outline.Rounded -> clipPath.addRoundRect(outline.roundRect)
            is Outline.Generic -> clipPath.addPath(outline.path)
        }
        clipPath.translate(Offset(bounds.left, bounds.top))

        if (bottomPx > topPx && bounds.bottom > topPx && bounds.top < bottomPx) {
            viewportPath.reset()
            viewportPath.addRect(
                Rect(bounds.left - 1f, topPx, bounds.right + 1f, bottomPx)
            )
            clipPath.op(clipPath, viewportPath, PathOperation.Intersect)
        }
        return clipPath
    }
}

/** 只保留共享元素自身圆角、不做视口裁剪（用于确实需要越出内容视口的共享元素） */
@OptIn(ExperimentalSharedTransitionApi::class)
private class ShapeOverlayClip(private val shape: Shape) : SharedTransitionScope.OverlayClip {
    private val clipPath = Path()

    override fun getClipPath(
        sharedContentState: SharedTransitionScope.SharedContentState,
        bounds: Rect,
        layoutDirection: LayoutDirection,
        density: Density
    ): Path {
        clipPath.reset()
        when (val outline = shape.createOutline(bounds.size, layoutDirection, density)) {
            is Outline.Rectangle -> clipPath.addRect(outline.rect)
            is Outline.Rounded -> clipPath.addRoundRect(outline.roundRect)
            is Outline.Generic -> clipPath.addPath(outline.path)
        }
        clipPath.translate(Offset(bounds.left, bounds.top))
        return clipPath
    }
}

/** 内容视口（根坐标 px）：顶栏下沿（状态栏 + 72dp）~ dock 上沿（窗口高 - 导航栏 - 88dp） */
data class EchoViewportPx(val topPx: Float, val bottomPx: Float)

/**
 * 计算内容视口：基于真实窗口高度与系统栏 insets，避免不同分辨率 / 手势导航下估算偏差。
 * 共享元素 overlay 裁切与图片查看器 Hero 转场共用，保证都不会压到顶栏与底部 dock。
 */
@Composable
fun rememberEchoViewportPx(): EchoViewportPx {
    val density = LocalDensity.current
    val view = LocalView.current
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val fallbackHeight = LocalConfiguration.current.screenHeightDp.dp
    val rootHeightPx = if (view.height > 0) {
        view.height.toFloat()
    } else {
        with(density) { fallbackHeight.toPx() }
    }
    // 顶栏实底区域 = 状态栏 + 72dp（覆盖页顶栏同高）
    val topPx = with(density) { (statusTop + 72.dp).toPx() }
    // 底部 dock 总高 88dp（含 10+10 外边距与 6+6 内边距）
    val bottomPx = rootHeightPx - with(density) { (navBottom + 88.dp).toPx() }
    return EchoViewportPx(topPx, bottomPx)
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun rememberEchoOverlayClip(shape: Shape): SharedTransitionScope.OverlayClip {
    val viewport = rememberEchoViewportPx()
    return remember(shape, viewport) {
        EchoOverlayClip(shape, viewport.topPx, viewport.bottomPx)
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.echoSharedBounds(
    key: String,
    clipShape: Shape = MaterialTheme.shapes.largeIncreased
): Modifier {
    if (LocalReduceMotion.current) return this
    if (!NetworkPolicy.canLoadBodyImages()) return this
    val sharedScope = LocalSharedTransitionScope.current ?: return this
    val visibilityScope = LocalSharedVisibilityScope.current ?: return this
    val overlayClip = rememberEchoOverlayClip(clipShape)
    return with(sharedScope) {
        this@echoSharedBounds.sharedBounds(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = visibilityScope,
            clipInOverlayDuringTransition = overlayClip
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.echoSharedElement(
    key: String,
    clipShape: Shape = MaterialTheme.shapes.medium,
    /** 是否按列表视口（顶栏 ~ dock）裁剪；false 时仍保留圆角，不会变成直角 */
    viewportClip: Boolean = true
): Modifier {
    if (LocalReduceMotion.current) return this
    if (!NetworkPolicy.canLoadBodyImages()) return this
    val sharedScope = LocalSharedTransitionScope.current ?: return this
    val visibilityScope = LocalSharedVisibilityScope.current ?: return this
    val overlayClip = if (viewportClip) {
        rememberEchoOverlayClip(clipShape)
    } else {
        remember(clipShape) { ShapeOverlayClip(clipShape) }
    }
    return with(sharedScope) {
        this@echoSharedElement.sharedElement(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = visibilityScope,
            clipInOverlayDuringTransition = overlayClip
        )
    }
}
