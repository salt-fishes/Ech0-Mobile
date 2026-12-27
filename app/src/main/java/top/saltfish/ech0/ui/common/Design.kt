@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package top.saltfish.ech0.ui.common

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ButtonGroupScope
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.rememberSliderState
import androidx.compose.material3.toPath
import androidx.compose.material3.toShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.RoundedPolygon
import coil.compose.AsyncImage
import java.io.File
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import kotlin.math.abs

/** 统一水平边距：内容与页头都对齐这一条线（MD3 8dp 体系） */
val ContentPadding = 16.dp

// ---------- M3 强调型缓动曲线（页面/转场用 duration+easing；组件用 MotionScheme 弹簧） ----------

object M3Easing {
    val Emphasized = androidx.compose.animation.core.CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val EmphasizedDecelerate = androidx.compose.animation.core.CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val EmphasizedAccelerate = androidx.compose.animation.core.CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
}

// ---------- Material 3 Expressive 主题 ----------
// 品牌种子蓝（承接旧版 accent），Android 12+ 优先动态取色（Material You 规范），低版本回落品牌色

/** 统一圆角层级：feed/设置 20dp，Hero 28dp，编辑器 sheet 32dp */
private val Ech0Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    largeIncreased = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(32.dp),
    extraExtraLarge = RoundedCornerShape(48.dp)
)

/** MaterialShapes 形变：在两种 RoundedPolygon 之间按 progress 插值成 Shape。 */
@Composable
fun rememberMorphShape(
    from: RoundedPolygon,
    to: RoundedPolygon,
    progress: Float
): Shape {
    val morph = remember(from, to) { Morph(from, to) }
    return remember(morph, progress) {
        object : Shape {
            override fun createOutline(
                size: androidx.compose.ui.geometry.Size,
                layoutDirection: LayoutDirection,
                density: Density
            ): Outline {
                val path = Path()
                morph.toPath(progress.coerceIn(0f, 1f), path)
                val bounds = path.getBounds()
                if (bounds.width > 0f && bounds.height > 0f) {
                    val scale = minOf(
                        size.width / bounds.width,
                        size.height / bounds.height
                    )
                    path.transform(Matrix().apply { scale(scale, scale) })
                    path.transform(
                        Matrix().apply {
                            translate(
                                -bounds.left * scale + (size.width - bounds.width * scale) / 2f,
                                -bounds.top * scale + (size.height - bounds.height * scale) / 2f
                            )
                        }
                    )
                }
                return Outline.Generic(path)
            }
        }
    }
}

/**
 * M3E 图标徽章：用 MaterialShapes 形状替代千篇一律的圆形底。
 * morphFrom 非空且 animateOnEnter 时，入场从 morphFrom 形变到 shape，形成 Expressive 品牌动效。
 */
@Composable
fun Ech0ShapeBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    shape: RoundedPolygon = MaterialShapes.Cookie4Sided,
    morphFrom: RoundedPolygon? = null,
    animateOnEnter: Boolean = false
) {
    val reduceMotion = LocalReduceMotion.current
    val enterSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val progress = remember(morphFrom, shape, animateOnEnter, reduceMotion) {
        Animatable(if (morphFrom != null && animateOnEnter && !reduceMotion) 0f else 1f)
    }
    LaunchedEffect(morphFrom, shape, animateOnEnter, reduceMotion) {
        if (morphFrom != null && animateOnEnter && !reduceMotion) {
            progress.animateTo(1f, enterSpec)
        }
    }
    val badgeShape = if (morphFrom != null) {
        rememberMorphShape(morphFrom, shape, progress.value)
    } else {
        shape.toShape()
    }
    Surface(
        modifier = modifier.size(size),
        shape = badgeShape,
        color = containerColor,
        contentColor = contentColor
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(iconSize))
        }
    }
}

/** 全局减少动效：应用内设置 + 系统“移除动画”都应命中 */
val LocalReduceMotion = staticCompositionLocalOf { false }

/**
 * M3E tonal 胶囊 chip：统一替代 SuggestionChip / AssistChip / InputChip。
 * 选中时颜色平滑过渡，按压缩放，支持前后图标。
 */
