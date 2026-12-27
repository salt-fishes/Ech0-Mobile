@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package top.saltfish.ech0.ui.hub

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.ModeComment
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.toShape
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import android.content.Intent
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import top.saltfish.ech0.data.ConnectInfo
import top.saltfish.ech0.data.ConnectedSite
import top.saltfish.ech0.data.DiskCache
import top.saltfish.ech0.data.Ech0Api
import top.saltfish.ech0.data.Ech0Store
import top.saltfish.ech0.data.Echo
import top.saltfish.ech0.data.EchoQueryDto
import top.saltfish.ech0.data.LikeController
import top.saltfish.ech0.data.isCancellationLike
import top.saltfish.ech0.data.repo.ContentBus
import top.saltfish.ech0.data.repo.PostStore
import top.saltfish.ech0.data.repo.SiteStore
import top.saltfish.ech0.data.rethrowCancellationLike
import top.saltfish.ech0.ui.AppNav
import top.saltfish.ech0.ui.common.AppMessages
import top.saltfish.ech0.ui.events.CommentFocusBus
import top.saltfish.ech0.ui.common.ContentPadding
import top.saltfish.ech0.ui.common.EchoActionsRow
import top.saltfish.ech0.ui.common.EchoContent
import top.saltfish.ech0.ui.common.EchoExtensionCard
import top.saltfish.ech0.ui.common.EchoShareAction
import top.saltfish.ech0.ui.common.Ech0AnimatedText
import top.saltfish.ech0.ui.common.Ech0Loading
import top.saltfish.ech0.ui.common.Ech0TopPill
import top.saltfish.ech0.ui.common.ech0Enter
import top.saltfish.ech0.ui.common.ech0PressScale
import top.saltfish.ech0.ui.events.ExportImageBus
import top.saltfish.ech0.ui.common.compactBarScrimBrush
import top.saltfish.ech0.ui.common.ech0CardBorder
import top.saltfish.ech0.ui.common.ech0CardColors
import top.saltfish.ech0.ui.common.ech0IsDarkScheme
import top.saltfish.ech0.ui.common.echoCardKey
import top.saltfish.ech0.ui.common.echoImageAspects
import top.saltfish.ech0.ui.common.echoImageKeys
import top.saltfish.ech0.ui.common.echoRemoteCardKey
import top.saltfish.ech0.ui.common.echoSharedBounds
import top.saltfish.ech0.ui.common.echoSharedElement
import top.saltfish.ech0.ui.common.EmptyStateCard
import top.saltfish.ech0.ui.common.ErrorCard
import top.saltfish.ech0.ui.events.ImageViewerBus
import top.saltfish.ech0.ui.common.LaunchSession
import top.saltfish.ech0.ui.common.LocalReduceMotion
import top.saltfish.ech0.ui.common.MarkdownText
import top.saltfish.ech0.ui.common.MediaGrid
import top.saltfish.ech0.ui.common.MonthSidePanel
import top.saltfish.ech0.ui.common.RefreshIconButton
import top.saltfish.ech0.ui.common.ScrollMemory
import top.saltfish.ech0.ui.common.TagChip
import top.saltfish.ech0.ui.common.dockContentPadding
import top.saltfish.ech0.ui.common.exportPostOf
import top.saltfish.ech0.ui.common.formatTime
import top.saltfish.ech0.ui.common.rememberEchoLike
import top.saltfish.ech0.ui.common.imageUrlsOf
import top.saltfish.ech0.ui.common.shareTextOf
import top.saltfish.ech0.ui.common.monthOf
import top.saltfish.ech0.ui.common.monthsOf
import top.saltfish.ech0.ui.common.isCacheStale
import top.saltfish.ech0.data.userMessage
import top.saltfish.ech0.data.net.displayUrl
import top.saltfish.ech0.data.net.hostOf
import java.net.URI

