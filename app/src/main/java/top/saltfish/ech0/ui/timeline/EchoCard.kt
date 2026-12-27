@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package top.saltfish.ech0.ui.timeline

import top.saltfish.ech0.ui.events.TimelineTagBus
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ModeComment
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import top.saltfish.ech0.R
import top.saltfish.ech0.data.ApiException
import top.saltfish.ech0.data.DiskCache
import top.saltfish.ech0.data.Echo
import top.saltfish.ech0.data.Ech0Api
import top.saltfish.ech0.data.Ech0Store
import top.saltfish.ech0.data.canManageEcho
import top.saltfish.ech0.data.LikeController
import top.saltfish.ech0.data.Tag
import top.saltfish.ech0.data.isCancellationLike
import top.saltfish.ech0.data.repo.ContentBus
import top.saltfish.ech0.data.repo.PostStore
import top.saltfish.ech0.ui.AppNav
import top.saltfish.ech0.ui.Branding
import top.saltfish.ech0.ui.common.AppMessages
import top.saltfish.ech0.ui.events.CommentFocusBus
import top.saltfish.ech0.ui.common.EchoActionsRow
import top.saltfish.ech0.ui.common.EchoShareAction
import top.saltfish.ech0.ui.events.ExportImageBus
import top.saltfish.ech0.ui.events.ImageViewerBus
import top.saltfish.ech0.ui.common.UserAvatar
import top.saltfish.ech0.ui.common.LaunchSession
import top.saltfish.ech0.ui.common.imageUrlsOf
import top.saltfish.ech0.ui.common.ContentPadding
import top.saltfish.ech0.ui.common.Ech0TopPill
import top.saltfish.ech0.ui.common.EchoExtensionCard
import top.saltfish.ech0.ui.common.EmptyStateCard
import top.saltfish.ech0.ui.common.ErrorCard
import top.saltfish.ech0.ui.common.LocalReduceMotion
import top.saltfish.ech0.ui.common.MarkdownText
import top.saltfish.ech0.ui.common.MediaGrid
import top.saltfish.ech0.ui.common.MonthSidePanel
import top.saltfish.ech0.ui.common.echoCardKey
import top.saltfish.ech0.ui.common.echoImageAspects
import top.saltfish.ech0.ui.common.echoImageKeys
import top.saltfish.ech0.ui.common.echoSharedBounds
import top.saltfish.ech0.ui.common.echoSharedElement
import top.saltfish.ech0.ui.common.monthOf
import top.saltfish.ech0.ui.common.monthsOf
import top.saltfish.ech0.ui.common.RefreshIconButton
import top.saltfish.ech0.ui.common.rememberEchoLike
import top.saltfish.ech0.ui.common.EchoContent
import top.saltfish.ech0.ui.common.ScrollMemory
import top.saltfish.ech0.ui.common.TagChip
import top.saltfish.ech0.ui.common.dockContentPadding
import top.saltfish.ech0.ui.common.ech0CardBorder
import top.saltfish.ech0.ui.common.ech0CardColors
import top.saltfish.ech0.ui.common.ech0PressScale
import top.saltfish.ech0.ui.common.formatTime
import top.saltfish.ech0.ui.common.exportPostOf
import top.saltfish.ech0.ui.common.compactBarScrimBrush
import top.saltfish.ech0.ui.common.isCacheStale
import top.saltfish.ech0.ui.common.shareTextOf
import top.saltfish.ech0.data.userMessage
import java.net.URI

@Composable
fun EchoCard(
    echo: Echo,
    onClick: () -> Unit,
    onComment: () -> Unit,
    onTagClick: (Tag) -> Unit,
    onReload: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val like = rememberEchoLike(echo.id, echo.fav_count, echo.reactions)
    var showDelete by remember { mutableStateOf(false) }
    val sharedCard = Modifier.echoSharedBounds(echoCardKey(echo))
    val cardInteraction = remember { MutableInteractionSource() }
    val imageKeys = remember(echo) { echoImageKeys(echo) }

    Card(
        modifier = sharedCard.ech0PressScale(cardInteraction, pressedScale = 0.985f),
        shape = MaterialTheme.shapes.largeIncreased,
        colors = ech0CardColors(),
        border = ech0CardBorder()
    ) {
        Column(
            Modifier
                .combinedClickable(
                    interactionSource = cardInteraction,
                    indication = LocalIndication.current,
                    onClick = onClick,
                    onLongClick = { showDelete = true }
                )
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // 头部
            Row(verticalAlignment = Alignment.CenterVertically) {
                UserAvatar(echo.username, 34.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        echo.username.ifBlank { "匿名" },
                        style = MaterialTheme.typography.titleSmallEmphasized
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            formatTime(echo.created_at),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (echo.private) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.Filled.Lock, contentDescription = "私密",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                ExtensionBadge(echo)
            }
            Spacer(Modifier.height(10.dp))

            EchoContent(
                echo = echo,
                collapsible = true,
                blockSpacing = 10.dp,
                trailingSpacing = if (echo.tags.isNotEmpty()) 8.dp else 10.dp,
                tagLimit = 4,
                onTagClick = onTagClick,
                imageModifier = { i ->
                    imageKeys.getOrNull(i)?.let { key ->
                        Modifier.echoSharedElement(key, viewportClip = false)
                    } ?: Modifier
                },
                onImageClick = { index, origins ->
                    ImageViewerBus.open(
                        urls = imageUrlsOf(echo.echo_files),
                        initialIndex = index,
                        keys = imageKeys,
                        origins = origins,
                        aspects = echoImageAspects(echo)
                    )
                }
            )

            // 操作行：赞 / 评论 / 分享，与详情页、友链共用同一套胶囊按钮
            val shareUrl = "${Ech0Api.base()}/echo/${echo.id}"
            EchoActionsRow(
                liked = like.liked,
                likeCount = like.likeCount,
                likeEnabled = like.enabled,
                likeScale = like.scale,
                onLikeClick = like.onLikeClick,
                commentLabel = "评论",
                onComment = onComment,
                shareItems = listOf(
                    EchoShareAction("分享文字与链接", Icons.Filled.Share) {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareTextOf(echo.content, shareUrl))
                        }
                        context.startActivity(Intent.createChooser(intent, "分享说说"))
                    },
                    EchoShareAction("导出为图片", Icons.Filled.SaveAlt) {
                        ExportImageBus.open(exportPostOf(echo))
                    }
                )
            )
        }
    }

    if (showDelete && canManageEcho(Ech0Store.current, echo)) {
        top.saltfish.ech0.ui.common.ConfirmDialog(
            title = "删除这条说说？",
            onConfirm = {
                showDelete = false
                scope.launch {
                    runCatching { Ech0Api.deleteEcho(echo.id) }
                        .onSuccess { ContentBus.notifyDeleted(echo.id) }
                    onReload()
                }
            },
            onDismiss = { showDelete = false }
        )
    }
}

@Composable
private fun ExtensionBadge(echo: Echo) {
    val type = echo.extension?.type ?: return
    val label = when (type) {
        "MUSIC" -> "♪ 音乐"
        "VIDEO" -> "▶ 视频"
        "GITHUBPROJ" -> "GitHub"
        "WEBSITE" -> "🔗 网站"
        "LOCATION" -> "📍 位置"
        "TWEET" -> "𝕏 推文"
        else -> type
    }
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelSmallEmphasized,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
