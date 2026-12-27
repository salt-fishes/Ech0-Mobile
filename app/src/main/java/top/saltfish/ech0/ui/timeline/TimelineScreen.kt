@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package top.saltfish.ech0.ui.timeline

import top.saltfish.ech0.ui.events.TimelineTagBus
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.OutlinedTextField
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
import top.saltfish.ech0.data.canPublishEcho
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
import top.saltfish.ech0.ui.common.Ech0AnimatedText
import top.saltfish.ech0.ui.common.Ech0LinearWavyProgress
import top.saltfish.ech0.ui.common.Ech0Loading
import top.saltfish.ech0.ui.common.ech0Enter
import top.saltfish.ech0.ui.common.ech0PressScale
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
import top.saltfish.ech0.ui.common.formatTime
import top.saltfish.ech0.ui.common.exportPostOf
import top.saltfish.ech0.ui.common.compactBarScrimBrush
import top.saltfish.ech0.ui.common.isCacheStale
import top.saltfish.ech0.ui.common.shareTextOf
import top.saltfish.ech0.data.userMessage
import java.net.URI

@Composable
fun TimelineScreen(nav: AppNav) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    // 响应式读取（DataStore 首帧未就绪时也能自动刷新）
    val state by top.saltfish.ech0.data.Ech0Store.stateFlow.collectAsState(
        initial = top.saltfish.ech0.data.Ech0Store.current
    )

    val coldStart = remember { LaunchSession.consumeTimeline() }
    val items = remember { mutableStateListOf<Echo>() }
    var lastSavedAt by remember { mutableStateOf(0L) }
    var page by remember { mutableIntStateOf(1) }
    var refreshing by remember { mutableStateOf(false) }
    val pullState = rememberPullToRefreshState()
    var silentRefreshing by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var endReached by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }
    var searchActive by remember { mutableStateOf(false) }
    var scrollTopTick by remember { mutableIntStateOf(0) }
    val searchFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    var tagFilter by remember { mutableStateOf<Tag?>(null) }
    var showMonthPanel by remember { mutableStateOf(false) }
    // 初始化成当前 baseUrl：首次进入不误判为“切换实例”，仍可先展示磁盘缓存
    var loadedBase by remember { mutableStateOf(state.baseUrl) }

    suspend fun load(reset: Boolean, silent: Boolean = false, forceNetwork: Boolean = false) {
        val requestBase = state.baseUrl
        if (reset) {
            if (refreshing || silentRefreshing) return
            if (silent) silentRefreshing = true else refreshing = true
        } else {
            if (loadingMore || endReached || refreshing || silentRefreshing) return
            loadingMore = true
        }
        if (!silent) error = null
        try {
            val query = top.saltfish.ech0.data.EchoQueryDto(
                page = if (reset) 1 else page,
                pageSize = 20,
                search = search.ifBlank { null },
                tagIds = tagFilter?.let { listOf(it.id) }
            )
            // 手动刷新/搜索强制走网络；初次/分页/静默刷新允许复用 PostStore
            val result = PostStore.query(query, force = forceNetwork)
            // 请求期间切换了实例：丢弃旧实例结果
            if (requestBase != state.baseUrl) return
            if (reset) {
                val previousIds = items.mapTo(mutableSetOf()) { it.id }
                if (silent) {
                    // 后台静默刷新：更新已有条目，并把新记录插入顶部，不显示转圈
                    val freshPage = result.items.distinctBy { it.id }
                    val freshById = freshPage.associateBy { it.id }
                    for (index in items.indices) {
                        freshById[items[index].id]?.let { items[index] = it }
                    }
                    val fresh = freshPage.filter { it.id !in previousIds }
                    if (fresh.isNotEmpty()) {
                        items.addAll(0, fresh)
                        AppMessages.show("有 ${fresh.size} 条新内容")
                    }
                    lastSavedAt = System.currentTimeMillis()
                    if (search.isBlank() && tagFilter == null) {
                        DiskCache.saveTimeline(context, items.toList())
                    }
                } else {
                    items.clear()
                    items.addAll(result.items)
                    page = 2
                    lastSavedAt = System.currentTimeMillis()
                    // 默认信息流成功加载后写缓存（搜索/标签结果不覆盖主缓存）
                    if (search.isBlank() && tagFilter == null) {
                        DiskCache.saveTimeline(context, items.toList())
                    }
                }
            } else {
                val existing = items.mapTo(mutableSetOf()) { it.id }
                items.addAll(result.items.filter { existing.add(it.id) })
                page += 1
            }
            // 防止分页边界重叠 / 历史缓存造成同一条内容出现两次
            val deduped = items.distinctBy { it.id }
            if (deduped.size != items.size) {
                items.clear()
                items.addAll(deduped)
            }
            endReached = items.size >= result.total || result.items.isEmpty()
        } catch (e: Exception) {
            if (e.isCancellationLike()) return
            if (!silent) {
                val msg = e.userMessage()
                error = if (items.isEmpty()) msg else "刷新失败：$msg"
            }
        } finally {
            refreshing = false
            silentRefreshing = false
            loadingMore = false
        }
    }

    LaunchedEffect(Unit) {
        TimelineTagBus.pending?.let { tag ->
            TimelineTagBus.pending = null
            tagFilter = tag
            scrollTopTick++
            load(true)
        }
    }

    // 搜索展开：等列表回到顶部、输入框进入组合后自动聚焦并弹出键盘
    LaunchedEffect(searchActive) {
        if (searchActive) {
            delay(220)
            runCatching { searchFocus.requestFocus() }
            keyboard?.show()
        }
    }

    LaunchedEffect(state.baseUrl) {
        val base = state.baseUrl
        if (base.isBlank()) return@LaunchedEffect
        val baseChanged = loadedBase != base
        if (baseChanged) {
            // 切换实例：清空旧列表和筛选条件，重新加载
            loadedBase = base
            items.clear()
            page = 1
            lastSavedAt = 0L
            endReached = false
            error = null
            search = ""
            searchActive = false
            tagFilter = null
            refreshing = false
            silentRefreshing = false
            loadingMore = false
        }

        // 缓存读写都放到 IO 线程；页面在 DataStore 首帧加载完成后也能恢复首屏
        if (items.isEmpty()) {
            val cached = withContext(Dispatchers.IO) { DiskCache.loadTimelineCache(context) }
            if (cached != null && items.isEmpty() && state.baseUrl == base) {
                items.addAll(cached.items.distinctBy { it.id })
                lastSavedAt = cached.savedAt
            }
        }

        if (baseChanged) {
            load(true)
        } else {
            when {
                // 启动后第一次刷新照常显示进度；之后再过期刷新走静默
                coldStart || items.isEmpty() -> load(true)
                isCacheStale(lastSavedAt) -> load(true, silent = true)
            }
        }
    }

    // 发布 / 编辑 / 删除后立即刷新，不再等缓存 TTL
    val feedTick = ContentBus.feedRevision
    LaunchedEffect(feedTick) {
        if (feedTick > 0 && state.baseUrl.isNotBlank()) load(true, forceNetwork = true)
    }

    // 首页自动刷新：按设置的信息流缓存间隔静默拉取，月份面板随 items 同步更新
    LaunchedEffect(state.baseUrl, state.feedCacheTtlMinutes, search, tagFilter) {
        val interval = state.feedCacheTtlMinutes.coerceIn(1, 60) * 60_000L
        while (true) {
            delay(interval)
            if (state.baseUrl.isNotBlank()) {
                load(true, silent = true, forceNetwork = true)
            }
        }
    }

    // 从后台回到前台：已有内容且缓存过期时静默刷新，避免首页长期停留在旧内容
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (state.baseUrl.isNotBlank() && items.isNotEmpty() && lastSavedAt > 0 &&
            isCacheStale(lastSavedAt)
        ) {
            scope.launch { load(true, silent = true, forceNetwork = true) }
        }
    }

    // edge-to-edge：Hero Header 跟随列表滚动，只有滚出后才出现紧凑浮动顶栏
    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val listHeaderCount = 1 +
        (if (searchActive) 1 else 0) +
        (if (tagFilter != null) 1 else 0) +
        (if (error != null) 1 else 0)
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = ScrollMemory.timelineIndex,
        initialFirstVisibleItemScrollOffset = ScrollMemory.timelineOffset
    )
    // 搜索 / 标签筛选变化后回到列表顶部，避免停留在旧滚动位置
    LaunchedEffect(scrollTopTick) {
        if (scrollTopTick > 0) listState.scrollToItem(0)
    }
    // 新发布成功：清掉首页记忆位置并回到顶部，直接看到新说说
    val feedScrollTop = ContentBus.feedScrollTopRevision
    LaunchedEffect(feedScrollTop) {
        if (feedScrollTop > 0) {
            ScrollMemory.timelineKey = null
            ScrollMemory.timelineIndex = 0
            ScrollMemory.timelineOffset = 0
            listState.scrollToItem(0)
        }
    }
    fun saveTimelinePosition() {
        val anchor = listState.layoutInfo.visibleItemsInfo.firstOrNull { info ->
            (info.key as? String)?.let { key -> items.any { it.id == key } } == true
        }
        ScrollMemory.timelineKey = anchor?.key as? String
        ScrollMemory.timelineIndex = anchor?.index ?: listState.firstVisibleItemIndex
        ScrollMemory.timelineOffset = anchor?.let { (-it.offset).coerceAtLeast(0) }
            ?: listState.firstVisibleItemScrollOffset
    }
    var timelineScrollRestored by remember { mutableStateOf(false) }
    LaunchedEffect(items.size) {
        if (!timelineScrollRestored && items.isNotEmpty()) {
            snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it > 0 }
            val keyIndex = ScrollMemory.timelineKey?.let { key ->
                items.indexOfFirst { it.id == key }
            } ?: -1
            val target = if (keyIndex >= 0) {
                listHeaderCount + keyIndex
            } else {
                ScrollMemory.timelineIndex
            }.coerceIn(0, (listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0))
            if (target > 0 || ScrollMemory.timelineOffset > 0) {
                listState.scrollToItem(target, ScrollMemory.timelineOffset)
            }
            timelineScrollRestored = true
        }
    }
    LaunchedEffect(listState, items.isNotEmpty()) {
        if (items.isEmpty()) return@LaunchedEffect
        snapshotFlow {
            listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            ScrollMemory.timelineIndex = index
            ScrollMemory.timelineOffset = offset
        }
    }
    val shouldLoadMore by remember {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val threshold = if (top.saltfish.ech0.data.net.NetworkPolicy.canPreload()) 4 else 1
            last >= listState.layoutInfo.totalItemsCount - threshold &&
                !endReached && !refreshing && !loadingMore && items.isNotEmpty()
        }
    }
    LaunchedEffect(shouldLoadMore) {
        // loadingMore 会改变 shouldLoadMore，直接调用会被取消；放到独立 scope 执行
        if (shouldLoadMore) scope.launch { load(false) }
    }

    Box(Modifier.fillMaxSize()) {
        // 全出血列表（内容从状态栏下开始，滚动时钻到透明顶栏之下）
        PullToRefreshBox(
            isRefreshing = refreshing,
            onRefresh = { scope.launch { load(true, forceNetwork = true) } },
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
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = ContentPadding,
                    end = ContentPadding,
                    top = statusTop + 4.dp,
                    bottom = dockContentPadding()
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "hero") {
                    Box(Modifier.ech0Enter(key = "timeline_hero")) {
                        TimelineHeroHeader(
                            serverName = state.serverName.ifBlank { "Ech0" },
                            countLabel = if (items.isEmpty()) "首页" else "${items.size} 条说说",
                            logoUrl = Branding.logoUrl,
                            lowData = state.lowDataMode,
                            searchActive = searchActive,
                            refreshing = refreshing,
                            onSearch = { searchActive = true; scrollTopTick++ },
                            onMonth = { showMonthPanel = true },
                            onRefresh = { scope.launch { load(true, forceNetwork = true) } }
                        )
                    }
                }

                // 搜索行（激活时展开）
                if (searchActive) {
                    item(key = "search_row") {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .animateItem()
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SearchBarDefaults.InputField(
                                query = search,
                                onQueryChange = { search = it },
                                onSearch = {
                                    keyboard?.hide()
                                    scrollTopTick++
                                    scope.launch { load(true, forceNetwork = true) }
                                },
                                expanded = false,
                                onExpandedChange = {},
                                placeholder = { Text("搜索说说…") },
                                leadingIcon = {
                                    Icon(Icons.Filled.Search, contentDescription = null)
                                },
                                trailingIcon = {
                                    IconButton(onClick = {
                                        searchActive = false
                                        search = ""
                                        keyboard?.hide()
                                        scrollTopTick++
                                        scope.launch { load(true, forceNetwork = true) }
                                    }) {
                                        Icon(Icons.Filled.Close, contentDescription = "关闭搜索")
                                    }
                                },
                                modifier = Modifier.weight(1f).focusRequester(searchFocus)
                            )
                        }
                    }
                }

                // 标签筛选回显：点标签后从这里清除（M3E tonal pill）
                tagFilter?.let { selected ->
                    item(key = "tag_filter") {
                        val pillInteraction = remember { MutableInteractionSource() }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .animateItem(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                onClick = {
                                    tagFilter = null
                                    scrollTopTick++
                                    scope.launch { load(true, forceNetwork = true) }
                                },
                                interactionSource = pillInteraction,
                                shape = MaterialTheme.shapes.small,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.ech0PressScale(
                                    pillInteraction,
                                    pressedScale = 0.93f
                                )
                            ) {
                                Row(
                                    Modifier.padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "#${selected.name}",
                                        style = MaterialTheme.typography.labelLargeEmphasized
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.Filled.Close, contentDescription = "清除标签",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            Text(
                                "按标签筛选",
                                style = MaterialTheme.typography.labelSmallEmphasized,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // 错误只留一处：可重试、可去设置
                error?.let { err ->
                    item(key = "error") {
                        Box(Modifier.animateItem()) {
                            ErrorCard(
                                message = err,
                                onRetry = { scope.launch { load(true, forceNetwork = true) } },
                                onSettings = nav.openSettings
                            )
                        }
                    }
                }

                if (endReached && items.isEmpty() && error == null && !refreshing) {
                    item(key = "empty") {
                        val filtering = (searchActive && search.isNotBlank()) || tagFilter != null
                        if (state.baseUrl.isBlank()) {
                            EmptyStateCard(
                                icon = Icons.Filled.Public,
                                title = "还没有连接实例",
                                hint = "连接你的 Ech0 站点后，说说会出现在这里",
                                actionText = "填写实例地址",
                                onAction = nav.openSetup
                            )
                        } else if (filtering) {
                            EmptyStateCard(
                                icon = Icons.Filled.Search,
                                title = "没有匹配的说说",
                                hint = if (tagFilter != null) {
                                    "当前标签「#${tagFilter?.name}」下没有内容，试试清除筛选"
                                } else {
                                    "换个关键词再试试"
                                },
                                actionText = "清除筛选",
                                onAction = {
                                    searchActive = false
                                    search = ""
                                    tagFilter = null
                                    keyboard?.hide()
                                    scrollTopTick++
                                    scope.launch { load(true, forceNetwork = true) }
                                }
                            )
                        } else {
                            val canPublish = canPublishEcho(state)
                            EmptyStateCard(
                                icon = Icons.Filled.Create,
                                title = "还没有说说",
                                hint = if (canPublish) "写下第一条吧" else "站长还没有发布过内容",
                                actionText = if (canPublish) "发一条" else null,
                                onAction = if (canPublish) nav.openComposer else null
                            )
                        }
                    }
                }

                itemsIndexed(items, key = { _, e -> e.id }) { _, echo ->
                    // item 增删/移动时淡入 + 弹簧位移（M3 列表动画）
                    Box(Modifier.animateItem()) {
                        EchoCard(
                            echo = echo,
                            onClick = {
                                saveTimelinePosition()
                                nav.openDetail(echo.id)
                            },
                            onComment = {
                                saveTimelinePosition()
                                CommentFocusBus.request("local:${echo.id}")
                                nav.openDetail(echo.id)
                            },
                            onTagClick = { tag ->
                                tagFilter = tag
                                scrollTopTick++
                                scope.launch { load(true, forceNetwork = true) }
                            },
                            onReload = { scope.launch { load(true, forceNetwork = true) } }
                        )
                    }
                }

                if (loadingMore || (refreshing && items.isEmpty())) {
                    item(key = "loading") {
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            Ech0Loading(size = 36.dp, contained = true)
                        }
                    }
                }
                if (endReached && items.isNotEmpty()) {
                    item(key = "end") {
                        Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                            Text(
                                "— 到底了 · 共 ${items.size} 条 —",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Hero Header 滚出后再出现紧凑浮动顶栏；顶部本身不铺实底，保持 edge-to-edge
        val compactTopBar by remember {
            derivedStateOf { listState.firstVisibleItemIndex > 0 }
        }
        val reduceMotion = LocalReduceMotion.current
        AnimatedVisibility(
            visible = compactTopBar,
            enter = if (reduceMotion) fadeIn(tween(0)) else fadeIn(tween(180)) + slideInVertically(
                animationSpec = tween(220),
                initialOffsetY = { -it / 2 }
            ),
            exit = if (reduceMotion) fadeOut(tween(0)) else fadeOut(tween(120)) + slideOutVertically(
                animationSpec = tween(140),
                targetOffsetY = { -it / 2 }
            ),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(statusTop + 72.dp)
                    .background(compactBarScrimBrush(state.backgroundStyle, state.backgroundImage))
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
                            TimelineLogo(
                                size = 24.dp,
                                logoUrl = Branding.logoUrl,
                                lowData = state.lowDataMode
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                state.serverName.ifBlank { "Ech0" },
                                style = MaterialTheme.typography.titleSmallEmphasized,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    TimelineActions(
                        searchActive = searchActive,
                        refreshing = refreshing,
                        onSearch = { searchActive = true; scrollTopTick++ },
                        onMonth = { showMonthPanel = true },
                        onRefresh = { scope.launch { load(true, forceNetwork = true) } }
                    )
                }
            }
        }
        AnimatedVisibility(
            visible = silentRefreshing && !refreshing,
            enter = fadeIn(tween(if (LocalReduceMotion.current) 0 else 160)),
            exit = fadeOut(tween(if (LocalReduceMotion.current) 0 else 160)),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Ech0LinearWavyProgress(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = statusTop, start = ContentPadding, end = ContentPadding)
            )
        }
    }

    val visibleMonth = items.getOrNull(
        (listState.firstVisibleItemIndex - listHeaderCount).coerceAtLeast(0)
    )?.let { monthOf(it.created_at) }

    if (showMonthPanel) {
        MonthSidePanel(
            months = monthsOf(items.map { it.created_at }),
            selected = visibleMonth,
            onPick = { month ->
                showMonthPanel = false
                scope.launch {
                    var index = items.indexOfFirst { monthOf(it.created_at) == month }
                    var attempts = 0
                    // 月份还没加载到：按页向后加载，最多 12 页，避免无限请求
                    while (index < 0 && !endReached && error == null && attempts < 12) {
                        val before = items.size
                        load(false)
                        attempts++
                        index = items.indexOfFirst { monthOf(it.created_at) == month }
                        if (items.size == before && endReached) break
                    }
                    if (index < 0) {
                        AppMessages.show("这个月份没有内容，或还没有加载到")
                        return@launch
                    }
                    val max = (listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)
                    val target = (listHeaderCount + index).coerceIn(0, max)
                    listState.animateScrollToItem(target)
                }
            },
            onLoadMore = {
                scope.launch { load(false) }
            },
            loadingMore = loadingMore,
            endReached = endReached,
            onDismiss = { showMonthPanel = false }
        )
    }
}

@Composable
private fun TimelineHeroHeader(
    serverName: String,
    countLabel: String,
    logoUrl: String?,
    lowData: Boolean,
    searchActive: Boolean,
    refreshing: Boolean,
    onSearch: () -> Unit,
    onMonth: () -> Unit,
    onRefresh: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TimelineLogo(size = 44.dp, logoUrl = logoUrl, lowData = lowData)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                serverName,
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
        TimelineActions(
            searchActive = searchActive,
            refreshing = refreshing,
            onSearch = onSearch,
            onMonth = onMonth,
            onRefresh = onRefresh
        )
    }
}

@Composable
private fun TimelineLogo(
    size: androidx.compose.ui.unit.Dp,
    logoUrl: String?,
    lowData: Boolean
) {
    Surface(
        modifier = Modifier.size(size),
        shape = MaterialShapes.Cookie9Sided.toShape(),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Box(
            Modifier.fillMaxSize().padding(size * 0.12f),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_tree_logo),
                contentDescription = "站点图标",
                modifier = Modifier.fillMaxSize()
            )
            if (logoUrl != null && !lowData) {
                AsyncImage(
                    model = logoUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            }
        }
    }
}

@Composable
private fun TimelineActions(
    searchActive: Boolean,
    refreshing: Boolean,
    onSearch: () -> Unit,
    onMonth: () -> Unit,
    onRefresh: () -> Unit
) {
    Ech0TopPill(color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.82f)) {
        Row(
            Modifier.padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!searchActive) {
                IconButton(onClick = onSearch, modifier = Modifier.size(40.dp)) {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = "搜索",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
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