@Composable
internal fun HubPostActions(
    echo: Echo,
    isLocal: Boolean,
    sourceUrl: String,
    onComment: () -> Unit
) {
    val context = LocalContext.current
    val like = rememberEchoLike(
        echoId = echo.id,
        favCount = echo.fav_count,
        reactions = echo.reactions,
        remoteBase = if (isLocal) null else sourceUrl.trimEnd('/')
    )
    val shareUrl = "${if (isLocal) Ech0Api.base() else sourceUrl.trimEnd('/')}/echo/${echo.id}"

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
                if (isLocal) {
                    ExportImageBus.open(exportPostOf(echo))
                } else {
                    ExportImageBus.open(
                        exportPostOf(
                            echo = echo,
                            baseUrl = sourceUrl.trimEnd('/'),
                            sourceName = hostOf(sourceUrl)
                        )
                    )
                }
            }
        )
    )
}

@Composable
internal fun HubHeroHeader(
    countLabel: String,
    refreshing: Boolean,
    onMonth: () -> Unit,
    onRefresh: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .ech0Enter(key = "hub_hero")
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = MaterialShapes.Cookie9Sided.toShape(),
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Filled.Link,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "友链",
                style = MaterialTheme.typography.headlineSmallEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Ech0AnimatedText(
                text = countLabel,
                style = MaterialTheme.typography.labelMediumEmphasized,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
        Spacer(Modifier.width(8.dp))
        HubActions(
            refreshing = refreshing,
            onMonth = onMonth,
            onRefresh = onRefresh
        )
    }
}

@Composable
internal fun UnreachableFriendsCard(
    missingFriends: List<ConnectInfo>,
    fromServerConfig: Boolean,
    onRetry: () -> Unit,
    onOpen: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().ech0Enter(key = "hub_unreachable"),
        shape = MaterialTheme.shapes.largeIncreased,
        colors = ech0CardColors(),
        border = ech0CardBorder()
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 4.dp)) {
            Text("当前没有可达的友链实例", style = MaterialTheme.typography.titleSmallEmphasized)
            Spacer(Modifier.height(4.dp))
            Text(
                if (fromServerConfig) {
                    "服务器配置了 ${missingFriends.size} 个 Connect 实例，这次没有返回任何一个可达实例。通常是对方站点暂时无法访问。"
                } else {
                    "上次成功获取到 ${missingFriends.size} 个实例，这次服务器返回 0 个。可能是对方站点暂时无法访问，也可能已从 Web 端移除。"
                },
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            missingFriends.take(8).forEach { friend ->
                val url = friend.server_url.trimEnd('/')
                val label = displayUrl(url).ifBlank { url }
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            friend.server_name.ifBlank { label },
                            style = MaterialTheme.typography.bodySmall
                        )
                        if (friend.server_name.isNotBlank() && friend.server_name != label) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        "未返回",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    if (url.isNotBlank()) {
                        IconButton(onClick = { onOpen(url) }, modifier = Modifier.size(36.dp)) {
                            Icon(
                                Icons.Filled.OpenInNew,
                                contentDescription = "在浏览器打开",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            if (missingFriends.size > 8) {
                Text(
                    "等 ${missingFriends.size} 个实例",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onRetry) { Text("重新检测") }
            }
        }
    }
}

@Composable
internal fun HubActions(
    refreshing: Boolean,
    onMonth: () -> Unit,
    onRefresh: () -> Unit
) {
    Ech0TopPill(color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.82f)) {
        Row(
            Modifier.padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMonth, modifier = Modifier.size(40.dp)) {
                Icon(
                    Icons.Filled.CalendarMonth,
                    contentDescription = "按月查看",
                    modifier = Modifier.size(20.dp)
                )
            }
            RefreshIconButton(
                refreshing = refreshing,
                modifier = Modifier.size(40.dp),
                onClick = onRefresh
            )
        }
    }
}