@Composable
fun Ech0Chip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    trailingContentDescription: String? = null,
    selected: Boolean = false
) {
    val interaction = remember { MutableInteractionSource() }
    val container by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.secondaryContainer,
        animationSpec = tween(160),
        label = "ech0ChipContainer"
    )
    val content by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSecondaryContainer,
        animationSpec = tween(160),
        label = "ech0ChipContent"
    )
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = MaterialTheme.shapes.small,
        color = container,
        contentColor = content,
        modifier = modifier.ech0PressScale(interaction, pressedScale = 0.93f)
    ) {
        Row(
            Modifier.padding(
                start = if (leadingIcon != null) 8.dp else 12.dp,
                end = if (trailingIcon != null) 8.dp else 12.dp,
                top = 6.dp,
                bottom = 6.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(16.dp))
            }
            Text(label, style = MaterialTheme.typography.labelLargeEmphasized, maxLines = 1)
            if (trailingIcon != null) {
                Icon(
                    trailingIcon,
                    contentDescription = trailingContentDescription,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private val LightColors = lightColorScheme(
    primary = Color(0xFF0B57D0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6E3FF),
    onPrimaryContainer = Color(0xFF00174A),
    inversePrimary = Color(0xFFAEC6FF),
    secondary = Color(0xFF575E71),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDBE2F9),
    onSecondaryContainer = Color(0xFF141B2C),
    tertiary = Color(0xFF715573),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFAD8F8),
    onTertiaryContainer = Color(0xFF29132D),
    background = Color(0xFFF8F9FF),
    onBackground = Color(0xFF191C20),
    surface = Color(0xFFF8F9FF),
    onSurface = Color(0xFF191C20),
    surfaceVariant = Color(0xFFE1E2EC),
    onSurfaceVariant = Color(0xFF44474E),
    surfaceDim = Color(0xFFD8DAE0),
    surfaceBright = Color(0xFFF8F9FF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF2F3FA),
    surfaceContainer = Color(0xFFECEEF5),
    surfaceContainerHigh = Color(0xFFE6E8EF),
    surfaceContainerHighest = Color(0xFFE1E2E9),
    outline = Color(0xFF74777F),
    outlineVariant = Color(0xFFC4C6D0),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    inverseSurface = Color(0xFF2E3036),
    inverseOnSurface = Color(0xFFF0F0F7),
    surfaceTint = Color(0xFF0B57D0)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA6C8FF),
    onPrimary = Color(0xFF002B6F),
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = Color(0xFFD6E3FF),
    inversePrimary = Color(0xFF0B57D0),
    secondary = Color(0xFFBFC6DC),
    onSecondary = Color(0xFF293041),
    secondaryContainer = Color(0xFF3F4759),
    onSecondaryContainer = Color(0xFFDBE2F9),
    tertiary = Color(0xFFDFBBDF),
    onTertiary = Color(0xFF3F2842),
    tertiaryContainer = Color(0xFF573E59),
    onTertiaryContainer = Color(0xFFFAD8F8),
    background = Color(0xFF111318),
    onBackground = Color(0xFFE2E2E9),
    surface = Color(0xFF111318),
    onSurface = Color(0xFFE2E2E9),
    surfaceVariant = Color(0xFF44474E),
    onSurfaceVariant = Color(0xFFC4C6D0),
    surfaceDim = Color(0xFF111318),
    surfaceBright = Color(0xFF37393E),
    surfaceContainerLowest = Color(0xFF0C0E13),
    surfaceContainerLow = Color(0xFF191C20),
    surfaceContainer = Color(0xFF1D2024),
    surfaceContainerHigh = Color(0xFF282A2F),
    surfaceContainerHighest = Color(0xFF33353A),
    outline = Color(0xFF8E9099),
    outlineVariant = Color(0xFF44474E),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    inverseSurface = Color(0xFFE2E2E9),
    inverseOnSurface = Color(0xFF2E3036),
    surfaceTint = Color(0xFFA6C8FF)
)

