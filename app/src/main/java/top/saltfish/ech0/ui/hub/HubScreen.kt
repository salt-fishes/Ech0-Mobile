@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)

package top.saltfish.ech0.ui.hub

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import top.saltfish.ech0.data.rememberRemoteServerVersion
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

internal data class HubPost(
    val echo: Echo,
    val source: String,
    val sourceUrl: String
)

/** 聚合去重 / 列表 key：来源 + 说说 id，避免不同实例的相同 id 互相覆盖 */
internal fun hubKey(sourceUrl: String, echoId: String): String =
    sourceUrl.trimEnd('/') + "|" + echoId

internal fun hubPostKey(post: HubPost): String = hubKey(post.sourceUrl, post.echo.id)

/** 分页以「来源」为单位：某个友链失败不会拖住其他来源，也不会跳过失败页 */
private data class HubSource(
    val key: String,
    val name: String
)

private data class HubFetch(
    val source: HubSource,
    val page: Int,
    val result: Result<List<Echo>>
)

private const val HubPageSize = 20
private const val HubSourceTimeoutMs = 8_000L

/** 全局记录友链已处理到的 feedRevision：只在内容真正变化后合并刷新一次 */
private var hubHandledFeedRevision = 0

private fun sameInstance(a: String, b: String): Boolean =
    a.trimEnd('/').equals(b.trimEnd('/'), ignoreCase = true)

private fun instanceKey(url: String): String = url.trimEnd('/').lowercase()

