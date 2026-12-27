package top.saltfish.ech0.ui.common

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ModeComment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** 信息流缓存有效期：先读缓存，过期后在后台刷新；手动刷新永远生效 */
const val FeedCacheTtlMs = 3 * 60 * 1000L

object LaunchSession {
    private var timeline = true
    private var discover = true
    private var hub = true

    /** 启动品牌动效每个进程只播一次（旋转/重建不重播） */
    @Volatile
    var splashShown = false

    @Synchronized
    fun consumeTimeline(): Boolean = timeline.also { timeline = false }

    @Synchronized
    fun consumeDiscover(): Boolean = discover.also { discover = false }

    @Synchronized
    fun consumeHub(): Boolean = hub.also { hub = false }
}

fun isCacheStale(savedAt: Long): Boolean =
    savedAt <= 0L || System.currentTimeMillis() - savedAt > FeedCacheTtlMs

/** 悬浮 dock 的高度 + 安全区；各页统一用它做底部 padding */
@Composable
fun dockContentPadding(): Dp =
    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 120.dp

/** 统一的顶栏刷新按钮：刷新中显示 M3E LoadingIndicator，结束后回到刷新图标 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RefreshIconButton(
    refreshing: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    if (refreshing) {
        Box(
            modifier.size(48.dp),
            contentAlignment = Alignment.Center
        ) {
            LoadingIndicator(modifier = Modifier.size(20.dp))
        }
    } else {
        IconButton(onClick = onClick, modifier = modifier) {
            Icon(Icons.Filled.Refresh, contentDescription = "刷新")
        }
    }
}

/** 全局轻提示：点赞失败、刷新失败等瞬时错误统一从这里出 */
object AppMessages {
    private var host: SnackbarHostState? = null
    private var scope: CoroutineScope? = null

    fun attach(hostState: SnackbarHostState, coroutineScope: CoroutineScope) {
        host = hostState
        scope = coroutineScope
    }

    fun show(message: String) {
        val h = host ?: return
        val s = scope ?: return
        s.launch {
            h.currentSnackbarData?.dismiss()
            h.showSnackbar(message, duration = SnackbarDuration.Short)
        }
    }
}

/**
 * 首页 / 友链滚动后出现的紧凑顶栏底衬：顶部与当前页面背景同色，向下淡出，
 * 避免列表文字直接穿到胶囊按钮与状态栏下面。
 */
@Composable
fun compactBarScrimBrush(
    style: String,
    imagePath: String = ""
): Brush {
    val scheme = MaterialTheme.colorScheme
    val dark = ech0IsDarkScheme()
    val custom = style == "custom" && imagePath.isNotBlank()
    val top = when {
        custom -> if (dark) scheme.surface else Color.White
        style == "paper" -> if (dark) Color(0xFF2A241D) else Color(0xFFFBF8F2)
        style == "mist" -> if (dark) Color(0xFF101C2B) else Color(0xFFEAF4FF)
        style == "dusk" -> if (dark) Color(0xFF241428) else Color(0xFFFFF1E6)
        else -> scheme.surface
    }
    val baseAlpha = if (custom) 0.94f else 1f
    return Brush.verticalGradient(
        0f to top.copy(alpha = baseAlpha),
        0.55f to top.copy(alpha = baseAlpha * 0.92f),
        0.80f to top.copy(alpha = baseAlpha * 0.50f),
        1f to top.copy(alpha = 0f)
    )
}

/** 分享文字与链接：空正文时不留多余空行 */
fun shareTextOf(content: String, url: String): String {
    val excerpt = content.trim().take(120)
    return if (excerpt.isEmpty()) "来自 $url" else "$excerpt\n\n来自 $url"
}

data class EchoShareAction(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

/** 首页 / 友链 / 详情统一的紧凑操作行：赞、评论、分享三个等宽胶囊按钮 */
@Composable
fun EchoActionsRow(
    liked: Boolean,
    likeCount: Int,
    likeEnabled: Boolean,
    likeScale: Float,
    onLikeClick: () -> Unit,
    commentLabel: String,
    onComment: () -> Unit,
    shareItems: List<EchoShareAction>,
    modifier: Modifier = Modifier
) {
    var showShareMenu by remember { mutableStateOf(false) }
    val scheme = MaterialTheme.colorScheme
    val idleColor = scheme.surfaceContainer
    val idleContent = scheme.onSurfaceVariant
    val likeContainer by animateColorAsState(
        targetValue = if (liked) scheme.primaryContainer else idleColor,
        animationSpec = tween(180),
        label = "likeContainer"
    )
    val likeContent by animateColorAsState(
        targetValue = if (liked) scheme.onPrimaryContainer else idleContent,
        animationSpec = tween(180),
        label = "likeContent"
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ActionPill(
            modifier = Modifier.weight(1f),
            color = likeContainer,
            contentColor = likeContent,
            enabled = likeEnabled,
            onClick = onLikeClick
        ) {
            Box(
                Modifier
                    .size(17.dp)
                    .graphicsLayer {
                        scaleX = likeScale
                        scaleY = likeScale
                    }
            ) {
                AnimatedContent(
                    targetState = liked,
                    transitionSpec = {
                        (fadeIn(tween(130)) + scaleIn(initialScale = 0.55f))
                            .togetherWith(fadeOut(tween(90)) + scaleOut(targetScale = 0.55f))
                    },
                    label = "likeIcon"
                ) { nowLiked ->
                    Icon(
                        if (nowLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = null,
                        tint = if (nowLiked) scheme.primary else idleContent,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            Spacer(Modifier.width(5.dp))
            Ech0AnimatedText(
                text = if (liked) "已赞 $likeCount" else "赞 $likeCount",
                style = MaterialTheme.typography.labelLargeEmphasized
            )
        }
        ActionPill(
            modifier = Modifier.weight(1f),
            color = idleColor,
            contentColor = idleContent,
            onClick = onComment
        ) {
            Icon(
                Icons.Filled.ModeComment,
                contentDescription = null,
                tint = idleContent,
                modifier = Modifier.size(17.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                commentLabel,
                style = MaterialTheme.typography.labelLargeEmphasized,
                maxLines = 1
            )
        }
        Box(Modifier.weight(1f)) {
            ActionPill(
                modifier = Modifier.fillMaxWidth(),
                color = idleColor,
                contentColor = idleContent,
                onClick = { showShareMenu = true }
            ) {
                Icon(
                    Icons.Filled.Share,
                    contentDescription = null,
                    tint = idleContent,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(5.dp))
                Text(
                    "分享",
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    maxLines = 1
                )
            }
            DropdownMenu(
                expanded = showShareMenu,
                onDismissRequest = { showShareMenu = false }
            ) {
                shareItems.forEach { item ->
                    DropdownMenuItem(
                        text = { Text(item.label) },
                        leadingIcon = { Icon(item.icon, contentDescription = null) },
                        onClick = {
                            showShareMenu = false
                            item.onClick()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionPill(
    modifier: Modifier = Modifier,
    color: Color,
    contentColor: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .height(40.dp)
            .ech0PressScale(interactionSource, enabled = enabled, pressedScale = 0.95f),
        shape = CircleShape,
        color = color,
        contentColor = contentColor
    ) {
        Row(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}