@Composable
internal fun HubCompactTopBar(
    scrimBrush: Brush,
    refreshing: Boolean,
    onMonth: () -> Unit,
    onRefresh: () -> Unit
) {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Box(
        Modifier
            .fillMaxWidth()
            .height(statusTop + 72.dp)
            .background(scrimBrush)
    ) {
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
                modifier = Modifier.widthIn(max = 240.dp),
                color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.9f)
            ) {
                Row(
                    Modifier.padding(start = 8.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = MaterialShapes.Cookie4Sided.toShape(),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.Link,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "友链",
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            HubActions(
                refreshing = refreshing,
                onMonth = onMonth,
                onRefresh = onRefresh
            )
        }
    }
}

/** 友链首屏的实例小卡：点卡片筛选时间线，外链按钮打开站点 */
@Composable
internal fun InstanceTile(
    name: String,
    host: String,
    count: Long,
    logoUrl: String?,
    selected: Boolean,
    isSelf: Boolean,
    onClick: () -> Unit,
    onOpenSite: (() -> Unit)? = null
) {
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val targetContainer = when {
        selected -> scheme.primaryContainer
        ech0IsDarkScheme() -> scheme.surfaceContainerLow
        else -> scheme.surfaceContainerLowest
    }
    val container by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = tween(180),
        label = "instanceTileContainer"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) scheme.primary else scheme.outlineVariant.copy(alpha = 0.45f),
        animationSpec = tween(180),
        label = "instanceTileBorder"
    )
    Card(
        onClick = onClick,
        interactionSource = interaction,
        modifier = Modifier.width(158.dp).ech0PressScale(interaction, pressedScale = 0.96f),
        shape = MaterialTheme.shapes.largeIncreased,
        colors = CardDefaults.cardColors(
            containerColor = container,
            contentColor = if (selected) scheme.onPrimaryContainer else scheme.onSurface
        ),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 12.dp, end = 8.dp, top = 12.dp, bottom = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HubAvatar(name, logoUrl, 32.dp)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        name.ifBlank { if (isSelf) "本站" else "未命名实例" },
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        host.ifBlank { "—" },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) scheme.onPrimaryContainer.copy(alpha = 0.8f)
                        else scheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth().height(30.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    when {
                        selected -> "正在只看此来源"
                        isSelf -> "本站 · ${count} 条"
                        else -> "${count} 条"
                    },
                    style = MaterialTheme.typography.labelSmallEmphasized,
                    color = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (onOpenSite != null) {
                    IconButton(
                        onClick = onOpenSite,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            Icons.Filled.OpenInNew,
                            contentDescription = "在浏览器打开",
                            tint = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun SourceChip(source: String, local: Boolean) {
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = if (local) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.tertiaryContainer,
        modifier = Modifier.widthIn(max = 180.dp)
    ) {
        Text(
            source.ifBlank { "未知来源" },
            style = MaterialTheme.typography.labelSmallEmphasized,
            color = if (local) MaterialTheme.colorScheme.onSecondaryContainer
            else MaterialTheme.colorScheme.onTertiaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
internal fun HubMediaPreview(
    echo: Echo,
    baseUrl: String,
    imageModifier: @Composable (Int) -> Modifier = { Modifier },
    onImageClick: (Int, List<Rect?>) -> Unit = { _, _ -> }
) {
    if (echo.echo_files.isEmpty()) return
    Spacer(Modifier.height(8.dp))
    MediaGrid(
        files = echo.echo_files,
        layout = echo.layout,
        baseUrl = baseUrl,
        imageModifier = imageModifier,
        onImageClick = onImageClick
    )
}

@Composable
internal fun DomainChip(host: String, accent: Boolean = false) {
    if (host.isBlank()) return
    Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = if (accent) MaterialTheme.colorScheme.secondaryContainer
        else MaterialTheme.colorScheme.tertiaryContainer,
        modifier = Modifier.widthIn(max = 180.dp)
    ) {
        Text(
            host,
            style = MaterialTheme.typography.labelSmallEmphasized,
            color = if (accent) MaterialTheme.colorScheme.onSecondaryContainer
            else MaterialTheme.colorScheme.onTertiaryContainer,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
internal fun HubAvatar(name: String, logo: String?, size: androidx.compose.ui.unit.Dp) {
    if (!logo.isNullOrBlank() && top.saltfish.ech0.data.net.NetworkPolicy.canLoadAvatars()) {
        AsyncImage(
            model = logo,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size).clip(CircleShape)
        )
        return
    }
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name.trim().take(1).uppercase(),
            style = MaterialTheme.typography.titleMediumEmphasized,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            fontSize = (size.value * 0.45f).sp
        )
    }
}

/** 友链聚合时间线里的单条说说卡片（本站与友链来源共用） */
@Composable
internal fun HubPostCard(
    post: HubPost,
    base: String,
    isLocal: Boolean,
    postLogoUrl: String?,
    onOpen: () -> Unit,
    onComment: () -> Unit
) {
    val mediaBase = post.sourceUrl.ifBlank { base }
    val sharedCard = Modifier.echoSharedBounds(
        if (isLocal) echoCardKey(post.echo)
        else echoRemoteCardKey(post.sourceUrl, post.echo)
    )
    val imageKeys = remember(post.echo.id, mediaBase) {
        echoImageKeys(post.echo, mediaBase)
    }
    val cardInteraction = remember(post.echo.id, mediaBase) { MutableInteractionSource() }
    Card(
        modifier = sharedCard.ech0PressScale(cardInteraction, pressedScale = 0.985f),
        shape = MaterialTheme.shapes.largeIncreased,
        colors = ech0CardColors(),
        border = ech0CardBorder()
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = cardInteraction,
                    indication = LocalIndication.current,
                    onClick = onOpen
                )
                .padding(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                HubAvatar(
                    name = post.echo.username.ifBlank { post.source },
                    logo = postLogoUrl,
                    size = 40.dp
                )
                Spacer(Modifier.width(10.dp))
                Column(
                    Modifier.weight(1f).height(40.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SourceChip(post.source, isLocal)
                        if (post.echo.username.isNotBlank()) {
                            Spacer(Modifier.width(5.dp))
                            Text(
                                "@${post.echo.username}",
                                style = MaterialTheme.typography.labelSmallEmphasized,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (!isLocal) {
                                Spacer(Modifier.width(2.dp))
                                Icon(
                                    Icons.Filled.Verified,
                                    contentDescription = "友链实例",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        formatTime(post.echo.created_at),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(4.dp))
                Icon(
                    Icons.Filled.OpenInNew,
                    contentDescription = "查看详情",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }
            Spacer(
                Modifier.height(if (post.echo.content.isNotBlank()) 6.dp else 8.dp)
            )
            EchoContent(
                echo = post.echo,
                baseUrl = mediaBase,
                collapsible = true,
                blockSpacing = 8.dp,
                trailingSpacing = 6.dp,
                tagLimit = 4,
                metingSourceBase = post.sourceUrl.trimEnd('/')
                    .takeIf { it.isNotBlank() && it != base },
                imageModifier = { i ->
                    imageKeys.getOrNull(i)?.let { key ->
                        Modifier.echoSharedElement(key, viewportClip = false)
                    } ?: Modifier
                },
                onImageClick = { index, origins ->
                    ImageViewerBus.open(
                        urls = imageUrlsOf(post.echo.echo_files, mediaBase),
                        initialIndex = index,
                        keys = imageKeys,
                        origins = origins,
                        aspects = echoImageAspects(post.echo)
                    )
                }
            )
            HubPostActions(
                echo = post.echo,
                isLocal = isLocal,
                sourceUrl = post.sourceUrl,
                onComment = onComment
            )
        }
    }
}
