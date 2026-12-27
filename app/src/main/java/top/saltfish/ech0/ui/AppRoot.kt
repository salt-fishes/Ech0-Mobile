@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class, ExperimentalSharedTransitionApi::class)

package top.saltfish.ech0.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import top.saltfish.ech0.MainActivity
import top.saltfish.ech0.SharePayload
import top.saltfish.ech0.BuildConfig
import top.saltfish.ech0.data.AppRelease
import top.saltfish.ech0.data.DefaultGitHubRepo
import top.saltfish.ech0.data.Ech0Api
import top.saltfish.ech0.data.Ech0Store
import top.saltfish.ech0.data.canPublishEcho
import top.saltfish.ech0.data.isLoggedIn
import top.saltfish.ech0.data.serverCapsForVersion
import top.saltfish.ech0.data.Tag
import top.saltfish.ech0.data.UpdateChecker
import top.saltfish.ech0.data.isCancellationLike
import top.saltfish.ech0.data.repo.ContentBus
import top.saltfish.ech0.data.repo.SiteStore
import top.saltfish.ech0.ui.common.AppBackground
import top.saltfish.ech0.ui.common.AppMessages
import top.saltfish.ech0.ui.common.ContentPadding
import top.saltfish.ech0.ui.common.Ech0Dialog
import top.saltfish.ech0.ui.common.Ech0Theme
import top.saltfish.ech0.ui.common.ExportImageHost
import top.saltfish.ech0.ui.common.ech0CardBorder
import top.saltfish.ech0.ui.common.ech0CardColors
import top.saltfish.ech0.ui.common.ImageViewerHost
import top.saltfish.ech0.ui.common.LaunchSession
import top.saltfish.ech0.ui.common.LocalReduceMotion
import top.saltfish.ech0.ui.common.LocalSharedTransitionScope
import top.saltfish.ech0.ui.common.LocalSharedVisibilityScope
import top.saltfish.ech0.ui.common.M3Easing
import top.saltfish.ech0.ui.common.PublishProgress
import top.saltfish.ech0.ui.common.PublishProgressState
import top.saltfish.ech0.ui.common.WebScreen
import top.saltfish.ech0.data.userMessage
import top.saltfish.ech0.ui.events.ComposerBus
import top.saltfish.ech0.ui.composer.ComposerSheet
import top.saltfish.ech0.ui.detail.DetailScreen
import top.saltfish.ech0.ui.events.TimelineTagBus
import top.saltfish.ech0.ui.discover.DiscoverScreen
import top.saltfish.ech0.ui.hub.HubScreen
import top.saltfish.ech0.ui.me.AppReleaseSheet
import top.saltfish.ech0.ui.me.MeScreen
import top.saltfish.ech0.ui.setup.SetupScreen
import top.saltfish.ech0.ui.timeline.TimelineScreen

