@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)

package top.saltfish.ech0.ui.discover

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.saltfish.ech0.data.Ech0Api
import top.saltfish.ech0.data.Echo
import top.saltfish.ech0.ui.common.ScrollMemory
import top.saltfish.ech0.data.EchoQueryDto
import top.saltfish.ech0.data.HeatmapDay
import top.saltfish.ech0.data.Tag
import top.saltfish.ech0.data.repo.ContentBus
import top.saltfish.ech0.data.repo.PostStore
import top.saltfish.ech0.data.repo.SiteStore
import top.saltfish.ech0.data.isCancellationLike
import top.saltfish.ech0.data.rethrowCancellationLike
import top.saltfish.ech0.ui.AppNav
import top.saltfish.ech0.ui.common.AppMessages
import top.saltfish.ech0.ui.common.ContentPadding
import top.saltfish.ech0.ui.common.Ech0AnimatedText
import top.saltfish.ech0.ui.common.Ech0OverlayTopBar
import top.saltfish.ech0.ui.common.Ech0Loading
import top.saltfish.ech0.ui.common.Ech0ShapeBadge
import top.saltfish.ech0.ui.common.ech0Enter
import top.saltfish.ech0.ui.common.ech0PressScale
import top.saltfish.ech0.ui.common.echoCardKey
import top.saltfish.ech0.ui.common.echoCoverKey
import top.saltfish.ech0.ui.common.echoSharedBounds
import top.saltfish.ech0.ui.common.echoSharedElement
import top.saltfish.ech0.ui.common.Ech0TopPill
import top.saltfish.ech0.ui.common.EmptyStateCard
import top.saltfish.ech0.ui.common.LocalReduceMotion
import top.saltfish.ech0.ui.common.ErrorCard
import top.saltfish.ech0.ui.common.LaunchSession
import top.saltfish.ech0.ui.common.MarkdownText
import top.saltfish.ech0.ui.common.NetImage
import top.saltfish.ech0.ui.common.RefreshIconButton
import top.saltfish.ech0.ui.common.SettingsListRow
import top.saltfish.ech0.ui.common.TagChip
import top.saltfish.ech0.ui.common.dockContentPadding
import top.saltfish.ech0.ui.common.ech0CardBorder
import top.saltfish.ech0.ui.common.ech0CardColors
import top.saltfish.ech0.ui.common.formatTime
import top.saltfish.ech0.ui.common.isCacheStale
import top.saltfish.ech0.data.userMessage
import java.time.LocalDate

private data class DiscoverLoadResult(
    val today: Result<List<Echo>>,
    val hot: Result<List<Echo>>,
    val heatmap: Result<List<HeatmapDay>>,
    val tags: Result<List<Tag>>,
    val onThisDay: Result<List<Echo>>
)

