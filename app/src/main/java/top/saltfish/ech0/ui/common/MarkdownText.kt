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

// ---------- Markdown（轻量渲染：粗体/斜体/删除线/行内代码/链接/话题/提及 + 围栏代码块） ----------

private val inlinePattern = Regex(
    """(`[^`\n]+`)|(\*\*[^*\n]+\*\*)|(\*[^*\n]+\*)|(~~[^~\n]+~~)|(\[[^\]\n]+\]\([^)\s]+\))|(https?://[^\s<>()\[\]{}，。；、""']+)|(#[^\s#，。；]+)|(@[^\s@，。；]+)"""
)

private val markdownImagePattern = Regex("""!\[([^\]]*)\]\(([^)\s]+)(?:\s+"[^"]*")?\)""")

@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
    onTagClick: ((String) -> Unit)? = null,
    baseUrl: String = "",
    collapsible: Boolean = false
) {
    val accent = MaterialTheme.colorScheme.primary
    val textColor = style.color.takeIf { it != Color.Unspecified } ?: MaterialTheme.colorScheme.onSurface
    val uriHandler = LocalUriHandler.current
    val codeBackground = MaterialTheme.colorScheme.surfaceContainerHigh
    val codeFontFamily = if (Ech0Store.current.codeFont == "serif") {
        FontFamily.Serif
    } else {
        FontFamily.Monospace
    }
    val lowData = !top.saltfish.ech0.data.net.NetworkPolicy.canLoadBodyImages()
    var expanded by remember(markdown) { mutableStateOf(false) }

    fun resolveImage(raw: String): String =
        if (baseUrl.isBlank()) Ech0Api.resolveUrl(raw)
        else Ech0Api.resolveUrlWithBase(baseUrl, raw)

    val allImages = remember(markdown, baseUrl) {
        markdownImagePattern.findAll(markdown).map { resolveImage(it.groupValues[2]) }.toList()
    }
    val preview = remember(markdown, collapsible) {
        if (!collapsible) null else {
            val lines = markdown.lines()
            when {
                lines.size > 5 -> lines.take(5).joinToString("\n").trimEnd() + "\n…"
                markdown.length > 180 -> markdown.take(180).trimEnd() + "…"
                else -> null
            }
        }
    }
    val shown = if (preview != null && !expanded) preview else markdown

    Column(modifier) {
        shown.split("\n").forEach { line ->
            val isFence = line.trimStart().startsWith("```")
            val imageMatches = markdownImagePattern.findAll(line).toList()
            if (isFence) {
                Text(
                    line,
                    style = style.copy(
                        fontFamily = codeFontFamily,
                        fontSize = 13.sp,
                        color = textColor.copy(0.75f)
                    )
                )
            } else if (imageMatches.isNotEmpty()) {
                // 图片单独成行时按图片渲染，与文字混排时先渲染去掉图片语法后的文字
                val textLine = markdownImagePattern.replace(line, "").trim()
                if (textLine.isNotEmpty()) {
                    Text(
                        buildLine(textLine, accent, textColor, codeBackground, codeFontFamily, uriHandler, onTagClick),
                        style = style.copy(color = textColor),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                imageMatches.forEach { match ->
                    val resolved = resolveImage(match.groupValues[2])
                    val imageIndex = allImages.indexOf(resolved).coerceAtLeast(0)
                    if (lowData) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Image,
                                contentDescription = "低流量模式",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(0.5f),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    } else {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(resolved)
                                .size(feedImageSize())
                                .crossfade(180)
                                .build(),
                            contentDescription = match.groupValues[1].ifBlank { "正文图片" },
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 420.dp)
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    ImageViewerBus.open(allImages, imageIndex)
                                }
                        )
                    }
                }
            } else {
                val lineAnnotated = buildLine(line, accent, textColor, codeBackground, codeFontFamily, uriHandler, onTagClick)
                Text(
                    lineAnnotated.ifEmpty { AnnotatedString(" ") },
                    style = style.copy(color = textColor),
                    onTextLayout = {},
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        if (collapsible && preview != null && !expanded) {
            TextButton(
                onClick = { expanded = true },
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 0.dp, vertical = 2.dp
                )
            ) { Text("展开全文", style = MaterialTheme.typography.labelMedium) }
        }
        if (collapsible && preview != null && expanded) {
            TextButton(
                onClick = { expanded = false },
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    horizontal = 0.dp, vertical = 2.dp
                )
            ) { Text("收起", style = MaterialTheme.typography.labelMedium) }
        }
    }
}

private fun buildLine(
    line: String,
    accent: Color,
    textColor: Color,
    codeBackground: Color,
    codeFont: FontFamily,
    uriHandler: androidx.compose.ui.platform.UriHandler,
    onTagClick: ((String) -> Unit)?
): AnnotatedString {
    // 标题行：# 开头按层级放大加粗
    val heading = Regex("^(#{1,4})\\s+(.+)$").find(line)
    if (heading != null) {
        val level = heading.groupValues[1].length
        val scale = when (level) {
            1 -> 1.5f; 2 -> 1.3f; else -> 1.15f
        }
        return buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontSize = (16f * scale).sp)) {
                append(heading.groupValues[2])
            }
        }
    }
    if (line.trim() == "---" || line.trim() == "***") {
        return buildAnnotatedString { append("─".repeat(20)) }
    }
    // 引用行
    val quote = Regex("^>\\s?(.*)$").find(line)
    if (quote != null) {
        return buildAnnotatedString {
            withStyle(SpanStyle(color = textColor.copy(0.7f))) { append("▎" + quote.groupValues[1]) }
        }
    }

    return buildAnnotatedString {
        var cursor = 0
        for (m in inlinePattern.findAll(line)) {
            if (m.range.first > cursor) append(line.substring(cursor, m.range.first))
            val token = m.value
            when {
                token.startsWith("`") -> withStyle(
                    SpanStyle(fontFamily = codeFont, background = codeBackground, fontSize = 14.sp)
                ) { append(token.removePrefix("`").removeSuffix("`")) }

                token.startsWith("**") -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append(token.removePrefix("**").removeSuffix("**"))
                }

                token.startsWith("~~") -> withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                    append(token.removePrefix("~~").removeSuffix("~~"))
                }

                token.startsWith("*") -> withStyle(SpanStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)) {
                    append(token.removePrefix("*").removeSuffix("*"))
                }

                token.startsWith("[") -> {
                    val linkMatch = Regex("\\[([^\\]]+)\\]\\(([^)\\s]+)\\)").find(token)
                    if (linkMatch != null) {
                        val label = linkMatch.groupValues[1]
                        val url = linkMatch.groupValues[2]
                        withLink(
                            LinkAnnotation.Clickable(
                                tag = url,
                                styles = TextLinkStyles(SpanStyle(color = accent, textDecoration = TextDecoration.Underline))
                            ) { runCatching { uriHandler.openUri(url) } }
                        ) { append(label) }
                    } else append(token)
                }

                token.startsWith("http") -> withLink(
                    LinkAnnotation.Clickable(
                        tag = token,
                        styles = TextLinkStyles(SpanStyle(color = accent, textDecoration = TextDecoration.Underline))
                    ) { runCatching { uriHandler.openUri(token) } }
                ) { append(token) }

                token.startsWith("#") -> withStyle(SpanStyle(color = accent, fontWeight = FontWeight.Medium)) {
                    append(token)
                }

                token.startsWith("@") -> withStyle(SpanStyle(color = accent)) { append(token) }

                else -> append(token)
            }
            cursor = m.range.last + 1
        }
        if (cursor < line.length) append(line.substring(cursor))
    }
}