@Composable
fun Ech0AppRoot(sharedInitial: SharePayload, composeRequest: Int = 0) {
    val state by Ech0Store.stateFlow.collectAsState(initial = Ech0Store.current)
    // DataStore 首次发射前 baseUrl 还是空值，不能据此弹连接引导
    var storeLoaded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        Ech0Store.stateFlow.first()
        storeLoaded = true
    }
    val systemDark = isSystemInDarkTheme()
    val dark = when (state.themeMode) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }

    Ech0Theme(
        darkTheme = dark,
        dynamicColor = state.dynamicColor,
        accentSeed = state.accentSeed,
        textScale = state.textScale,
        lineHeightScale = state.lineHeightScale,
        amoledBlack = dark && state.amoledBlack,
        highContrast = state.highContrast,
        reduceMotion = state.reduceMotion
    ) {
        AppBackground(
            style = state.backgroundStyle,
            imagePath = state.backgroundImage,
            blur = state.backgroundBlur,
            dim = state.backgroundDim
        ) {
            val snackbarHost = remember { SnackbarHostState() }
            val appScope = rememberCoroutineScope()
            val publishState by PublishProgress.state.collectAsState()
            LaunchedEffect(publishState.finished) {
                if (publishState.finished) {
                    kotlinx.coroutines.delay(2600)
                    PublishProgress.dismiss()
                }
            }
            LaunchedEffect(Unit) { AppMessages.attach(snackbarHost, appScope) }
            SystemBarsEffect(dark, state.statusBarIconMode)
            var showSplash by remember { mutableStateOf(!LaunchSession.splashShown) }
            var launchRelease by remember { mutableStateOf<AppRelease?>(null) }
            LaunchedEffect(Unit) {
                if (showSplash) {
                    kotlinx.coroutines.delay(850)
                    LaunchSession.splashShown = true
                    showSplash = false
                }
            }
            // 启动静默检查 GitHub Release；失败不打扰用户，按设置间隔自动检查
            LaunchedEffect(state.autoCheckAppUpdate, state.updateCheckIntervalHours) {
                if (!state.autoCheckAppUpdate) return@LaunchedEffect
                val hours = state.updateCheckIntervalHours
                if (hours <= 0) return@LaunchedEffect
                kotlinx.coroutines.delay(1000)
                if (!Ech0Store.shouldCheckAppUpdate(hours * 60L * 60L * 1000L)) {
                    return@LaunchedEffect
                }
                UpdateChecker.check(DefaultGitHubRepo)
                    .onSuccess { release -> launchRelease = release }
                Ech0Store.markAppUpdateChecked()
            }
            Surface(
                Modifier.fillMaxSize(),
                color = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onBackground
            ) {
            // 整页 Box：Snackbar 放在 AnimatedContent 之后，覆盖页打开时也能看见
            SharedTransitionLayout {
                val sharedScope = this
                CompositionLocalProvider(LocalSharedTransitionScope provides sharedScope) {
            Box(Modifier.fillMaxSize()) {
            var tab by rememberSaveable { mutableIntStateOf(0) }
            var overlay by remember { mutableStateOf<Overlay?>(null) }
            var webReturnOverlay by remember { mutableStateOf<Overlay?>(null) }
            var zenDetailReturn by remember { mutableStateOf(false) }
            var composerSeed by remember { mutableStateOf(0) }
            var composerOpen by remember { mutableStateOf(false) }
            var composerEditing by remember { mutableStateOf(false) }
            var setupShownThisSession by remember { mutableStateOf(false) }
            var pendingShare by remember { mutableStateOf(SharePayload()) }
            var showLoginPrompt by remember { mutableStateOf(false) }
            var pendingComposeAfterLogin by remember { mutableStateOf(false) }
            var handledComposeRequest by remember { mutableIntStateOf(0) }

            // 预取站点名称 / logo（失败静默回落缓存与应用图标）；用户信息在 Ech0App 启动时同步一次
            LaunchedEffect(state.baseUrl) {
                Branding.logoUrl = null
                if (state.baseUrl.isNotBlank()) {
                    // 刷新服务端版本，确保协议/权限自动适配到当前实例
                    runCatching { SiteStore.hello() }
                    runCatching {
                        val settings = SiteStore.settings()
                        Ech0Store.setServerName(settings.site_title.ifBlank { settings.server_name })
                    }
                    runCatching {
                        val self = SiteStore.self()
                        Branding.logoUrl = self.logo?.takeIf { it.isNotBlank() }
                            ?.let { Ech0Api.resolveUrl(it) }
                    }
                }
            }

            // 首启：未配置实例 → 连接引导（可跳过）；等 DataStore 首帧再判断
            LaunchedEffect(storeLoaded, state.baseUrl) {
                if (storeLoaded && state.baseUrl.isBlank() && !setupShownThisSession) {
                    overlay = Overlay.Setup
                    setupShownThisSession = true
                }
            }

            LaunchedEffect(sharedInitial) {
                if (sharedInitial.text.isNotBlank() || sharedInitial.images.isNotEmpty()) {
                    pendingShare = sharedInitial
                    composerEditing = false
                    composerOpen = true
                    composerSeed++
                    MainActivity.composerRequest.value = SharePayload()
                    kotlinx.coroutines.delay(1200)
                    pendingShare = SharePayload()
                }
            }

            // 桌面快捷方式「写一条」：只消费一次；未配置/未登录先走对应引导
            LaunchedEffect(composeRequest, storeLoaded) {
                if (!storeLoaded || composeRequest <= handledComposeRequest) return@LaunchedEffect
                handledComposeRequest = composeRequest
                when {
                    state.baseUrl.isBlank() -> {
                        setupShownThisSession = true
                        overlay = Overlay.Setup
                    }
                    !canPublishEcho(state) -> {
                        pendingComposeAfterLogin = true
                        showLoginPrompt = true
                    }
                    !composerOpen -> {
                        composerEditing = false
                        composerSeed++
                        composerOpen = true
                    }
                }
            }

            val nav = remember {
                AppNav(
                    openDetail = {
                        zenDetailReturn = false
                        overlay = Overlay.Detail(it)
                    },
                    openRemoteDetail = { sourceUrl, echoId ->
                        zenDetailReturn = false
                        overlay = Overlay.RemoteDetail(sourceUrl, echoId)
                    },
                    openLogin = { overlay = Overlay.Login },
                    openSetup = { overlay = Overlay.Setup },
                    openSettings = { overlay = Overlay.Settings },
                    openAccountSettings = { overlay = Overlay.AccountSettings },
                    openZen = { overlay = Overlay.Zen },
                    openAbout = { overlay = Overlay.About },
                    openDrafts = { overlay = Overlay.Drafts },
                    openQueue = { overlay = Overlay.Queue },
                    openTag = { tag ->
                        TimelineTagBus.pending = tag
                        tab = 0
                    },
                    openComposer = {
                        val currentState = Ech0Store.current
                        when {
                            currentState.baseUrl.isBlank() -> overlay = Overlay.Setup
                            !canPublishEcho(currentState) -> {
                                pendingComposeAfterLogin = true
                                showLoginPrompt = true
                            }
                            else -> {
                                composerEditing = false
                                composerSeed++
                                composerOpen = true
                            }
                        }
                    }
                )
            }

            // 链接打开方式：应用内浏览器 / 系统浏览器
            val uriContext = LocalContext.current
            val appUriHandler = remember {
                object : UriHandler {
                    override fun openUri(uri: String) {
                        val parsed = runCatching { Uri.parse(uri) }.getOrNull()
                            ?: return
                        val scheme = parsed.scheme?.lowercase()
                        if (scheme == "http" || scheme == "https") {
                            if (Ech0Store.current.linkOpenMode == "inApp") {
                                webReturnOverlay = overlay
                                overlay = Overlay.Web(uri)
                            } else {
                                runCatching {
                                    uriContext.startActivity(Intent(Intent.ACTION_VIEW, parsed))
                                }
                            }
                        } else {
                            runCatching {
                                uriContext.startActivity(Intent(Intent.ACTION_VIEW, parsed))
                            }
                        }
                    }
                }
            }

            CompositionLocalProvider(LocalUriHandler provides appUriHandler) {
            // 系统返回：先关抽屉/覆盖页；非首页 Tab 先回首页；首页再返回才退出
            BackHandler(enabled = overlay != null || composerOpen || tab != 0) {
                when {
                    composerOpen -> {
                        composerOpen = false
                        composerEditing = false
                        ComposerBus.editEcho = null
                    }
                    overlay == null && tab != 0 -> {
                        tab = 0
                    }
                    else -> {
                        when {
                            overlay is Overlay.Web -> {
                                overlay = webReturnOverlay
                                webReturnOverlay = null
                            }
                            (overlay is Overlay.Detail || overlay is Overlay.RemoteDetail) && zenDetailReturn -> {
                                zenDetailReturn = false
                                overlay = Overlay.Zen
                            }
                            else -> overlay = null
                        }
                    }
                }
            }

            // 覆盖页导航：M3 shared-axis X（前进从右侧滑入 · 返回滑出右侧，强调型缓动）
            val reduceMotion = state.reduceMotion
            AnimatedContent(
                targetState = overlay,
                transitionSpec = {
                    if (reduceMotion) {
                        fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                    } else {
                        val detailLike = targetState is Overlay.Detail ||
                            targetState is Overlay.RemoteDetail ||
                            initialState is Overlay.Detail ||
                            initialState is Overlay.RemoteDetail
                        if (detailLike) {
                            // 详情：共享元素负责卡片/封面，其余内容淡入淡出
                            fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                        } else {
                            val forward = targetState != null
                            val enter = slideInHorizontally(
                                tween(300, easing = M3Easing.EmphasizedDecelerate)
                            ) { if (forward) it else -it / 4 } + fadeIn(tween(90))
                            val exit = slideOutHorizontally(
                                tween(200, easing = M3Easing.EmphasizedAccelerate)
                            ) { if (forward) -it / 4 else it } + fadeOut(tween(90))
                            enter togetherWith exit
                        }
                    }
                },
                label = "overlay"
            ) { currentOverlay ->
                val visibilityScope = this
                CompositionLocalProvider(LocalSharedVisibilityScope provides visibilityScope) {
                when (val o = currentOverlay) {
                null -> {
                    Box(Modifier.fillMaxSize()) {
                        // M3 fade-through：旧内容快速淡出，新内容延迟淡入并轻微放大
                        AnimatedContent(
                            targetState = tab,
                            transitionSpec = {
                                if (reduceMotion) {
                                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                                } else {
                                    (fadeIn(tween(210, delayMillis = 90)) +
                                        androidx.compose.animation.scaleIn(
                                            initialScale = 0.94f,
                                            animationSpec = tween(210, delayMillis = 90)
                                        ))
                                        .togetherWith(fadeOut(tween(90)))
                                }
                            },
                            label = "tab"
                        ) { currentTab ->
                            when (currentTab) {
                                0 -> TimelineScreen(nav)
                                1 -> DiscoverScreen(nav)
                                2 -> HubScreen(nav)
                                else -> MeScreen(nav)
                            }
                        }
                        // 底部渐隐：范围更大，白色底只出现在最下方
                        Box(
                            Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(
                                    Brush.verticalGradient(
                                        0f to Color.Transparent,
                                        0.55f to MaterialTheme.colorScheme.surface.copy(alpha = 0.35f),
                                        0.82f to MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                        1f to MaterialTheme.colorScheme.surface
                                    )
                                )
                        )
                        // 悬浮 dock（QQ空间式）：四角 tab + 中央发布钮
                        FloatingDock(
                            selectedTab = tab,
                            onSelect = { tab = it },
                            onPublish = {
                                val currentState = Ech0Store.current
                                when {
                                    currentState.baseUrl.isBlank() -> overlay = Overlay.Setup
                                    !canPublishEcho(currentState) -> {
                                        pendingComposeAfterLogin = true
                                        showLoginPrompt = true
                                    }
                                    else -> {
                                        composerSeed++
                                        composerOpen = true
                                    }
                                }
                            },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
                is Overlay.Detail -> DetailScreen(
                    echoId = o.echoId,
                    onClose = {
                        if (zenDetailReturn) {
                            zenDetailReturn = false
                            overlay = Overlay.Zen
                        } else {
                            overlay = null
                        }
                    },
                    onEdit = { echo ->
                        ComposerBus.editEcho = echo
                        composerEditing = true
                        composerSeed++
                        composerOpen = true
                    }
                )
                is Overlay.RemoteDetail -> top.saltfish.ech0.ui.detail.RemoteDetailScreen(
                    sourceUrl = o.sourceUrl,
                    echoId = o.echoId,
                    onClose = { overlay = null }
                )
                Overlay.Login -> top.saltfish.ech0.ui.me.LoginScreen(
                    onClose = {
                        overlay = null
                        pendingComposeAfterLogin = false
                    },
                    onLoggedIn = {
                        if (pendingComposeAfterLogin) {
                            pendingComposeAfterLogin = false
                            composerEditing = false
                            composerSeed++
                            composerOpen = true
                        }
                    }
                )
                Overlay.Setup -> SetupScreen(
                    onClose = { overlay = null },
                    onConnected = { overlay = null }
                )
                Overlay.Settings -> top.saltfish.ech0.ui.me.SettingsScreen(
                    onClose = { overlay = null },
                    onOpenLogin = { overlay = Overlay.Login }
                )
                Overlay.AccountSettings -> top.saltfish.ech0.ui.me.SettingsScreen(
                    onClose = { overlay = null },
                    initialAccount = true,
                    onOpenLogin = { overlay = Overlay.Login }
                )
                Overlay.Zen -> top.saltfish.ech0.ui.discover.ZenScreen(
                    onClose = {
                        zenDetailReturn = false
                        overlay = null
                    },
                    onOpenDetail = { echoId ->
                        zenDetailReturn = true
                        overlay = Overlay.Detail(echoId)
                    }
                )
                Overlay.About -> top.saltfish.ech0.ui.me.AboutScreen(
                    onClose = { overlay = null }
                )
                Overlay.Drafts -> top.saltfish.ech0.ui.me.DraftsScreen(
                    onClose = { overlay = null },
                    onEdit = { draft ->
                        ComposerBus.restoreDraft = draft
                        overlay = null
                        composerEditing = false
                        composerSeed++
                        composerOpen = true
                    }
                )
                Overlay.Queue -> top.saltfish.ech0.ui.me.QueueScreen(
                    onClose = { overlay = null }
                )
                is Overlay.Web -> WebScreen(o.url) {
                    overlay = webReturnOverlay
                    webReturnOverlay = null
                }
                }
                }
            }

            SnackbarHost(
                hostState = snackbarHost,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 112.dp)
            )

            // 写说说抽屉（默认形态，可拖全屏）：入场 = 弹簧上滑 + 淡入
            AnimatedVisibility(
                visible = composerOpen,
                enter = if (reduceMotion) fadeIn(tween(0)) else fadeIn(tween(150)) + slideInVertically(
                    animationSpec = MaterialTheme.motionScheme.slowSpatialSpec()
                ) { it / 5 },
                exit = fadeOut(tween(if (reduceMotion) 0 else 140))
            ) {
                // 发布时保持编辑器组合（上传协程不能因退出组合被取消），
                // 但视觉上隐藏且缩到 0 尺寸，避免透明层拦截下方页面的触摸。
                Box(
                    if (publishState.running) {
                        Modifier
                            .alpha(0f)
                            .clearAndSetSemantics { }
                            .layout { measurable, _ ->
                                val placeable = measurable.measure(Constraints.fixed(0, 0))
                                layout(0, 0) { placeable.place(0, 0) }
                            }
                    } else {
                        Modifier
                    }
                ) {
                    ComposerSheet(
                        seed = composerSeed,
                        shared = pendingShare,
                        onClose = {
                            composerOpen = false
                            composerEditing = false
                            ComposerBus.editEcho = null
                        },
                        onPublished = {
                            composerOpen = false
                            ContentBus.notifyPublished()
                            if (composerEditing) {
                                composerEditing = false
                                overlay = if (zenDetailReturn) Overlay.Zen else null
                            } else {
                                // 新发布：回到首页并滚到顶部，直接看到刚发的说说
                                tab = 0
                                ContentBus.requestFeedScrollTop()
                            }
                        }
                    )
                }
            }

            PublishProgressBanner(
                state = publishState,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .zIndex(20f)
            )

            ImageViewerHost()
            ExportImageHost()

            // 未登录 / 无发布权限点发布：弹窗引导（文案按服务端版本与角色区分）
            if (showLoginPrompt) {
                val currentState = Ech0Store.current
                val caps = serverCapsForVersion(currentState.serverVersion)
                val legacyNonAdmin = !caps.memberPublish && isLoggedIn(currentState) && !currentState.isAdmin
                val dismissLoginPrompt = {
                    showLoginPrompt = false
                    pendingComposeAfterLogin = false
                }
                Ech0Dialog(
                    onDismissRequest = dismissLoginPrompt,
                    icon = Icons.Filled.Lock,
                    title = if (legacyNonAdmin) "需要管理员账号" else "登录后发布",
                    text = when {
                        legacyNonAdmin -> "当前实例仅管理员可发布，请切换管理员账号"
                        caps.memberPublish -> "登录 Ech0 账号后即可发布说说"
                        else -> "登录管理员账号后即可发表说说"
                    },
                    confirmText = if (legacyNonAdmin) "切换账号" else "去登录",
                    onConfirm = {
                        showLoginPrompt = false
                        pendingComposeAfterLogin = true
                        overlay = Overlay.Login
                    },
                    dismissText = "取消",
                    onDismiss = dismissLoginPrompt
                )
            }
                }
            }
            }
            }
            }
            AnimatedVisibility(
                visible = showSplash,
                enter = fadeIn(tween(180)) + scaleIn(
                    initialScale = 0.94f,
                    animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
                ),
                exit = fadeOut(tween(220))
            ) {
                LaunchSplash()
            }
            launchRelease?.let { release ->
                AppReleaseSheet(
                    release = release,
                    currentVersion = BuildConfig.VERSION_NAME,
                    onDismiss = { launchRelease = null }
                )
            }
        }
    }
}