@Composable
fun DiscoverScreen(nav: AppNav) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val coldStart = remember { LaunchSession.consumeDiscover() }
    val tags = remember { mutableStateListOf<Tag>() }
    val heatmap = remember { mutableStateListOf<HeatmapDay>() }
    val todayList = remember { mutableStateListOf<Echo>() }
    val hotList = remember { mutableStateListOf<Echo>() }
    val otdList = remember { mutableStateListOf<Echo>() }
    var randomEcho by remember { mutableStateOf<Echo?>(null) }
    var randomBusy by remember { mutableStateOf(false) }
    var lastSavedAt by remember { mutableStateOf(0L) }

    var refreshing by remember { mutableStateOf(false) }
    val pullState = rememberPullToRefreshState()
    var silentRefreshing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    // 随机一条：点整行或右侧按钮都能掷一次；失败给明确提示，不再静默
    fun rollRandom() {
        if (randomBusy) return
        scope.launch {
            randomBusy = true
            randomEcho = null
            try {
                randomEcho = Ech0Api.randomEcho()
            } catch (e: Exception) {
                if (!e.isCancellationLike()) {
                    AppMessages.show(e.userMessage().ifBlank { "没有抽到，请稍后再试" })
                }
            } finally {
                randomBusy = false
            }
        }
    }

    fun loadAll(silent: Boolean = false) {
        val requestBase = Ech0Api.base()
        if (requestBase.isBlank() || refreshing || silentRefreshing) return
        if (silent) silentRefreshing = true else refreshing = true
        if (!silent) error = null
        val previousIds = (todayList + hotList + otdList).mapTo(mutableSetOf()) { it.id }
        scope.launch {
            try {
                // 5 个接口并行；先全部取回，再统一 swap，刷新失败时保留缓存不闪空
                val loaded = coroutineScope {
                    val today = async {
                        runCatching { Ech0Api.todayEchos() }.rethrowCancellationLike()
                    }
                    val hot = async {
                        runCatching { Ech0Api.hotEchos(8) }.rethrowCancellationLike()
                    }
                    val heatmap = async {
                        runCatching { Ech0Api.heatmap() }.rethrowCancellationLike()
                    }
                    val tags = async {
                        runCatching { SiteStore.tags() }.rethrowCancellationLike()
                    }
                    // 那年今日非致命：失败时沿用旧缓存
                    val onThisDay = async {
                        runCatching { Ech0Api.onThisDay() }.rethrowCancellationLike()
                    }
                    DiscoverLoadResult(
                        today = today.await(),
                        hot = hot.await(),
                        heatmap = heatmap.await(),
                        tags = tags.await(),
                        onThisDay = onThisDay.await()
                    )
                }
                val firstError = loaded.today.exceptionOrNull()
                    ?: loaded.hot.exceptionOrNull()
                    ?: loaded.heatmap.exceptionOrNull()
                    ?: loaded.tags.exceptionOrNull()

                // 请求期间切换了实例：丢弃旧实例结果，避免把旧站内容写进新站列表
                if (requestBase != Ech0Api.base()) return@launch

                val today = loaded.today.getOrNull()
                val hot = loaded.hot.getOrNull()
                val hm = loaded.heatmap.getOrNull()
                val tg = loaded.tags.getOrNull()
                val otd = loaded.onThisDay.getOrNull()

                if (today != null && hot != null && hm != null && tg != null) {
                    // 热门里已经有“今日”的帖子就不再重复展示，少即是多
                    val hotUnique = hot
                        .filterNot { h -> today.any { it.id == h.id } }
                        .take(5)
                    val freshCount = (today + hotUnique + (otd ?: emptyList()))
                        .count { it.id !in previousIds }
                    todayList.clear(); todayList.addAll(today)
                    hotList.clear(); hotList.addAll(hotUnique)
                    heatmap.clear(); heatmap.addAll(hm)
                    tags.clear(); tags.addAll(tg)
                    otd?.let { otdList.clear(); otdList.addAll(it) }
                    lastSavedAt = System.currentTimeMillis()
                    if (silent && freshCount > 0) {
                        AppMessages.show("发现页有 $freshCount 条新内容")
                    }
                    top.saltfish.ech0.data.DiskCache.saveDiscover(
                        context,
                        top.saltfish.ech0.data.DiskCache.DiscoverCache(
                            savedAt = lastSavedAt,
                            today = today, hot = hotUnique, otd = otdList.toList(), heatmap = hm, tags = tg
                        )
                    )
                }
                if (!silent) error = firstError?.userMessage()
            } finally {
                refreshing = false
                silentRefreshing = false
            }
        }
    }

    // DataStore 首帧可能尚未加载完 baseUrl：监听 baseUrl 变化，就绪后触发刷新
    val storeState by top.saltfish.ech0.data.Ech0Store.stateFlow.collectAsState(
        initial = top.saltfish.ech0.data.Ech0Store.current
    )
    val configured = storeState.baseUrl.isNotBlank()
    var loadedBase by remember { mutableStateOf(storeState.baseUrl) }
    LaunchedEffect(storeState.baseUrl) {
        val base = storeState.baseUrl
        if (base.isBlank()) return@LaunchedEffect
        val baseChanged = loadedBase != base
        if (baseChanged) {
            loadedBase = base
            tags.clear()
            heatmap.clear()
            todayList.clear()
            hotList.clear()
            otdList.clear()
            lastSavedAt = 0L
            error = null
            refreshing = false
            silentRefreshing = false
        }

        if (todayList.isEmpty() && hotList.isEmpty() && heatmap.isEmpty() && tags.isEmpty()) {
            val cached = withContext(Dispatchers.IO) {
                top.saltfish.ech0.data.DiskCache.loadDiscover(context)
            }
            if (cached != null && storeState.baseUrl == base) {
                tags.addAll(cached.tags)
                heatmap.addAll(cached.heatmap)
                todayList.addAll(cached.today)
                hotList.addAll(cached.hot)
                otdList.addAll(cached.otd)
                lastSavedAt = cached.savedAt
            }
        }

        if (baseChanged) {
            loadAll()
        } else {
            val cacheEmpty = todayList.isEmpty() && hotList.isEmpty()
            when {
                coldStart || cacheEmpty -> loadAll()
                isCacheStale(lastSavedAt) -> loadAll(silent = true)
            }
        }
    }

    val contentRevision = ContentBus.feedRevision
    LaunchedEffect(contentRevision) {
        if (contentRevision > 0 && configured) loadAll()
    }

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val scrollState = rememberScrollState()
    val compactTopBar by remember { derivedStateOf { scrollState.value > 48 } }

    Box(Modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = refreshing,
            onRefresh = { loadAll() },
            modifier = Modifier.fillMaxSize(),
            state = pullState,
            indicator = {
                PullToRefreshDefaults.LoadingIndicator(
                    state = pullState,
                    isRefreshing = refreshing,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = ContentPadding)
                .padding(top = statusTop + 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DiscoverHeroHeader(
                refreshing = refreshing,
                onRefresh = { loadAll() }
            )
            if (!configured) {
                EmptyStateCard(
                    icon = Icons.Filled.Public,
                    title = "还没有连接实例",
                    hint = "连接后这里会展示今日、热门与那年今日",
                    actionText = "填写实例地址",
                    onAction = nav.openSetup
                )
            } else {
                error?.let {
                    ErrorCard(message = it, onRetry = { loadAll() })
                }

                // 今日（单层分组卡 + 紧凑行 + 分隔线）
                SectionCard(icon = Icons.Filled.WbSunny, title = "今日", count = todayList.size.takeIf { it > 0 }, enterIndex = 0) {
                    if (refreshing && todayList.isEmpty()) Loading()
                    else EchoMiniList(todayList, emptyText = "今天还没有新内容") { nav.openDetail(it) }
                }

                // 热门（直显 top5）
                SectionCard(icon = Icons.Filled.LocalFireDepartment, title = "热门", count = hotList.size.takeIf { it > 0 }, enterIndex = 1) {
                    if (refreshing && hotList.isEmpty()) Loading()
                    else EchoMiniList(hotList, emptyText = "暂无热门内容") { nav.openDetail(it) }
                }

                // 那年今日
                SectionCard(icon = Icons.Filled.EventRepeat, title = "那年今日", count = otdList.size.takeIf { it > 0 }, enterIndex = 2) {
                    if (refreshing && otdList.isEmpty()) Loading()
                    else EchoMiniList(otdList, emptyText = "这些年的今天还没有记录") { nav.openDetail(it) }
                }

                // 随机一条（action 语法：trailing 图标钮 = 掷一次；结果可点进详情）
                Card(
                    modifier = Modifier.fillMaxWidth().ech0Enter(index = 3, key = "discover_random"),
                    shape = MaterialTheme.shapes.largeIncreased,
                    colors = ech0CardColors(),
                    border = ech0CardBorder()
                ) {
                    SettingsListRow(
                        icon = Icons.Filled.Casino,
                        title = "手气不错 · 随机一条",
                        iconBadge = true,
                        valueText = when {
                            randomBusy -> "正在翻一条…"
                            randomEcho != null -> "${formatTime(randomEcho!!.created_at)} · 点按再翻一条"
                            else -> "点按随机翻一条旧说说"
                        },
                        onClick = { rollRandom() },
                        trailing = {
                            if (randomBusy) {
                                Ech0Loading(size = 24.dp, contained = true)
                            } else {
                                IconButton(onClick = { rollRandom() }) {
                                    Icon(
                                        Icons.Filled.Refresh, contentDescription = "换一条",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    )
                }
                // 随机结果卡：弹出/收起展开动画
                val reduceMotion = LocalReduceMotion.current
                AnimatedVisibility(
                    visible = randomEcho != null,
                    enter = expandVertically(
                        if (reduceMotion) snap() else MaterialTheme.motionScheme.defaultSpatialSpec()
                    ) + fadeIn(tween(if (reduceMotion) 0 else 150)),
                    exit = shrinkVertically(
                        if (reduceMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec()
                    ) + fadeOut(tween(if (reduceMotion) 0 else 120))
                ) {
                    randomEcho?.let { e ->
                        val cardInteraction = remember(e.id) { MutableInteractionSource() }
                        Card(
                            onClick = { nav.openDetail(e.id) },
                            interactionSource = cardInteraction,
                            modifier = Modifier.fillMaxWidth().ech0PressScale(
                                cardInteraction,
                                pressedScale = 0.98f
                            ),
                            shape = MaterialTheme.shapes.largeIncreased,
                            colors = ech0CardColors(),
                            border = ech0CardBorder()
                        ) {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                MarkdownText(
                                    markdown = e.content.ifBlank { "（无文字）" }.take(300),
                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp)
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "查看详情",
                                        style = MaterialTheme.typography.labelSmallEmphasized,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Icon(
                                        Icons.Filled.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 热力图：即使这 30 天没有发布，也保留隐约的格子
                SectionCard(icon = null, title = "近 30 天", enterIndex = 4) {
                    Box(Modifier.padding(horizontal = 16.dp)) { HeatmapView(heatmap) }
                }

                // 标签
                if (tags.isNotEmpty()) {
                    SectionCard(icon = Icons.Filled.Tag, title = "标签", count = tags.size, enterIndex = 5) {
                        androidx.compose.foundation.layout.FlowRow(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            tags.take(12).forEach { tag ->
                                TagChip(tag.name) { nav.openTag(tag) }
                            }
                        }
                    }
                }
            }

            // Zen（小行卡，跳转语法）
            Card(
                modifier = Modifier.fillMaxWidth().ech0Enter(index = 6, key = "discover_zen"),
                shape = MaterialTheme.shapes.largeIncreased,
                colors = ech0CardColors(),
                border = ech0CardBorder()
            ) {
                SettingsListRow(
                    icon = Icons.Filled.AutoAwesome,
                    title = "Zen 沉浸浏览",
                    iconBadge = true,
                    chevron = true,
                    enabled = configured,
                    onClick = { if (configured) nav.openZen() }
                )
            }

            Spacer(Modifier.height(dockContentPadding()))
        }
        }
        AnimatedVisibility(
            visible = compactTopBar,
            enter = if (LocalReduceMotion.current) fadeIn(tween(0)) else fadeIn(tween(180)) + slideInVertically(
                animationSpec = tween(220),
                initialOffsetY = { -it / 2 }
            ),
            exit = if (LocalReduceMotion.current) fadeOut(tween(0)) else fadeOut(tween(120)) + slideOutVertically(
                animationSpec = tween(140),
                targetOffsetY = { -it / 2 }
            ),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            DiscoverCompactTopBar(
                refreshing = refreshing,
                onRefresh = { loadAll() }
            )
        }
    }
}

@Composable
private fun DiscoverHeroHeader(
    refreshing: Boolean,
    onRefresh: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .ech0Enter(key = "discover_hero")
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
                    Icons.Filled.Explore,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("发现", style = MaterialTheme.typography.headlineSmallEmphasized)
            Spacer(Modifier.height(2.dp))
            Text(
                "今日 · 热门 · 那年今日",
                style = MaterialTheme.typography.labelMediumEmphasized,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(8.dp))
        Ech0TopPill(color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.9f)) {
            RefreshIconButton(refreshing = refreshing) { onRefresh() }
        }
    }
}

@Composable
private fun DiscoverCompactTopBar(
    refreshing: Boolean,
    onRefresh: () -> Unit
) {
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    Box(Modifier.fillMaxWidth().height(statusTop + 72.dp)) {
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
            Ech0TopPill(color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.9f)) {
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
                                Icons.Filled.Explore,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("发现", style = MaterialTheme.typography.titleSmallEmphasized, maxLines = 1)
                }
            }
            Spacer(Modifier.weight(1f))
            Ech0TopPill(color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.82f)) {
                RefreshIconButton(refreshing = refreshing) { onRefresh() }
            }
        }
    }
}

@Composable
private fun Loading() {
    Row(
        Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Ech0Loading(size = 20.dp, contained = true)
        Text(
            "加载中…",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** 发现页分组卡：单层卡片 + 标题行，内容区由列表行 / 热力图 / 标签自行控制内边距 */
@Composable
private fun SectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    count: Int? = null,
    enterIndex: Int = 0,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().ech0Enter(index = enterIndex, key = "section_$title"),
        shape = MaterialTheme.shapes.largeIncreased,
        colors = ech0CardColors(),
        border = ech0CardBorder()
    ) {
        Column(Modifier.fillMaxWidth()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null) {
                    Ech0ShapeBadge(
                        icon = icon,
                        size = 28.dp,
                        iconSize = 16.dp,
                        shape = MaterialShapes.Cookie4Sided
                    )
                    Spacer(Modifier.width(10.dp))
                }
                Text(title, style = MaterialTheme.typography.titleMediumEmphasized)
                Spacer(Modifier.weight(1f))
                if (count != null) {
                    Ech0AnimatedText(
                        text = "$count 条",
                        style = MaterialTheme.typography.labelSmallEmphasized,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            content()
        }
    }
}

/** 去掉 Markdown 标记并把多段文本压成单行预览，避免小卡第二行只剩一个省略号 */
private fun echoPreviewText(content: String): String = content
    .replace(Regex("!\\[[^\\]]*\\]\\([^)]*\\)"), " ")
    .replace(Regex("[#`*~\\[\\]>]+"), "")
    .replace(Regex("\\s+"), " ")
    .trim()

@Composable
private fun EchoMiniList(
    list: List<Echo>,
    emptyText: String = "暂无内容",
    onClick: (String) -> Unit
) {
    if (list.isEmpty()) {
        Text(
            emptyText,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        return
    }
    Column {
        list.take(5).forEachIndexed { index, e ->
            if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                )
            }
            val preview = echoPreviewText(e.content).ifBlank { "（图片说说）" }.take(120)
            val rowInteraction = remember(e.id) { MutableInteractionSource() }
            Row(
                Modifier
                    .fillMaxWidth()
                    .ech0PressScale(rowInteraction, pressedScale = 0.985f)
                    .clickable(
                        interactionSource = rowInteraction,
                        indication = LocalIndication.current
                    ) { onClick(e.id) }
                    .padding(start = 16.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        preview,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        formatTime(e.created_at),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(6.dp))
                Icon(
                    Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun HeatmapView(days: List<HeatmapDay>) {
    // 注意：days 是 SnapshotStateList，刷新时原地 clear/addAll，引用不变；
    // 直接 remember(days) 会一直复用旧的 normalized，导致热力图刷新后仍为空。
    val normalized = remember(days.toList()) {
        val byDate = days.associateBy { it.date }
        val today = LocalDate.now()
        (29 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong()).toString()
            byDate[date] ?: HeatmapDay(date = date, count = 0)
        }
    }
    val maxCount = normalized.maxOfOrNull { it.count } ?: 0
    val primary = MaterialTheme.colorScheme.primary
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        normalized.chunked(10).forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                week.forEach { day ->
                    val intensity = if (maxCount == 0) 0f else day.count.toFloat() / maxCount
                    val targetColor = when {
                        day.count == 0 -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.35f)
                        intensity > 0.66f -> primary
                        intensity > 0.33f -> primary.copy(0.7f)
                        else -> primary.copy(0.4f)
                    }
                    val color by animateColorAsState(
                        targetValue = targetColor,
                        animationSpec = tween(320),
                        label = "heatmapCell"
                    )
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(30))
                            .background(color)
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                RoundedCornerShape(30)
                            )
                    )
                }
                repeat(10 - week.size) {
                    Box(Modifier.weight(1f).aspectRatio(1f))
                }
            }
        }
    }
}