/** 友链：本站 + Connect 实例互联聚合时间线 */
@Composable
fun HubScreen(nav: AppNav) {
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val uriHandler = LocalUriHandler.current

    val coldStart = remember { LaunchSession.consumeHub() }
    var self by remember { mutableStateOf<ConnectInfo?>(null) }
    val friends = remember { mutableStateListOf<ConnectInfo>() }
    // 上次成功获取过的实例：接口返回空时用来区分「没配置」和「配置了但不可达」
    var knownFriends by remember { mutableStateOf<List<ConnectInfo>>(emptyList()) }
    // 服务器原始 Connect 配置；null 表示旧版服务端没有该接口，退回本机记录判断
    var configuredSites by remember { mutableStateOf<List<ConnectedSite>?>(null) }
    val merged = remember { mutableStateListOf<HubPost>() }
    var lastSavedAt by remember { mutableLongStateOf(0L) }
    var refreshing by remember { mutableStateOf(false) }
    val pullState = rememberPullToRefreshState()
    var silentRefreshing by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    var endReached by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var loadMoreError by remember { mutableStateOf<String?>(null) }
    var showMonthPanel by remember { mutableStateOf(false) }
    // null = 全部来源；否则只看某个实例（sourceUrl）；从详情返回时沿用上次筛选
    var sourceFilter by remember { mutableStateOf(ScrollMemory.hubFilter) }
    LaunchedEffect(sourceFilter) {
        ScrollMemory.hubFilter = sourceFilter
    }
    // 每个来源已加载到第几页、是否已到底、上次是否失败；失败页不推进，重试仍从原页开始
    var sourcePages by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var exhaustedSources by remember { mutableStateOf<Set<String>>(emptySet()) }

    suspend fun load(reset: Boolean, silent: Boolean = false, force: Boolean = false) {
        val localBase = Ech0Api.base().trimEnd('/')
        if (localBase.isBlank()) return
        if (reset && (refreshing || silentRefreshing)) return
        if (!reset && (loadingMore || endReached || refreshing || silentRefreshing)) return
        if (reset) {
            if (silent) silentRefreshing = true else refreshing = true
        } else {
            loadingMore = true
        }
        if (!silent) {
            error = null
            loadMoreError = null
        }
        try {
            // 本站信息、可达友链与原始 Connect 配置互不依赖，并行获取
            val (localSelf, friendList, siteList) = coroutineScope {
                val selfDeferred = async {
                    runCatching { SiteStore.self(force = force) }
                        .rethrowCancellationLike().getOrNull()
                }
                val friendsDeferred = async {
                    runCatching { SiteStore.connects(force = force) }
                        .rethrowCancellationLike().getOrNull()
                }
                val sitesDeferred = async {
                    runCatching { SiteStore.connectList(force = force) }
                        .rethrowCancellationLike().getOrNull()
                }
                Triple(selfDeferred.await(), friendsDeferred.await(), sitesDeferred.await())
            }
            val fallbackSelf = self ?: ConnectInfo()
            val rawSelf = localSelf ?: fallbackSelf
            // 服务端 Connect 信息可能还是安装默认值（Ech0 / example.com）：
            // 用当前站点名和账号头像兜底，避免「友链」里自己的来源显示成 Ech0。
            val displaySelf = rawSelf.copy(
                server_name = rawSelf.server_name
                    .takeIf { it.isNotBlank() && !it.equals("Ech0", ignoreCase = true) }
                    ?: top.saltfish.ech0.data.Ech0Store.current.username.ifBlank { "我的 Ech0" },
                server_url = rawSelf.server_url
                    .takeIf { it.isNotBlank() && !it.contains("example.com", ignoreCase = true) }
                    ?: localBase,
                logo = rawSelf.logo
                    ?.takeIf { it.isNotBlank() && !it.contains("example.com", ignoreCase = true) }
                    ?: top.saltfish.ech0.data.Ech0Store.current.avatarUrl.ifBlank { null }
            )
            self = displaySelf

            val remoteFriends = friendList?.filter { !sameInstance(it.server_url, localBase) }
            if (remoteFriends != null) {
                friends.clear(); friends.addAll(remoteFriends)
            }
            val friendSnapshot = remoteFriends ?: friends.toList()
            friendSnapshot.forEach { friend ->
                if (friend.server_url.isNotBlank() && friend.version.isNotBlank()) {
                    rememberRemoteServerVersion(friend.server_url, friend.version)
                }
            }
            val sources = buildList {
                add(HubSource(localBase, displaySelf.server_name))
                friendSnapshot.forEach { friend ->
                    val key = friend.server_url.trimEnd('/')
                    if (key.isNotBlank()) add(HubSource(key, friend.server_name))
                }
            }.distinctBy { it.key }

            // 下拉刷新从第 1 页重新开始；静默刷新只合并第 1 页，保留已有分页进度
            val nextPages = if (reset && !silent) mutableMapOf<String, Int>() else sourcePages.toMutableMap()
            val nextExhausted =
                if (reset && !silent) mutableSetOf<String>() else exhaustedSources.toMutableSet()
            val failed = mutableSetOf<String>()
            val incoming = mutableListOf<HubPost>()

            val activeSources = sources.filter { reset || !nextExhausted.contains(it.key) }
            val sourceSemaphore = Semaphore(4)
            val fetched = coroutineScope {
                activeSources.map { source ->
                    async {
                        val targetPage = if (reset) 1 else (nextPages[source.key] ?: 0) + 1
                        val isLocal = source.key == localBase
                        val result: Result<List<Echo>> = try {
                            val items: List<Echo> = sourceSemaphore.withPermit {
                                withTimeout(HubSourceTimeoutMs) {
                                    if (isLocal) {
                                        // 首页和友链本地源共享同一份 PostStore 查询/实体缓存
                                        PostStore.query(
                                            EchoQueryDto(page = targetPage, pageSize = HubPageSize),
                                            force = force
                                        ).items
                                    } else {
                                        Ech0Api.remoteEchoPage(source.key, targetPage, HubPageSize).items
                                    }
                                }
                            }
                            Result.success(items)
                        } catch (e: TimeoutCancellationException) {
                            Result.failure(e)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Result.failure(e)
                        }
                        HubFetch(source = source, page = targetPage, result = result)
                    }
                }.awaitAll()
            }

            fetched.forEach { fetch ->
                val source = fetch.source
                fetch.result.onSuccess { items ->
                    // 静默刷新只合并第 1 页，不倒退已有分页进度；首次无进度时记为第 1 页
                    if (!reset) {
                        nextPages[source.key] = fetch.page
                    } else if (!silent || !nextPages.containsKey(source.key)) {
                        nextPages[source.key] = 1
                    }
                    if (items.size >= HubPageSize) nextExhausted.remove(source.key)
                    else nextExhausted.add(source.key)
                    incoming += items.map { echo -> HubPost(echo, source.name, source.key) }
                }.onFailure {
                    // 失败不推进页码、不标记到底，重试时仍请求这一页
                    failed += source.key
                }
            }

            // 请求期间切换了实例：丢弃旧实例结果
            if (localBase != Ech0Api.base().trimEnd('/')) return
            if (siteList != null) {
                configuredSites = siteList.filter { it.connect_url.isNotBlank() }
            }
            if (remoteFriends != null && remoteFriends.isNotEmpty()) {
                knownFriends = (knownFriends + remoteFriends)
                    .distinctBy { it.server_url.trimEnd('/') }
            }

            sourcePages = nextPages
            exhaustedSources = nextExhausted

            val allOk = failed.isEmpty()
            // 全部成功后整体替换；部分失败时保留旧内容并合并成功来源，避免刷新把列表清空
            if (reset && !silent && allOk) merged.clear()
            val seen = merged.mapTo(mutableSetOf()) { hubPostKey(it) }
            val fresh = incoming.filter { seen.add(hubPostKey(it)) }
            fresh.forEach { merged.add(it) }
            val sorted = merged.distinctBy { hubPostKey(it) }.sortedByDescending { it.echo.created_at }
            merged.clear(); merged.addAll(sorted)

            val sourceKeys = sources.mapTo(mutableSetOf()) { it.key }
            endReached = allOk && sourceKeys.isNotEmpty() &&
                sourceKeys.all { nextExhausted.contains(it) }

            val failureText = when {
                allOk -> null
                failed.size >= sources.size -> "友链加载失败，请检查网络后重试"
                else -> "有 ${failed.size} 个来源加载失败，已显示其余内容"
            }
            if (!reset) loadMoreError = failureText
            if (reset && !silent) error = failureText

            if (silent && fresh.isNotEmpty()) {
                AppMessages.show("友链有 ${fresh.size} 条新内容")
            }
            if (allOk || incoming.isNotEmpty()) {
                lastSavedAt = System.currentTimeMillis()
                DiskCache.saveHub(
                    context,
                    DiskCache.HubCache(
                        savedAt = lastSavedAt,
                        self = displaySelf,
                        friends = friends.toList(),
                        merged = merged.map {
                            DiskCache.HubEntry(it.echo, it.source, it.sourceUrl)
                        },
                        sourcePages = sourcePages,
                        exhaustedSources = exhaustedSources,
                        lastSeenFriends = knownFriends
                    )
                )
            }
        } catch (e: Exception) {
            if (e.isCancellationLike()) return
            if (reset && !silent) error = e.userMessage()
            if (!reset) loadMoreError = e.userMessage()
        } finally {
            refreshing = false
            silentRefreshing = false
            loadingMore = false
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
            self = null
            friends.clear()
            knownFriends = emptyList()
            configuredSites = null
            merged.clear()
            sourcePages = emptyMap()
            exhaustedSources = emptySet()
            lastSavedAt = 0L
            sourceFilter = null
            ScrollMemory.hubFilter = null
            endReached = false
            error = null
            loadMoreError = null
            refreshing = false
            silentRefreshing = false
            loadingMore = false
        }

        if (merged.isEmpty() && friends.isEmpty()) {
            val cached = withContext(Dispatchers.IO) { DiskCache.loadHub(context) }
            if (cached != null && storeState.baseUrl == base) {
                self = cached.self
                friends.addAll(cached.friends)
                knownFriends = cached.lastSeenFriends.ifEmpty { cached.friends }
                cached.merged.distinctBy { hubKey(it.sourceUrl, it.echo.id) }.forEach {
                    merged.add(HubPost(it.echo, it.source, it.sourceUrl))
                }
                sourcePages = cached.sourcePages
                exhaustedSources = cached.exhaustedSources
                lastSavedAt = cached.savedAt
            }
        }

        if (baseChanged) {
            load(true)
        } else {
            when {
                coldStart || merged.isEmpty() -> load(true)
                isCacheStale(lastSavedAt) -> load(true, silent = true)
            }
        }
    }

    val contentRevision = ContentBus.feedRevision
    LaunchedEffect(contentRevision) {
        // 首次组合时 merged 可能还是空的，不能以「已有内容」作为刷新条件；
        // load() 内部会用 refreshing/loadingMore 去重。
        // 内容变更只需静默合并一次（全局记录已处理的版本），避免每次从详情返回都
        // 重置分页/清空列表导致滚动位置跳回前面。
        if (contentRevision > hubHandledFeedRevision && storeState.baseUrl.isNotBlank()) {
            hubHandledFeedRevision = contentRevision
            if (contentRevision > 0) load(true, silent = true, force = true)
        }
    }

    // /api/connects/info 只返回可达实例；用原始 Connect 配置判断「没配置」还是「配置了但不可达」
    val localUrl = storeState.baseUrl.trimEnd('/')
    val reachableKeys = buildSet {
        if (localUrl.isNotBlank()) add(instanceKey(localUrl))
        friends.forEach { add(instanceKey(it.server_url)) }
    }
    val configuredUrls = configuredSites?.map { it.connect_url }
    val missingFriends = if (error == null && !refreshing) {
        if (configuredUrls != null) {
            configuredUrls
                .filter { it.isNotBlank() && instanceKey(it) !in reachableKeys }
                .distinctBy { instanceKey(it) }
                .map { url ->
                    val known = knownFriends.firstOrNull { sameInstance(it.server_url, url) }
                    ConnectInfo(
                        server_name = known?.server_name.orEmpty(),
                        server_url = url,
                        logo = known?.logo
                    )
                }
        } else {
            knownFriends.filter { instanceKey(it.server_url) !in reachableKeys }
        }
    } else {
        emptyList()
    }
    val totalInstances = friends.size + missingFriends.size
    val missingFromServerConfig = configuredUrls != null
    val instanceCountLabel = if (missingFriends.isEmpty()) {
        "${friends.size} 个实例"
    } else {
        "${friends.size}/$totalInstances 个实例"
    }

    fun sourceLabel(key: String?): String {
        if (key.isNullOrBlank()) return ""
        if (key == localUrl) return "本站"
        return friends.firstOrNull { it.server_url.trimEnd('/') == key }
            ?.server_name?.takeIf { it.isNotBlank() }
            ?: displayUrl(key)
    }
    fun filterPosts(list: List<HubPost>): List<HubPost> =
        sourceFilter?.let { f -> list.filter { it.sourceUrl.trimEnd('/') == f } } ?: list

    val visibleMerged = filterPosts(merged)
    val activeSourceName = sourceLabel(sourceFilter)
    val showInstanceNotice = !refreshing && error == null &&
        (friends.isEmpty() || missingFriends.isNotEmpty())
    val hubHeaderCount = (if (error != null) 1 else 0) +
        1 + // Hero Header
        1 + // 实例横条
        (if (showInstanceNotice) 1 else 0) +
        1 // 聚合时间线标题
    // 首次组合时把要恢复的位置固定下来：随后的自动滚动不能反过来污染这几个值
    val restoreKey = remember { ScrollMemory.hubKey }
    val restoreIndex = remember { ScrollMemory.hubIndex }
    val restoreOffset = remember { ScrollMemory.hubOffset }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = restoreIndex,
        initialFirstVisibleItemScrollOffset = restoreOffset
    )
    fun hubAnchor(): Triple<String?, Int, Int> {
        val anchor = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key is String }
        val index = anchor?.index ?: listState.firstVisibleItemIndex
        val offset = anchor?.let { (-it.offset).coerceAtLeast(0) }
            ?: listState.firstVisibleItemScrollOffset
        return Triple(anchor?.key as? String, index, offset)
    }
    fun saveHubPosition() {
        val (key, index, offset) = hubAnchor()
        ScrollMemory.hubKey = key
        ScrollMemory.hubIndex = index
        ScrollMemory.hubOffset = offset
    }
    /** 按当前列表结构把锚点 key 换成 item 索引；header 数量会随加载状态变化，不能只存索引 */
    fun hubIndexForKey(key: String?): Int {
        if (key == null) return -1
        var index = 0
        if (key == "hub_hero") return index
        index++
        if (error != null) {
            if (key == "hub_error") return index
            index++
        }
        if (key == "instances") return index
        index++
        if (showInstanceNotice) {
            if (key == "instance_notice") return index
            index++
        }
        if (key == "timeline_header") return index
        index++
        if (refreshing && merged.isEmpty()) {
            if (key == "hub_loading") return index
            index++
        } else if (visibleMerged.isEmpty() && error == null) {
            if (key == "hub_empty") return index
            index++
        }
        val postIndex = visibleMerged.indexOfFirst { hubPostKey(it) == key }
        if (postIndex >= 0) return index + postIndex
        index += visibleMerged.size
        if (loadingMore) {
            if (key == "hub_more_loading") return index
            index++
        } else if (loadMoreError != null) {
            if (key == "hub_more_error") return index
            index++
        }
        if (endReached && visibleMerged.isNotEmpty() && key == "hub_end") return index
        return -1
    }
    var hubScrollRestored by remember { mutableStateOf(false) }
    LaunchedEffect(merged.size, hubScrollRestored) {
        // 列表可能是先空后有数据：初始 index 在空列表上会被夹成 0，
        // 数据到位后按锚点 key 补一次恢复，避免 header 数量变化导致错位。
        if (!hubScrollRestored && merged.isNotEmpty()) {
            snapshotFlow { listState.layoutInfo.totalItemsCount }.first { it > 0 }
            val keyTarget = hubIndexForKey(restoreKey)
            val target = (if (keyTarget >= 0) keyTarget else restoreIndex)
                .coerceIn(0, (listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0))
            if (target > 0 || restoreOffset > 0) {
                listState.scrollToItem(target, restoreOffset)
            }
            hubScrollRestored = true
        }
    }
    LaunchedEffect(listState, merged.isNotEmpty(), hubScrollRestored) {
        // 恢复完成后再记录滚动位置；之前记录会把初始空列表的 0 覆盖掉待恢复的位置
        if (merged.isEmpty() || !hubScrollRestored) return@LaunchedEffect
        snapshotFlow { hubAnchor() }.collect { (key, index, offset) ->
            if (key != null) ScrollMemory.hubKey = key
            ScrollMemory.hubIndex = index
            ScrollMemory.hubOffset = offset
        }
    }
    val shouldLoadMore by remember {
        derivedStateOf {
            val last = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            last >= listState.layoutInfo.totalItemsCount - 3 &&
                merged.isNotEmpty() && !endReached && !refreshing && !loadingMore &&
                loadMoreError == null
        }
    }
    LaunchedEffect(shouldLoadMore) {
        // 不能在 LaunchedEffect 里直接 load：loadingMore 变化会让 shouldLoadMore 变 false，
        // 取消当前协程导致分页请求半途而废。放独立 scope 里执行。
        if (shouldLoadMore) scope.launch { load(false) }
    }

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    if (!configured) {
        Column(Modifier.fillMaxSize()) {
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
                        Modifier.padding(start = 6.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Link,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("友链", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
            Box(
                Modifier.fillMaxSize().padding(ContentPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                EmptyStateCard(
                    icon = Icons.Filled.Link,
                    title = "还没有连接实例",
                    hint = "连接后可在这里看到本站与友链实例的聚合动态",
                    actionText = "填写实例地址",
                    onAction = nav.openSetup
                )
            }
        }
        return
    }

    Box(Modifier.fillMaxSize()) {
        PullToRefreshBox(
            isRefreshing = refreshing,
            onRefresh = { scope.launch { load(true, force = true) } },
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
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = ContentPadding,
                    end = ContentPadding,
                    top = statusTop + 4.dp,
                    bottom = dockContentPadding()
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "hub_hero") {
                    HubHeroHeader(
                        countLabel = "$instanceCountLabel · ${merged.size} 条动态",
                        refreshing = refreshing,
                        onMonth = { showMonthPanel = true },
                        onRefresh = { scope.launch { load(true, force = true) } }
                    )
                }

                error?.let {
                    item(key = "hub_error") { ErrorCard(message = it, onRetry = { scope.launch { load(true, force = true) } }) }
                }

                // 实例横条：本站 + 友链；点卡片筛选下方时间线，外链图标打开站点
                item(key = "instances") {
                    Column(Modifier.fillMaxWidth().ech0Enter(index = 1, key = "hub_instances")) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, end = 4.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "实例",
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (missingFriends.isEmpty()) "本站 + ${friends.size} 个友链"
                                else "本站 + ${friends.size}/${totalInstances} 可达",
                                style = MaterialTheme.typography.labelSmallEmphasized,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                "点卡片筛选",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            item(key = "self") {
                                val s = self
                                InstanceTile(
                                    name = s?.server_name?.takeIf { it.isNotBlank() } ?: "我的 Ech0",
                                    host = hostOf(Ech0Api.base()).ifBlank { displayUrl(localUrl) },
                                    count = s?.total_echos ?: 0L,
                                    logoUrl = s?.logo?.let { Ech0Api.resolveUrl(it) },
                                    selected = sourceFilter == localUrl,
                                    isSelf = true,
                                    onClick = {
                                        sourceFilter = if (sourceFilter == localUrl) null else localUrl
                                    }
                                )
                            }
                            items(friends, key = { it.server_url }) { friend ->
                                val key = friend.server_url.trimEnd('/')
                                InstanceTile(
                                    name = friend.server_name,
                                    host = hostOf(friend.server_url).ifBlank { displayUrl(key) },
                                    count = friend.total_echos,
                                    logoUrl = friend.logo?.let { Ech0Api.resolveUrl(it) },
                                    selected = sourceFilter == key,
                                    isSelf = false,
                                    onClick = {
                                        sourceFilter = if (sourceFilter == key) null else key
                                    },
                                    onOpenSite = {
                                        runCatching { uriHandler.openUri(friend.server_url) }
                                    }
                                )
                            }
                        }
                    }
                }

                if (showInstanceNotice) {
                    item(key = "instance_notice") {
                        if (friends.isEmpty()) {
                            if (knownFriends.isNotEmpty()) {
                                UnreachableFriendsCard(
                                    missingFriends = missingFriends,
                                    fromServerConfig = missingFromServerConfig,
                                    onRetry = { scope.launch { load(true, force = true) } },
                                    onOpen = { url -> runCatching { uriHandler.openUri(url) } }
                                )
                            } else {
                                Card(
                                    shape = MaterialTheme.shapes.largeIncreased,
                                    colors = ech0CardColors(),
                                    border = ech0CardBorder()
                                ) {
                                    Text(
                                        "还没有友链实例。在 Ech0 Web 端「管理面板 → 扩展」里添加其他 Ech0 站点后，这里会聚合它们的时间线。",
                                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.fillMaxWidth().padding(14.dp)
                                    )
                                }
                            }
                        } else {
                            Card(
                                shape = MaterialTheme.shapes.largeIncreased,
                                colors = ech0CardColors(),
                                border = ech0CardBorder()
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            "${missingFriends.size} 个实例这次没有返回",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            missingFriends.joinToString("、") { friend ->
                                                displayUrl(friend.server_url).ifBlank { friend.server_name }
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    TextButton(onClick = { scope.launch { load(true, force = true) } }) {
                                        Text("重试")
                                    }
                                }
                            }
                        }
                    }
                }

                // 聚合时间线标题 + 当前来源筛选
                item(key = "timeline_header") {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .ech0Enter(index = 2, key = "hub_timeline_header")
                            .padding(start = 4.dp, end = 4.dp, top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "聚合时间线",
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(8.dp))
                        Ech0AnimatedText(
                            text = if (sourceFilter == null) "${visibleMerged.size} 条"
                            else "只看 $activeSourceName · ${visibleMerged.size} 条",
                            style = MaterialTheme.typography.labelSmallEmphasized,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                        if (sourceFilter != null) {
                            TextButton(
                                onClick = { sourceFilter = null },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                    horizontal = 8.dp,
                                    vertical = 0.dp
                                )
                            ) {
                                Text("查看全部", style = MaterialTheme.typography.labelSmallEmphasized)
                            }
                        }
                    }
                }
                if (refreshing && merged.isEmpty()) {
                    item(key = "hub_loading") {
                        Row(
                            Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Ech0Loading(size = 20.dp, contained = true)
                            Text(
                                "聚合中…",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else if (visibleMerged.isEmpty() && error == null) {
                    item(key = "hub_empty") {
                        Card(
                            shape = MaterialTheme.shapes.largeIncreased,
                            colors = ech0CardColors(),
                            border = ech0CardBorder()
                        ) {
                            Column(Modifier.fillMaxWidth().padding(14.dp)) {
                                Text(
                                    if (sourceFilter != null) {
                                        "「$activeSourceName」还没有加载到说说；下拉刷新或查看全部来源"
                                    } else {
                                        "暂无内容"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (sourceFilter != null) {
                                    Spacer(Modifier.height(2.dp))
                                    TextButton(
                                        onClick = { sourceFilter = null },
                                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                            horizontal = 0.dp,
                                            vertical = 0.dp
                                        )
                                    ) {
                                        Text("查看全部", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
                items(visibleMerged, key = { hubPostKey(it) }) { post ->
                    val base = Ech0Api.base().trimEnd('/')
                    val isLocal = post.sourceUrl.trimEnd('/') == base ||
                        (post.sourceUrl.isBlank() && post.source == self?.server_name)
                    val postLogo = if (isLocal) {
                        self?.logo
                    } else {
                        friends.firstOrNull {
                            it.server_url.trimEnd('/') == post.sourceUrl.trimEnd('/')
                        }?.logo
                    }
                    val openPost: () -> Unit = {
                        saveHubPosition()
                        if (isLocal) {
                            nav.openDetail(post.echo.id)
                        } else if (post.sourceUrl.isNotBlank()) {
                            nav.openRemoteDetail(post.sourceUrl, post.echo.id)
                        }
                    }
                    val openComments: () -> Unit = {
                        if (isLocal) {
                            saveHubPosition()
                            CommentFocusBus.request("local:${post.echo.id}")
                            nav.openDetail(post.echo.id)
                        } else if (post.sourceUrl.isNotBlank()) {
                            saveHubPosition()
                            CommentFocusBus.request(
                                "remote:${post.sourceUrl.trimEnd('/')}:${post.echo.id}"
                            )
                            nav.openRemoteDetail(post.sourceUrl, post.echo.id)
                        } else {
                            openPost()
                        }
                    }
                    val mediaBase = post.sourceUrl.ifBlank { base }
                    val postLogoUrl = postLogo?.let {
                        Ech0Api.resolveUrlWithBase(mediaBase, it)
                    }
                    HubPostCard(
                        post = post,
                        base = base,
                        isLocal = isLocal,
                        postLogoUrl = postLogoUrl,
                        onOpen = openPost,
                        onComment = openComments
                    )
                }
                if (loadingMore) {
                    item(key = "hub_more_loading") {
                        Box(
                            Modifier.fillMaxWidth().padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Ech0Loading(size = 28.dp)
                        }
                    }
                } else if (loadMoreError != null) {
                    item(key = "hub_more_error") {
                        ErrorCard(
                            message = loadMoreError!!,
                            onRetry = { scope.launch { load(false) } }
                        )
                    }
                }
                if (endReached && visibleMerged.isNotEmpty()) {
                    item(key = "hub_end") {
                        Box(
                            Modifier.fillMaxWidth().padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                if (sourceFilter == null) "— 到底了 · 共 ${visibleMerged.size} 条 —"
                                else "— 只看 $activeSourceName · 共 ${visibleMerged.size} 条 —",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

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
            HubCompactTopBar(
                scrimBrush = compactBarScrimBrush(
                    storeState.backgroundStyle,
                    storeState.backgroundImage
                ),
                refreshing = refreshing,
                onMonth = { showMonthPanel = true },
                onRefresh = { scope.launch { load(true, force = true) } }
            )
        }
    }

    val hubVisibleMonth = visibleMerged.getOrNull(
        (listState.firstVisibleItemIndex - hubHeaderCount).coerceAtLeast(0)
    )?.let { monthOf(it.echo.created_at) }

    if (showMonthPanel) {
        MonthSidePanel(
            months = monthsOf(visibleMerged.map { it.echo.created_at }),
            selected = hubVisibleMonth,
            onPick = { month ->
                showMonthPanel = false
                scope.launch {
                    var filtered = filterPosts(merged.toList())
                    var index = filtered.indexOfFirst { monthOf(it.echo.created_at) == month }
                    var attempts = 0
                    while (index < 0 && !endReached && loadMoreError == null && attempts < 12) {
                        val before = merged.size
                        load(false)
                        attempts++
                        filtered = filterPosts(merged.toList())
                        index = filtered.indexOfFirst { monthOf(it.echo.created_at) == month }
                        if (merged.size == before && endReached) break
                    }
                    if (index < 0) {
                        AppMessages.show("这个月份没有内容，或还没有加载到")
                        return@launch
                    }
                    val max = (listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)
                    val target = (hubHeaderCount + index).coerceIn(0, max)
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