private fun hsl(h: Float, s: Float, l: Float): Color {
    val hue = ((h % 360f) + 360f) % 360f
    val sat = s.coerceIn(0f, 1f)
    val light = l.coerceIn(0f, 1f)
    val c = (1f - abs(2f * light - 1f)) * sat
    val x = c * (1f - abs((hue / 60f) % 2f - 1f))
    val m = light - c / 2f
    val (r, g, b) = when {
        hue < 60f -> Triple(c, x, 0f)
        hue < 120f -> Triple(x, c, 0f)
        hue < 180f -> Triple(0f, c, x)
        hue < 240f -> Triple(0f, x, c)
        hue < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(r + m, g + m, b + m, 1f)
}

private fun seedHueSat(seed: Color): Pair<Float, Float> {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(seed.toArgb(), hsv)
    return hsv[0] to hsv[1].coerceIn(0.30f, 0.85f)
}

/** 自定义色的浅色方案：以种子色的色相生成一套连贯的 tonal 角色 */
private fun seedLightScheme(seed: Color): ColorScheme {
    val (h, s) = seedHueSat(seed)
    val primary = hsl(h, s, 0.40f)
    val tertiaryHue = h + 62f
    return lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = hsl(h, s * 0.45f, 0.90f),
        onPrimaryContainer = hsl(h, s * 0.55f, 0.15f),
        inversePrimary = hsl(h, s * 0.55f, 0.80f),
        secondary = hsl(h, s * 0.28f, 0.40f),
        onSecondary = Color.White,
        secondaryContainer = hsl(h, s * 0.24f, 0.91f),
        onSecondaryContainer = hsl(h, s * 0.40f, 0.16f),
        tertiary = hsl(tertiaryHue, s * 0.38f, 0.42f),
        onTertiary = Color.White,
        tertiaryContainer = hsl(tertiaryHue, s * 0.30f, 0.92f),
        onTertiaryContainer = hsl(tertiaryHue, s * 0.35f, 0.18f),
        background = hsl(h, 0.10f, 0.985f),
        onBackground = hsl(h, 0.14f, 0.10f),
        surface = hsl(h, 0.10f, 0.985f),
        onSurface = hsl(h, 0.14f, 0.10f),
        surfaceVariant = hsl(h, 0.12f, 0.90f),
        onSurfaceVariant = hsl(h, 0.10f, 0.30f),
        surfaceTint = primary,
        surfaceDim = hsl(h, 0.10f, 0.86f),
        surfaceBright = hsl(h, 0.08f, 0.99f),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = hsl(h, 0.10f, 0.965f),
        surfaceContainer = hsl(h, 0.10f, 0.94f),
        surfaceContainerHigh = hsl(h, 0.09f, 0.915f),
        surfaceContainerHighest = hsl(h, 0.08f, 0.89f),
        outline = hsl(h, 0.08f, 0.50f),
        outlineVariant = hsl(h, 0.08f, 0.80f),
        error = Color(0xFFB3261E),
        onError = Color.White,
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF410E0B),
        inverseSurface = Color(0xFF2E3036),
        inverseOnSurface = Color(0xFFF0F0F7),
        scrim = Color.Black
    )
}

/** 自定义色的深色方案 */
private fun seedDarkScheme(seed: Color): ColorScheme {
    val (h, s) = seedHueSat(seed)
    val primary = hsl(h, s * 0.62f, 0.80f)
    val tertiaryHue = h + 62f
    return darkColorScheme(
        primary = primary,
        onPrimary = hsl(h, s * 0.70f, 0.16f),
        primaryContainer = hsl(h, s * 0.42f, 0.30f),
        onPrimaryContainer = hsl(h, s * 0.45f, 0.92f),
        inversePrimary = hsl(h, s, 0.40f),
        secondary = hsl(h, s * 0.20f, 0.80f),
        onSecondary = hsl(h, s * 0.30f, 0.18f),
        secondaryContainer = hsl(h, s * 0.22f, 0.28f),
        onSecondaryContainer = hsl(h, s * 0.35f, 0.90f),
        tertiary = hsl(tertiaryHue, s * 0.35f, 0.80f),
        onTertiary = hsl(tertiaryHue, s * 0.40f, 0.16f),
        tertiaryContainer = hsl(tertiaryHue, s * 0.28f, 0.28f),
        onTertiaryContainer = hsl(tertiaryHue, s * 0.30f, 0.92f),
        background = hsl(h, 0.12f, 0.06f),
        onBackground = hsl(h, 0.08f, 0.92f),
        surface = hsl(h, 0.12f, 0.06f),
        onSurface = hsl(h, 0.08f, 0.92f),
        surfaceVariant = hsl(h, 0.10f, 0.25f),
        onSurfaceVariant = hsl(h, 0.08f, 0.80f),
        surfaceTint = primary,
        surfaceDim = hsl(h, 0.12f, 0.06f),
        surfaceBright = hsl(h, 0.10f, 0.22f),
        surfaceContainerLowest = hsl(h, 0.12f, 0.03f),
        surfaceContainerLow = hsl(h, 0.11f, 0.10f),
        surfaceContainer = hsl(h, 0.11f, 0.13f),
        surfaceContainerHigh = hsl(h, 0.10f, 0.16f),
        surfaceContainerHighest = hsl(h, 0.09f, 0.20f),
        outline = hsl(h, 0.08f, 0.60f),
        outlineVariant = hsl(h, 0.08f, 0.30f),
        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),
        inverseSurface = Color(0xFFE2E2E9),
        inverseOnSurface = Color(0xFF2E3036),
        scrim = Color.Black
    )
}

