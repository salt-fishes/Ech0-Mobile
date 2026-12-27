@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package top.saltfish.ech0.ui.common

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/**
 * M3E 按压反馈：把同一个 interactionSource 传给 clickable / Surface，
 * 按下时用 fastSpatialSpec 弹簧轻微缩放；减少动效时直接跳过。
 */
@Composable
fun Modifier.ech0PressScale(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true,
    pressedScale: Float = 0.97f
): Modifier {
    val reduceMotion = LocalReduceMotion.current
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && pressed && !reduceMotion) pressedScale else 1f,
        animationSpec = if (reduceMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "ech0PressScale"
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * 分区 / 卡片入场：淡入 + 轻微上移 + 缩放，按 index 做短延迟。
 * 仅用于会随页面生命周期重建的内容（避免在 Lazy 列表滚动时反复播放）；减少动效时直接到位。
 */
@Composable
fun Modifier.ech0Enter(
    index: Int = 0,
    key: Any? = Unit,
    distance: Dp = 14.dp,
    scaleFrom: Float = 0.97f
): Modifier {
    val reduceMotion = LocalReduceMotion.current
    val spec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    // rememberSaveable：Lazy 列表项滚出再滚回、或旋转重建时都不重播
    var progress by rememberSaveable(key) { mutableFloatStateOf(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(key) {
        if (reduceMotion) {
            progress = 1f
            return@LaunchedEffect
        }
        if (progress >= 1f) return@LaunchedEffect
        val wait = index.coerceIn(0, 8) * 45L
        if (wait > 0) delay(wait)
        androidx.compose.animation.core.animate(
            initialValue = progress,
            targetValue = 1f,
            animationSpec = spec
        ) { value, _ ->
            progress = value
        }
        progress = 1f
    }
    return graphicsLayer {
        val p = progress
        alpha = p
        translationY = (1f - p) * distance.toPx()
        val s = scaleFrom + (1f - scaleFrom) * p
        scaleX = s
        scaleY = s
    }
}

/** 数字 / 状态文案变化时的轻量切换：淡入 + 上下滑动，减少动效时纯切换 */
@Composable
fun Ech0AnimatedText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    contentAlignment: Alignment = Alignment.CenterStart
) {
    val reduceMotion = LocalReduceMotion.current
    val enterSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    val exitSpec = MaterialTheme.motionScheme.fastSpatialSpec<IntOffset>()
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            if (reduceMotion) {
                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
            } else {
                (fadeIn(tween(180)) + slideInVertically(
                    animationSpec = enterSpec
                ) { it / 2 }).togetherWith(
                    fadeOut(tween(100)) + slideOutVertically(
                        animationSpec = exitSpec
                    ) { -it / 2 }
                )
            }
        },
        contentAlignment = contentAlignment,
        label = "ech0AnimatedText"
    ) { value ->
        Text(
            text = value,
            modifier = modifier,
            style = style,
            color = color,
            maxLines = maxLines,
            overflow = overflow
        )
    }
}