// ---------- Zen 沉浸瀑布流 ----------

@Composable
fun ZenScreen(onClose: () -> Unit, onOpenDetail: (String) -> Unit) {
    val items = remember { mutableStateListOf<Echo>() }
    var page by remember { mutableStateOf(1) }
    var loading by remember { mutableStateOf(true) }
    var endReached by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyStaggeredGridState(
        initialFirstVisibleItemIndex = ScrollMemory.zenIndex,
        initialFirstVisibleItemScrollOffset = ScrollMemory.zenOffset
    )
    fun saveZenPosition() {
        val anchor = listState.layoutInfo.visibleItemsInfo.firstOrNull()
        ScrollMemory.zenKey = anchor?.key as? String
        ScrollMemory.zenIndex = anchor?.index ?: listState.firstVisibleItemIndex
        ScrollMemory.zenOffset = anchor?.let { (-it.offset.y).coerceAtLeast(0) }
            ?: listState.firstVisibleItemScrollOffset
    }
    var zenScrollRestored by remember { mutableStateOf(false) }
    LaunchedEffect(items.size) {
        if (!zenScrollRestored && items.isNotEmpty()) {
            snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it > 0 }
            val keyIndex = ScrollMemory.zenKey?.let { key ->
                items.indexOfFirst { it.id == key }
            } ?: -1
            val target = (if (keyIndex >= 0) keyIndex else ScrollMemory.zenIndex)
                .coerceIn(0, (listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0))
            if (target > 0 || ScrollMemory.zenOffset > 0) {
                listState.scrollToItem(target, ScrollMemory.zenOffset)
            }
            zenScrollRestored = true
        }
    }
    LaunchedEffect(listState, items.isNotEmpty()) {
        if (items.isEmpty()) return@LaunchedEffect
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            ScrollMemory.zenIndex = index
            ScrollMemory.zenOffset = offset
        }
    }

    LaunchedEffect(Unit) {
        loading = true
        runCatching {
            val r = PostStore.query(EchoQueryDto(page = 1, pageSize = 30))
            items.addAll(r.items)
            page = 2
            endReached = items.size >= r.total
        }.onFailure { error = it.userMessage() }
        loading = false
    }

    Column(Modifier.fillMaxSize()) {
        Ech0OverlayTopBar(
            title = "Zen",
            onClose = onClose,
            navigationIcon = Icons.Filled.Close,
            navigationContentDescription = "关闭",
            actions = {
                if (loading) {
                    Ech0Loading(size = 22.dp, contained = true)
                } else if (items.isNotEmpty()) {
                    Ech0AnimatedText(
                        text = "${items.size} 条",
                        style = MaterialTheme.typography.labelMediumEmphasized,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                }
            }
        )

        error?.let {
            ErrorCard(
                message = it,
                modifier = Modifier.padding(horizontal = ContentPadding, vertical = 8.dp)
            )
        }

        LazyVerticalStaggeredGrid(
            state = listState,
            columns = StaggeredGridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = ContentPadding, end = ContentPadding, top = 6.dp, bottom = 24.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalItemSpacing = 10.dp
        ) {
            items(items, key = { it.id }) { echo ->
                Box(Modifier.animateItem()) {
                    val sharedCard = Modifier.echoSharedBounds(echoCardKey(echo))
                    val coverKey = echoCoverKey(echo)
                    val sharedCover = if (coverKey != null) {
                        Modifier.echoSharedElement(coverKey)
                    } else {
                        Modifier
                    }
                    val zenInteraction = remember(echo.id) { MutableInteractionSource() }
                    Card(
                        onClick = {
                            saveZenPosition()
                            onOpenDetail(echo.id)
                        },
                        interactionSource = zenInteraction,
                        modifier = sharedCard.ech0PressScale(zenInteraction, pressedScale = 0.98f),
                        shape = MaterialTheme.shapes.largeIncreased,
                        colors = ech0CardColors(),
                        border = ech0CardBorder()
                    ) {
                    Column(Modifier.fillMaxWidth().padding(10.dp)) {
                        val imageFile = echo.echo_files.firstOrNull()?.file
                        if (imageFile != null) {
                            val iw = imageFile.width ?: 0
                            val ih = imageFile.height ?: 0
                            val ar = if (iw > 0 && ih > 0) iw.toFloat() / ih else 0.8f
                            NetImage(
                                url = Ech0Api.resolveUrl(imageFile.url),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(ar.coerceIn(0.6f, 1.6f))
                                    .clip(MaterialTheme.shapes.medium)
                                    .then(sharedCover)
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        if (echo.content.isNotBlank()) {
                            MarkdownText(
                                markdown = echo.content,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            formatTime(echo.created_at),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                }
            }
        }
    }
}