@Composable
fun Ech0Theme(
    darkTheme: Boolean,
    dynamicColor: Boolean = true,
    accentSeed: Long = 0xFF0B57D0,
    textScale: Float = 1f,
    lineHeightScale: Float = 1f,
    amoledBlack: Boolean = false,
    highContrast: Boolean = false,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit
) {
    val baseScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> seedDarkScheme(Color(accentSeed))
        else -> seedLightScheme(Color(accentSeed))
    }
    val colorScheme = baseScheme
        .let { if (darkTheme && amoledBlack) it.amoled() else it }
        .let { if (highContrast) it.highContrast(darkTheme) else it }
    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        typography = scaledTypography(lineHeightScale),
        shapes = Ech0Shapes,
        motionScheme = MotionScheme.expressive(),
        content = {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalReduceMotion provides reduceMotion,
                LocalDensity provides Density(
                    density = density.density,
                    fontScale = (density.fontScale * textScale).coerceIn(0.7f, 2.0f)
                )
            ) {
                content()
            }
        }
    )
}

private fun ColorScheme.amoled(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceBright = Color(0xFF2A2A2A),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF090909),
    surfaceContainer = Color(0xFF111111),
    surfaceContainerHigh = Color(0xFF1A1A1A),
    surfaceContainerHighest = Color(0xFF222222)
)

private fun ColorScheme.highContrast(dark: Boolean): ColorScheme = copy(
    onBackground = if (dark) Color.White else Color.Black,
    onSurface = if (dark) Color.White else Color.Black,
    onSurfaceVariant = if (dark) Color(0xFFF0F0F0) else Color(0xFF1A1A1A),
    outline = if (dark) Color(0xFFD8D8D8) else Color(0xFF303030),
    outlineVariant = if (dark) Color(0xFF9A9A9A) else Color(0xFF5A5A5A)
)

private fun scaledTypography(scale: Float): Typography {
    val s = scale.coerceIn(0.8f, 1.6f)
    fun androidx.compose.ui.text.TextStyle.scaled() = copy(lineHeight = lineHeight * s)
    val t = Typography()
    return Typography(
        displayLarge = t.displayLarge.scaled(),
        displayMedium = t.displayMedium.scaled(),
        displaySmall = t.displaySmall.scaled(),
        headlineLarge = t.headlineLarge.scaled(),
        headlineMedium = t.headlineMedium.scaled(),
        headlineSmall = t.headlineSmall.scaled(),
        titleLarge = t.titleLarge.scaled(),
        titleMedium = t.titleMedium.scaled(),
        titleSmall = t.titleSmall.scaled(),
        bodyLarge = t.bodyLarge.scaled(),
        bodyMedium = t.bodyMedium.scaled(),
        bodySmall = t.bodySmall.scaled(),
        labelLarge = t.labelLarge.scaled(),
        labelMedium = t.labelMedium.scaled(),
        labelSmall = t.labelSmall.scaled(),
        displayLargeEmphasized = t.displayLargeEmphasized.scaled(),
        displayMediumEmphasized = t.displayMediumEmphasized.scaled(),
        displaySmallEmphasized = t.displaySmallEmphasized.scaled(),
        headlineLargeEmphasized = t.headlineLargeEmphasized.scaled(),
        headlineMediumEmphasized = t.headlineMediumEmphasized.scaled(),
        headlineSmallEmphasized = t.headlineSmallEmphasized.scaled(),
        titleLargeEmphasized = t.titleLargeEmphasized.scaled(),
        titleMediumEmphasized = t.titleMediumEmphasized.scaled(),
        titleSmallEmphasized = t.titleSmallEmphasized.scaled(),
        bodyLargeEmphasized = t.bodyLargeEmphasized.scaled(),
        bodyMediumEmphasized = t.bodyMediumEmphasized.scaled(),
        bodySmallEmphasized = t.bodySmallEmphasized.scaled(),
        labelLargeEmphasized = t.labelLargeEmphasized.scaled(),
        labelMediumEmphasized = t.labelMediumEmphasized.scaled(),
        labelSmallEmphasized = t.labelSmallEmphasized.scaled()
    )
}

// ---------- 统一卡片层级：页面背景 → 内容卡 → 卡内嵌块 ----------
// 浅色：最亮容器（近白）+ 发丝描边；深色：比背景亮一档的容器 + 发丝描边。
// 卡内嵌块（评论容器、热搜条等）在浅色用 surfaceContainerLow，深色用 surfaceContainerHigh。

@Composable
fun ech0IsDarkScheme(): Boolean = MaterialTheme.colorScheme.surface.luminance() < 0.5f

@Composable
fun ech0CardColors(): CardColors {
    val scheme = MaterialTheme.colorScheme
    return CardDefaults.cardColors(
        containerColor = if (ech0IsDarkScheme()) scheme.surfaceContainerLow
        else scheme.surfaceContainerLowest,
        contentColor = scheme.onSurface
    )
}

@Composable
fun ech0CardBorder(): BorderStroke {
    val scheme = MaterialTheme.colorScheme
    return BorderStroke(
        width = 1.dp,
        color = scheme.outlineVariant.copy(alpha = if (ech0IsDarkScheme()) 0.38f else 0.55f)
    )
}

@Composable
fun ech0InsetColor(): Color {
    val scheme = MaterialTheme.colorScheme
    return if (ech0IsDarkScheme()) scheme.surfaceContainerHigh else scheme.surfaceContainerLow
}

/** 主题背景画笔；设置页预览与根背景共用，保证所见即所得 */
@Composable
fun appBackgroundBrush(style: String): Brush {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.surface.luminance() < 0.5f
    return when (style) {
        "paper" -> if (dark) {
            // 深色纸张：墨色底 + 极轻的暖褐，避免纯黑与背景脱节
            Brush.verticalGradient(
                listOf(Color(0xFF2A241D), Color(0xFF1A1511), scheme.surface)
            )
        } else {
            // 浅色纸张：宣纸白 → 米白 → 浅茶色，降低橙黄饱和度，和卡片留白更协调
            Brush.verticalGradient(
                listOf(Color(0xFFFBF8F2), Color(0xFFF3ECDF), Color(0xFFE7DAC6))
            )
        }
        // 参考 Apple 内置壁纸的柔和渐变：每一档都有明确的冷暖倾向
        "mist" -> if (dark) {
            Brush.verticalGradient(
                listOf(Color(0xFF101C2B), Color(0xFF0C141C), scheme.surface)
            )
        } else {
            Brush.verticalGradient(
                listOf(Color(0xFFEAF4FF), Color(0xFFD9E9FF), Color(0xFFF4F8FF))
            )
        }
        "dusk" -> if (dark) {
            Brush.verticalGradient(
                listOf(Color(0xFF241428), Color(0xFF150F1A), scheme.surface)
            )
        } else {
            Brush.verticalGradient(
                listOf(Color(0xFFFFF1E6), Color(0xFFF7DDEB), Color(0xFFE9E3FF))
            )
        }
        else -> SolidColor(scheme.surface)
    }
}

@Composable
fun AppBackground(
    style: String,
    imagePath: String = "",
    blur: Boolean = false,
    dim: Float = 0f,
    content: @Composable BoxScope.() -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        if (style == "custom" && imagePath.isNotBlank() && File(imagePath).exists()) {
            AsyncImage(
                model = File(imagePath),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (blur) {
                            Modifier.blur(28.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
                        } else {
                            Modifier
                        }
                    )
            )
            // 图片背景加一层轻 scrim，保证文字可读
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.22f),
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.18f)
                            )
                        )
                    )
            )
        } else {
            Box(Modifier.fillMaxSize().background(appBackgroundBrush(style)))
        }
        if (dim > 0f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = dim.coerceIn(0f, 0.6f)))
            )
        }
        content()
    }
}

/** 帖子/评论头像：本人优先使用服务端头像，其他用户回退首字母 */
@Composable
fun UserAvatar(name: String, size: Dp) {
    val state = top.saltfish.ech0.data.Ech0Store.current
    if (state.username.isNotBlank() && name == state.username && state.avatarUrl.isNotBlank()) {
        ProfileAvatar(name, state.avatarUrl, size)
    } else {
        Avatar(name, size)
    }
}

/** 服务端头像；为空时回退到首字母头像 */
@Composable
fun ProfileAvatar(name: String, avatarUrl: String, size: Dp) {
    if (avatarUrl.isNotBlank() && !top.saltfish.ech0.data.Ech0Store.current.lowDataMode) {
        AsyncImage(
            model = top.saltfish.ech0.data.Ech0Api.resolveUrl(avatarUrl),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size).clip(CircleShape)
        )
    } else {
        Avatar(name, size)
    }
}

// ---------- 统一覆盖页顶栏（返回 + 标题胶囊 + actions，与主页面同款实底） ----------

@Composable
fun Ech0OverlayTopBar(
    title: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    navigationIcon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack,
    navigationContentDescription: String = "返回",
    actions: (@Composable () -> Unit)? = null
) {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Box(modifier.fillMaxWidth().height(statusTop + 72.dp)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(
                    start = ContentPadding,
                    end = 8.dp,
                    top = statusTop + 2.dp,
                    bottom = 4.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Ech0TopPill(
                modifier = Modifier.widthIn(max = 260.dp),
                color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.9f)
            ) {
                Row(
                    Modifier.padding(start = 2.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onClose, modifier = Modifier.size(40.dp)) {
                        Icon(navigationIcon, contentDescription = navigationContentDescription)
                    }
                    Text(
                        title,
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            if (actions != null) {
                Ech0TopPill(color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.82f)) {
                    Row(
                        Modifier.padding(horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        actions()
                    }
                }
            }
        }
    }
}

@Composable
fun OverlayTopBar(
    title: String,
    onClose: () -> Unit,
    actions: (@Composable () -> Unit)? = null
) {
    Ech0OverlayTopBar(title = title, onClose = onClose, actions = actions)
}

// ---------- 统一列表行（M3 ListItem）：图标 + 标题 + 中列值 + trailing ----------

@Composable
fun SettingsListRow(
    icon: ImageVector?,
    title: String,
    modifier: Modifier = Modifier,
    valueText: String? = null,
    chevron: Boolean = false,
    enabled: Boolean = true,
    iconTint: Color? = null,
    /** true 时图标放进主色 tonal 圆底，与设置首页分类卡一致 */
    iconBadge: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val row: @Composable () -> Unit = {
        ListItem(
            headlineContent = {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyLargeEmphasized,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurface.copy(0.5f)
                )
            },
            supportingContent = valueText?.let {
                { Text(it, style = MaterialTheme.typography.bodySmall) }
            },
            leadingContent = icon?.let {
                if (iconBadge) {
                    {
                        Ech0ShapeBadge(
                            icon = it,
                            size = 40.dp,
                            iconSize = 20.dp,
                            shape = MaterialShapes.Cookie4Sided
                        )
                    }
                } else {
                    {
                        Icon(
                            it, contentDescription = null,
                            tint = iconTint ?: MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            },
            trailingContent = {
                when {
                    trailing != null -> trailing()
                    chevron -> Icon(
                        Icons.Filled.ChevronRight, contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    else -> {}
                }
            },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
        )
    }
    if (onClick != null && enabled) {
        Surface(
            onClick = onClick,
            color = Color.Transparent,
            interactionSource = interactionSource,
            modifier = modifier
                .fillMaxWidth()
                .ech0PressScale(interactionSource, enabled = enabled, pressedScale = 0.985f)
        ) { row() }
    } else {
        Box(modifier.fillMaxWidth()) { row() }
    }
}

/** 设置页通用单选组：≤4 项用 ButtonGroup，更多项回退 FlowRow chip，避免窄屏挤压/测量崩溃 */
@Composable
fun <T> Ech0ChoiceGroup(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    isSelected: (T) -> Boolean = { it == selected }
) {
    if (options.size > 4) {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val columns = if (options.any { it.second.length > 4 }) 2 else 3
            options.chunked(columns).forEach { rowOptions ->
                Ech0ButtonGroup(modifier = Modifier.fillMaxWidth()) {
                    rowOptions.forEach { (value, label) ->
                        toggleableItem(
                            checked = isSelected(value),
                            label = label,
                            onCheckedChange = { checked -> if (checked) onSelect(value) },
                            weight = 1f
                        )
                    }
                }
            }
        }
        return
    }
    val selectedIndex = options.indexOfFirst { isSelected(it.first) }
    Ech0ButtonGroup(modifier = modifier) {
        options.forEachIndexed { index, (value, label) ->
            toggleableItem(
                checked = index == selectedIndex,
                label = label,
                onCheckedChange = { checked -> if (checked) onSelect(value) },
                weight = 1f
            )
        }
    }
}

/** M3E Slider：统一走 SliderState / expressive thumb / track，支持 stops */
@Composable
fun Ech0Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    colors: SliderColors = SliderDefaults.colors()
) {
    val state = rememberSliderState(
        value = value,
        steps = steps,
        trackRange = valueRange
    )
    LaunchedEffect(value) {
        if (!state.isDragging && state.value != value) state.value = value
    }
    Slider(
        state = state,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        onValueChangeFinished = onValueChangeFinished,
        colors = colors
    )
}

/** 完整 M3 ButtonGroup：用于 2–3 个相关图标操作，空间不足时自动出现 overflow */
@Composable
fun Ech0ButtonGroup(
    modifier: Modifier = Modifier,
    /** 0f = 按下时不挤压相邻按钮，避免选项文字左右跳动 */
    expandedRatio: Float = 0f,
    content: ButtonGroupScope.() -> Unit
) {
    ButtonGroup(
        modifier = modifier,
        expandedRatio = expandedRatio,
        overflowIndicator = { state ->
            ButtonGroupDefaults.OverflowIndicator(menuState = state)
        },
        content = content
    )
}

/** 统一加载态：屏幕级用 LoadingIndicator，容器内用 ContainedLoadingIndicator */
@Composable
fun Ech0Loading(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    contained: Boolean = false,
    color: Color = Color.Unspecified
) {
    val m = modifier.size(size)
    when {
        contained -> ContainedLoadingIndicator(modifier = m)
        color == Color.Unspecified -> LoadingIndicator(modifier = m)
        else -> LoadingIndicator(modifier = m, color = color)
    }
}

/** M3E 波浪线性进度：用于顶部静默刷新 / 长任务进度，视觉比普通进度条更轻 */
@Composable
fun Ech0LinearWavyProgress(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest
) {
    LinearWavyProgressIndicator(
        modifier = modifier,
        color = color,
        trackColor = trackColor
    )
}

// ---------- 顶部浮动胶囊：无底色，仅靠描边区分边缘 ----------

@Composable
fun Ech0TopPill(
    modifier: Modifier = Modifier,
    color: Color = Color.Transparent,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = color,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f)
        )
    ) {
        content()
    }
}

// ---------- 统一空态 / 首启引导卡 ----------

@Composable
fun EmptyStateCard(
    title: String,
    modifier: Modifier = Modifier,
    hint: String? = null,
    icon: ImageVector? = null,
    actionText: String? = null,
    secondaryActionText: String? = null,
    onAction: (() -> Unit)? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
    Card(
        modifier = modifier.fillMaxWidth().ech0Enter(key = title),
        shape = MaterialTheme.shapes.largeIncreased,
        colors = ech0CardColors(),
        border = ech0CardBorder()
    ) {
        Column(
            Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Ech0ShapeBadge(
                    icon = icon,
                    size = 64.dp,
                    iconSize = 30.dp,
                    shape = MaterialShapes.Arch,
                    morphFrom = MaterialShapes.Cookie4Sided,
                    animateOnEnter = true
                )
            }
            Text(title, style = MaterialTheme.typography.titleMediumEmphasized)
            if (hint != null) {
                Text(
                    hint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }
            if (actionText != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                Button(onClick = onAction) { Text(actionText) }
                if (secondaryActionText != null && onSecondaryAction != null) {
                    TextButton(onClick = onSecondaryAction) { Text(secondaryActionText) }
                }
            }
        }
    }
}

// ---------- 统一错误卡（错误只留一处，可重试可跳转） ----------

@Composable
fun ErrorCard(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    onSettings: (() -> Unit)? = null
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Ech0ShapeBadge(
                icon = Icons.Filled.ErrorOutline,
                size = 34.dp,
                iconSize = 19.dp,
                containerColor = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.14f),
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                shape = MaterialShapes.Cookie4Sided
            )
            Spacer(Modifier.width(10.dp))
            Text(
                message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            if (onRetry != null) {
                TextButton(onClick = onRetry) {
                    Text("重试", color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
            if (onSettings != null) {
                TextButton(onClick = onSettings) {
                    Text("去设置", color = MaterialTheme.colorScheme.onErrorContainer)
                }
            }
        }
    }
}

// ---------- 统一 M3E 对话框（Expressive 形状 + 弹簧入场） ----------

@Composable
fun Ech0Dialog(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    text: String? = null,
    destructive: Boolean = false,
    confirmText: String? = null,
    onConfirm: (() -> Unit)? = null,
    dismissText: String? = "取消",
    onDismiss: (() -> Unit)? = null,
    confirmEnabled: Boolean = true,
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    val reduceMotion = LocalReduceMotion.current
    val visibleState = remember {
        MutableTransitionState(false).apply { targetState = true }
    }
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            Modifier.fillMaxSize().padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visibleState = visibleState,
                enter = if (reduceMotion) {
                    fadeIn(tween(0))
                } else {
                    fadeIn(tween(160)) + scaleIn(
                        initialScale = 0.9f,
                        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                    )
                },
                exit = fadeOut(tween(if (reduceMotion) 0 else 120))
            ) {
                Surface(
                    modifier = modifier.widthIn(max = 400.dp).fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    tonalElevation = 4.dp,
                    shadowElevation = 10.dp,
                    border = ech0CardBorder()
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (icon != null) {
                            Ech0ShapeBadge(
                                icon = icon,
                                size = 56.dp,
                                iconSize = 26.dp,
                                containerColor = if (destructive) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer
                                },
                                contentColor = if (destructive) {
                                    MaterialTheme.colorScheme.onErrorContainer
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                                shape = MaterialShapes.Cookie4Sided,
                                morphFrom = MaterialShapes.Circle,
                                animateOnEnter = true
                            )
                        }
                        Text(
                            title,
                            style = MaterialTheme.typography.titleLargeEmphasized,
                            textAlign = TextAlign.Center
                        )
                        if (text != null) {
                            Text(
                                text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                        content?.invoke(this)
                        if (confirmText != null || dismissText != null) {
                            Row(
                                Modifier.fillMaxWidth().padding(top = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (dismissText != null) {
                                    TextButton(onClick = { onDismiss?.invoke() ?: onDismissRequest() }) {
                                        Text(
                                            dismissText,
                                            style = MaterialTheme.typography.labelLargeEmphasized
                                        )
                                    }
                                }
                                if (confirmText != null) {
                                    Button(
                                        onClick = { onConfirm?.invoke() },
                                        enabled = confirmEnabled,
                                        colors = if (destructive) {
                                            ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.error,
                                                contentColor = MaterialTheme.colorScheme.onError
                                            )
                                        } else {
                                            ButtonDefaults.buttonColors()
                                        }
                                    ) {
                                        Text(
                                            confirmText,
                                            style = MaterialTheme.typography.labelLargeEmphasized
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    confirmText: String = "删除",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    Ech0Dialog(
        title = title,
        onDismissRequest = onDismiss,
        icon = Icons.Filled.Delete,
        destructive = true,
        confirmText = confirmText,
        onConfirm = onConfirm,
        dismissText = "取消",
        onDismiss = onDismiss
    )
}
