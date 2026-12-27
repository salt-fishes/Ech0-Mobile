@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)

package top.saltfish.ech0.ui.me

import android.net.Uri
import android.os.Build
import android.os.StatFs
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.imageLoader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.saltfish.ech0.BuildConfig
import top.saltfish.ech0.data.ApiException
import top.saltfish.ech0.data.AppRelease
import top.saltfish.ech0.data.DefaultGitHubRepo
import top.saltfish.ech0.data.DiskCache
import top.saltfish.ech0.data.Ech0Api
import top.saltfish.ech0.data.Ech0Store
import top.saltfish.ech0.data.ImageBedConfig
import top.saltfish.ech0.data.ImageBedClient
import top.saltfish.ech0.data.ImageBedPreset
import top.saltfish.ech0.data.withPresetDefaults
import top.saltfish.ech0.data.SavedInstance
import top.saltfish.ech0.data.localServerCaps
import top.saltfish.ech0.data.roleLabel
import top.saltfish.ech0.data.net.DiagResult
import top.saltfish.ech0.data.net.hostOf
import top.saltfish.ech0.data.net.NetworkDiagnostics
import top.saltfish.ech0.data.net.RequestDiagnostics
import top.saltfish.ech0.data.net.RequestRecord
import top.saltfish.ech0.data.repo.SiteStore
import top.saltfish.ech0.data.UpdateChecker
import top.saltfish.ech0.publish.PendingFileDeletions
import top.saltfish.ech0.publish.PublishBus
import top.saltfish.ech0.publish.PublishStore
import top.saltfish.ech0.ui.AppNav
import androidx.compose.foundation.interaction.MutableInteractionSource
import top.saltfish.ech0.ui.common.Avatar
import top.saltfish.ech0.ui.common.ConfirmDialog
import top.saltfish.ech0.ui.common.ContentPadding
import top.saltfish.ech0.ui.common.Ech0ChoiceGroup
import top.saltfish.ech0.ui.common.Ech0ButtonGroup
import top.saltfish.ech0.ui.common.Ech0Dialog
import top.saltfish.ech0.ui.common.Ech0Loading
import top.saltfish.ech0.ui.common.Ech0ShapeBadge
import top.saltfish.ech0.ui.common.Ech0Slider
import top.saltfish.ech0.ui.common.Ech0TopPill
import top.saltfish.ech0.ui.common.EmptyStateCard
import top.saltfish.ech0.ui.common.LocalReduceMotion
import top.saltfish.ech0.ui.common.M3Easing
import top.saltfish.ech0.ui.common.OverlayTopBar
import top.saltfish.ech0.ui.common.ProfileAvatar
import top.saltfish.ech0.ui.common.SettingsListRow
import top.saltfish.ech0.ui.common.ech0CardBorder
import top.saltfish.ech0.ui.common.ech0CardColors
import top.saltfish.ech0.ui.common.ech0InsetColor
import top.saltfish.ech0.ui.common.ech0Enter
import top.saltfish.ech0.ui.common.ech0PressScale
import top.saltfish.ech0.ui.common.appBackgroundBrush
import top.saltfish.ech0.ui.common.dockContentPadding
import top.saltfish.ech0.ui.common.formatDateTime
import top.saltfish.ech0.data.isCancellationLike
import top.saltfish.ech0.data.rethrowCancellationLike
import top.saltfish.ech0.data.userMessage
import top.saltfish.ech0.work.PublishScheduler
import org.json.JSONObject
import java.io.File
import java.net.URI
import java.util.Locale
import kotlin.math.roundToInt

internal fun schemeOf(url: String): String = runCatching { URI(url).scheme ?: "" }.getOrDefault("")

// ---------- 设置 ----------

@OptIn(coil.annotation.ExperimentalCoilApi::class)
@Composable
fun SettingsScreen(
    onClose: () -> Unit,
    initialAccount: Boolean = false,
    onOpenLogin: (() -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    val state = Ech0Store.current
    var baseUrl by remember { mutableStateOf(state.baseUrl) }
    var themeMode by remember { mutableStateOf(state.themeMode) }
    var dynamicColor by remember { mutableStateOf(state.dynamicColor) }
    var accentSeed by remember { mutableStateOf(state.accentSeed) }
    var backgroundStyle by remember { mutableStateOf(state.backgroundStyle) }
    var backgroundImage by remember { mutableStateOf(state.backgroundImage) }
    var backgroundBlur by remember { mutableStateOf(state.backgroundBlur) }
    var cropUri by remember { mutableStateOf<Uri?>(null) }
    var lowDataMode by remember { mutableStateOf(state.lowDataMode) }
    var promptSaveDraft by remember { mutableStateOf(state.promptSaveDraft) }
    var commentUseDefault by remember { mutableStateOf(state.commentUseDefault) }
    var commentNickname by remember {
        mutableStateOf(state.commentNickname.ifBlank { state.username })
    }
    var commentEmail by remember { mutableStateOf(state.commentEmail) }
    var commentWebsite by remember { mutableStateOf(state.commentWebsite) }
    var message by remember { mutableStateOf<String?>(null) }
    var version by remember { mutableStateOf<String?>(null) }
    var textScale by remember { mutableStateOf(state.textScale) }
    var netChecking by remember { mutableStateOf(false) }
    var netOk by remember { mutableStateOf<Boolean?>(null) }
    var netStatus by remember { mutableStateOf<String?>(null) }
    var storage by remember { mutableStateOf<StorageStats?>(null) }
    var storageBusy by remember { mutableStateOf(false) }
    var settingsQuery by remember { mutableStateOf("") }
    var selectedGroup by remember {
        mutableStateOf(if (initialAccount) SettingsGroup.ACCOUNT else null)
    }
    var groupScrolled by remember { mutableStateOf(false) }
    var showCustomAccent by remember { mutableStateOf(false) }
    val homeScroll = rememberScrollState()
    var autoCheckUpdate by remember { mutableStateOf(state.autoCheckAppUpdate) }
    var imageQuality by remember { mutableIntStateOf(state.defaultImageQuality) }
    var imageQualityMode by remember { mutableStateOf(state.defaultImageQualityMode) }
    var customImageQuality by remember {
        mutableIntStateOf(
            if (state.defaultImageQualityMode == "custom") state.defaultImageQuality else 60
        )
    }
    var imageFormat by remember { mutableStateOf(state.defaultImageFormat) }
    var pendingBaseUrl by remember { mutableStateOf<String?>(null) }
    var probeSiteName by remember { mutableStateOf<String?>(null) }
    var backgroundDim by remember { mutableFloatStateOf(state.backgroundDim) }
    var savedInstances by remember { mutableStateOf<List<SavedInstance>>(emptyList()) }
    var instancesRevision by remember { mutableIntStateOf(0) }
    var showNetDiagnostics by remember { mutableStateOf(false) }
    var netDiagResults by remember { mutableStateOf<List<DiagResult>>(emptyList()) }
    var netDiagRunning by remember { mutableStateOf(false) }
    var showRequestDiagnostics by remember { mutableStateOf(false) }
    var requestRecords by remember { mutableStateOf<List<RequestRecord>>(emptyList()) }
    var updateChecking by remember { mutableStateOf(false) }
    var updateRelease by remember { mutableStateOf<AppRelease?>(null) }
    var uaInput by remember { mutableStateOf(state.customUserAgent) }
    var proxyInput by remember { mutableStateOf(state.proxyUrl) }
    var imageBedConfig by remember { mutableStateOf(state.imageBed) }
    var imageBedTokenInput by remember { mutableStateOf("") }
    var defaultTagsInput by remember { mutableStateOf(state.defaultTags.joinToString("，")) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var settingsRevision by remember { mutableIntStateOf(0) }
    val uriHandler = LocalUriHandler.current
    val context = LocalContext.current

    suspend fun loadStorage(): StorageStats = withContext(Dispatchers.IO) {
        val pageDir = File(context.filesDir, "cache")
        val draftDir = File(context.filesDir, "draft_images")
        val imageDir = File(context.cacheDir, "image_cache")
        val pageBytes = dirSize(pageDir)
        val draftBytes = dirSize(draftDir)
        // 临时文件 = cacheDir 下除图片缓存之外的内容
        val tempBytes = context.cacheDir.listFiles()
            ?.filter { it.name != "image_cache" }
            ?.sumOf { dirSize(it) } ?: 0L
        // 应用数据不重复计算页面缓存和草稿暂存
        val appBytes = (dirSize(context.filesDir) - pageBytes - draftBytes).coerceAtLeast(0L)
        val stat = runCatching { StatFs(context.filesDir.absolutePath) }.getOrNull()
        StorageStats(
            pageBytes = pageBytes,
            imageBytes = dirSize(imageDir),
            tempBytes = tempBytes,
            draftBytes = draftBytes,
            appBytes = appBytes,
            freeBytes = stat?.availableBytes ?: 0L,
            totalBytes = stat?.totalBytes ?: 0L,
            lastRefreshAt = DiskCache.latestSavedAt(context)
        )
    }

    LaunchedEffect(Unit) {
        runCatching { version = SiteStore.hello().version }
        storage = loadStorage()
    }

    LaunchedEffect(state.autoCheckAppUpdate) {
        autoCheckUpdate = state.autoCheckAppUpdate
    }

    // 导入 / 重置 / 外部修改后，把本地编辑态重新同步到当前设置
    LaunchedEffect(settingsRevision) {
        if (settingsRevision == 0) return@LaunchedEffect
        val s = Ech0Store.current
        baseUrl = s.baseUrl
        themeMode = s.themeMode
        dynamicColor = s.dynamicColor
        accentSeed = s.accentSeed
        backgroundStyle = s.backgroundStyle
        backgroundImage = s.backgroundImage
        backgroundBlur = s.backgroundBlur
        backgroundDim = s.backgroundDim
        lowDataMode = s.lowDataMode
        promptSaveDraft = s.promptSaveDraft
        commentUseDefault = s.commentUseDefault
        commentNickname = s.commentNickname.ifBlank { s.username }
        commentEmail = s.commentEmail
        commentWebsite = s.commentWebsite
        textScale = s.textScale
        autoCheckUpdate = s.autoCheckAppUpdate
        imageQuality = s.defaultImageQuality
        imageQualityMode = s.defaultImageQualityMode
        if (s.defaultImageQualityMode == "custom") {
            customImageQuality = s.defaultImageQuality
        }
        imageFormat = s.defaultImageFormat
        defaultTagsInput = s.defaultTags.joinToString("，")
        uaInput = s.customUserAgent
        proxyInput = s.proxyUrl
        imageBedConfig = s.imageBed
        imageBedTokenInput = ""
    }

    LaunchedEffect(state.baseUrl, state.username, state.serverName, instancesRevision) {
        savedInstances = Ech0Store.savedInstances()
    }

    // 评论身份按当前实例 / 账号加载，避免把 A 站邮箱带到 B 站
    LaunchedEffect(state.baseUrl, state.username) {
        val stored = Ech0Store.currentCommentIdentity() ?: return@LaunchedEffect
        commentUseDefault = stored.useDefault
        commentNickname = stored.nickname.ifBlank { state.username }
        commentEmail = stored.email
        commentWebsite = stored.website
    }

    LaunchedEffect(backgroundDim) {
        delay(180)
        if (backgroundDim != Ech0Store.current.backgroundDim) {
            Ech0Store.setBackgroundDim(backgroundDim)
        }
    }

    fun checkNetwork() {
        if (netChecking) return
        val target = baseUrl.trim().trimEnd('/')
        if (target.isBlank()) {
            netOk = false
            netStatus = "请先填写实例地址"
            return
        }
        netChecking = true
        netOk = null
        netStatus = null
        probeSiteName = null
        scope.launch {
            val started = SystemClock.elapsedRealtime()
            try {
                // 只探测目标地址，不写入设置、不清登录态
                val hello = Ech0Api.probeHello(target)
                val latency = SystemClock.elapsedRealtime() - started
                val site = runCatching { Ech0Api.probeSettings(target) }.getOrNull()
                version = hello.version
                probeSiteName = site?.site_title?.takeIf { it.isNotBlank() }
                    ?: site?.server_name?.takeIf { it.isNotBlank() }
                netOk = true
                if (target.trimEnd('/') == Ech0Store.current.baseUrl.trimEnd('/') && hello.version.isNotBlank()) {
                    Ech0Store.setServerVersion(hello.version)
                }
                netStatus = buildString {
                    append("连接正常 · ${latency} ms · Ech0 ${hello.version}")
                    probeSiteName?.let { append(" · $it") }
                }
            } catch (e: Exception) {
                if (e.isCancellationLike()) return@launch
                netOk = false
                netStatus = "连接失败：${e.userMessage()}"
            } finally {
                netChecking = false
            }
        }
    }

    fun saveBaseUrl(target: String) {
        scope.launch {
            val previous = Ech0Store.current.baseUrl.trimEnd('/')
            val previousHost = hostOf(previous)
            val nextHost = hostOf(target)
            val hostChanged = previousHost.isBlank() || nextHost.isBlank() ||
                !previousHost.equals(nextHost, ignoreCase = true)
            val schemeChanged = schemeOf(previous).isNotBlank() &&
                schemeOf(target).isNotBlank() &&
                !schemeOf(previous).equals(schemeOf(target), ignoreCase = true)
            Ech0Store.setBaseUrl(target)
            baseUrl = Ech0Store.current.baseUrl
            version = null
            netOk = null
            netStatus = null
            probeSiteName = null
            message = if (hostChanged || schemeChanged) {
                "已切换实例，登录状态和页面缓存已清除"
            } else {
                "实例地址已保存"
            }
            val hello = runCatching { Ech0Api.probeHello(target) }.getOrNull()
            if (hello != null) {
                version = hello.version
                if (hello.version.isNotBlank()) Ech0Store.setServerVersion(hello.version)
            }
            runCatching { Ech0Api.probeSettings(target) }.onSuccess { site ->
                val name = site.site_title.ifBlank { site.server_name }
                if (name.isNotBlank()) Ech0Store.setServerName(name)
            }
            instancesRevision++
        }
    }

    fun requestSaveBaseUrl() {
        val rawTarget = baseUrl.trim().trimEnd('/')
        if (rawTarget.isBlank()) {
            message = "请先填写实例地址"
            return
        }
        val target = runCatching { Ech0Api.normalizeProbeBase(rawTarget) }
            .getOrElse {
                message = it.userMessage()
                return
            }
        val previous = Ech0Store.current.baseUrl.trimEnd('/')
        if (target == previous) {
            message = "当前已是这个实例"
            return
        }
        // 换 host / 协议会清登录态，先让用户确认；同 host 只改路径直接保存
        val hostChanged = !hostOf(previous).equals(hostOf(target), ignoreCase = true)
        val schemeChanged = schemeOf(previous).isNotBlank() &&
            schemeOf(target).isNotBlank() &&
            !schemeOf(previous).equals(schemeOf(target), ignoreCase = true)
        if (hostChanged || schemeChanged) {
            pendingBaseUrl = target
        } else {
            saveBaseUrl(target)
        }
    }

    fun refreshStorage() {
        if (storageBusy) return
        storageBusy = true
        scope.launch {
            storage = loadStorage()
            storageBusy = false
        }
    }

    fun runNetworkDiagnostics() {
        if (netDiagRunning) return
        netDiagRunning = true
        netDiagResults = emptyList()
        showNetDiagnostics = true
        scope.launch {
            netDiagResults = runCatching {
                NetworkDiagnostics.run(Ech0Store.current.baseUrl)
            }.getOrElse {
                listOf(DiagResult("诊断", false, it.userMessage()))
            }
            netDiagRunning = false
        }
    }

    fun checkUpdateNow() {
        if (updateChecking) return
        updateChecking = true
        scope.launch {
            UpdateChecker.check(DefaultGitHubRepo)
                .onSuccess { release ->
                    if (release != null) {
                        updateRelease = release
                    } else {
                        message = "当前已是最新版本"
                    }
                }
                .onFailure { message = "检查更新失败：${it.userMessage()}" }
            updateChecking = false
            Ech0Store.markAppUpdateChecked()
        }
    }

    fun runStorageTask(success: String, block: suspend () -> Unit) {
        if (storageBusy) return
        storageBusy = true
        scope.launch {
            withContext(Dispatchers.IO) { runCatching { block() } }
            storage = loadStorage()
            storageBusy = false
            message = success
        }
    }

    val backgroundPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) cropUri = uri
    }

    val exportSettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                        it.write(Ech0Store.exportSettings().toString(2))
                    } ?: error("无法写入文件")
                }
            }
            message = if (result.isSuccess) "设置已导出" else "导出失败：${result.exceptionOrNull()?.message}"
        }
    }

    val importSettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val text = context.contentResolver.openInputStream(uri)
                        ?.bufferedReader()?.use { it.readText() }
                        ?: error("无法读取文件")
                    Ech0Store.importSettings(JSONObject(text))
                }
            }
            message = if (result.isSuccess) "设置已导入" else "导入失败：${result.exceptionOrNull()?.message}"
            if (result.isSuccess) settingsRevision++
        }
    }
    val configuration = LocalConfiguration.current
    val screenAspect = if (configuration.screenHeightDp > 0) {
        configuration.screenWidthDp.toFloat() / configuration.screenHeightDp
    } else 0.46f

    fun backFromSettings() {
        when {
            // 从「我的」直接进入账号与实例：返回应回到我的，而不是设置首页
            initialAccount && selectedGroup != null -> onClose()
            selectedGroup != null -> selectedGroup = null
            settingsQuery.isNotBlank() -> settingsQuery = ""
            else -> onClose()
        }
    }

    fun groupVisible(group: SettingsGroup, page: SettingsPage): Boolean =
        when (page) {
            SettingsPage.Home -> settingsQuery.isNotBlank() && group.matches(settingsQuery)
            is SettingsPage.Group -> page.group == group
        }

    fun groupSummary(group: SettingsGroup): String {
        val live = Ech0Store.current
        return when (group) {
            SettingsGroup.ACCOUNT ->
                live.serverName.ifBlank { hostOf(live.baseUrl) }.ifBlank { "未配置实例" } +
                    if (live.username.isNotBlank()) " · ${live.username}" else " · 未登录"
            SettingsGroup.NETWORK -> buildList {
                if (live.lowDataMode) add("低流量")
                if (live.wifiOnlyImages) add("仅 Wi-Fi 图片")
                if (live.wifiOnlyMedia) add("仅 Wi-Fi 媒体")
                if (live.slowInstanceMode) add("慢速兼容")
                if (isEmpty()) add("网络策略与缓存刷新")
            }.joinToString(" · ")
            SettingsGroup.STORAGE -> {
                val bytes = (storage?.pageBytes ?: 0L) + (storage?.imageBytes ?: 0L)
                "缓存 ${formatBytes(bytes)} · ${if (live.autoCleanCache) "自动清理" else "手动清理"}"
            }
            SettingsGroup.APPEARANCE -> buildList {
                add("${(live.textScale * 100).toInt()}% 字号")
                add(
                    when (live.themeMode) {
                        "dark" -> "深色"
                        "light" -> "浅色"
                        else -> "跟随系统"
                    }
                )
                if (live.amoledBlack) add("纯黑")
                if (live.reduceMotion) add("减少动画")
            }.joinToString(" · ")
            SettingsGroup.CONTENT -> buildList {
                add(
                    when (live.defaultImageQualityMode) {
                        "original" -> "原图"
                        "custom" -> "自定义 ${live.defaultImageQuality}%"
                        else -> "压缩"
                    }
                )
                add(
                    when (live.defaultImageFormat) {
                        "jpeg" -> "JPG"
                        "png" -> "PNG"
                        "auto" -> "原格式"
                        else -> "WebP"
                    }
                )
                add(
                    when (live.defaultLayout) {
                        "grid" -> "网格"
                        "horizontal" -> "横向"
                        "carousel" -> "轮播"
                        "stack" -> "堆叠"
                        "none" -> "无图"
                        else -> "瀑布流"
                    }
                )
                add(if (live.commentSort == "newest") "最新评论" else "最早评论")
            }.joinToString(" · ")
            SettingsGroup.ADVANCED ->
                "v${BuildConfig.VERSION_NAME} · " +
                    if (live.updateCheckIntervalHours == 0) "手动更新" else "自动更新"
        }
    }

    LaunchedEffect(selectedGroup) {
        groupScrolled = false
    }
    BackHandler(enabled = selectedGroup != null || settingsQuery.isNotBlank()) {
        backFromSettings()
    }

    Column(Modifier.fillMaxSize()) {
        val settingsTitle = when {
            selectedGroup == null -> "设置"
            groupScrolled -> selectedGroup!!.title
            else -> "设置"
        }
        SettingsTopBar(
            title = settingsTitle,
            onClose = { backFromSettings() }
        )
        val currentPage = when {
            selectedGroup != null -> SettingsPage.Group(selectedGroup!!)
            else -> SettingsPage.Home
        }
        val reduceMotion = LocalReduceMotion.current
        AnimatedContent(
            targetState = currentPage,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            transitionSpec = {
                if (reduceMotion) {
                    fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                } else {
                    val forward = targetState !is SettingsPage.Home
                    val enter = slideInHorizontally(
                        tween(300, easing = M3Easing.EmphasizedDecelerate)
                    ) { if (forward) it else -it / 4 } + fadeIn(tween(110))
                    val exit = slideOutHorizontally(
                        tween(220, easing = M3Easing.EmphasizedAccelerate)
                    ) { if (forward) -it / 4 else it } + fadeOut(tween(90))
                    enter togetherWith exit
                }
            },
            label = "settingsPage"
        ) { page ->
            val pageScroll = when (page) {
                SettingsPage.Home -> homeScroll
                is SettingsPage.Group -> rememberScrollState()
            }
            if (page is SettingsPage.Group) {
                LaunchedEffect(pageScroll, page) {
                    snapshotFlow { pageScroll.value > 24 }.collect { groupScrolled = it }
                }
            }
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(pageScroll)
                    .padding(
                        start = ContentPadding,
                        end = ContentPadding,
                        top = if (page is SettingsPage.Group) 2.dp else ContentPadding,
                        bottom = ContentPadding
                    ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
            if (page is SettingsPage.Home) {
                val live = Ech0Store.current
                val loggedIn = live.username.isNotBlank() || live.accessToken != null
                val instanceName = live.serverName.ifBlank { hostOf(live.baseUrl) }.ifBlank { "未配置实例" }
                // 账号 / 实例摘要卡：登录状态一目了然，可直接进登录页（账号密码 / Access Token）
                val accountInteraction = remember { MutableInteractionSource() }
                Card(
                    onClick = {
                        settingsQuery = ""
                        selectedGroup = SettingsGroup.ACCOUNT
                    },
                    interactionSource = accountInteraction,
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = ech0CardColors(),
                    border = ech0CardBorder(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .ech0Enter(key = "settings_account_card")
                        .ech0PressScale(accountInteraction, pressedScale = 0.98f)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileAvatar(
                            name = live.username.ifBlank { "访客" },
                            avatarUrl = live.avatarUrl,
                            size = 52.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                live.username.ifBlank {
                                    if (live.accessToken != null) "已登录（账号待刷新）" else "未登录"
                                },
                                style = MaterialTheme.typography.titleMediumEmphasized,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                (if (loggedIn) roleLabel(live) + " · " else "") + instanceName +
                                    version?.takeIf { it.isNotBlank() }?.let { " · Ech0 $it" }.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        if (onOpenLogin != null) {
                            TonalActionButton(
                                onClick = onOpenLogin,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    if (loggedIn) "切换账号" else "登录",
                                    style = MaterialTheme.typography.labelLargeEmphasized
                                )
                            }
                        } else {
                            Icon(
                                Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                // 常驻搜索框：输入即过滤，结果在下方直接展示，无需再进独立搜索页
                OutlinedTextField(
                    value = settingsQuery,
                    onValueChange = { settingsQuery = it },
                    placeholder = {
                        Text(
                            "搜索设置：缓存、字体、更新、实例…",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = if (settingsQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { settingsQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = "清除搜索")
                            }
                        }
                    } else null,
                    singleLine = true,
                    shape = CircleShape,
                    textStyle = MaterialTheme.typography.bodyMedium,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                        focusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unfocusedLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        focusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unfocusedTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .ech0Enter(index = 1, key = "settings_search_entry")
                )
                if (settingsQuery.isBlank()) {
                    // 分类入口：按使用频率分成三组
                    SettingsCategoryGroup(
                        label = "偏好",
                        groups = listOf(SettingsGroup.APPEARANCE, SettingsGroup.CONTENT),
                        groupSummary = { groupSummary(it) },
                        onOpen = {
                            settingsQuery = ""
                            selectedGroup = it
                        },
                        startIndex = 2
                    )
                    SettingsCategoryGroup(
                        label = "网络与数据",
                        groups = listOf(SettingsGroup.NETWORK, SettingsGroup.STORAGE),
                        groupSummary = { groupSummary(it) },
                        onOpen = {
                            settingsQuery = ""
                            selectedGroup = it
                        },
                        startIndex = 4
                    )
                    SettingsCategoryGroup(
                        label = "系统",
                        groups = listOf(SettingsGroup.ADVANCED),
                        groupSummary = { groupSummary(it) },
                        onOpen = {
                            settingsQuery = ""
                            selectedGroup = it
                        },
                        startIndex = 6
                    )
                    Text(
                        "Ech0 Mobile v${BuildConfig.VERSION_NAME} · Material 3 Expressive",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 4.dp),
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                if (page is SettingsPage.Group) {
                    SettingsGroupHero(
                        group = page.group,
                        summary = groupSummary(page.group)
                    )
                }
            }

            if (page is SettingsPage.Home && settingsQuery.isNotBlank() &&
                SettingsGroup.entries.any { it.matches(settingsQuery) }
            ) {
                Text(
                    "找到 ${SettingsGroup.entries.count { it.matches(settingsQuery) }} 个相关分组",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp)
                )
            }

            if (groupVisible(SettingsGroup.ACCOUNT, page)) {
                if (page is SettingsPage.Home) SettingsGroupHeader(SettingsGroup.ACCOUNT.title)
                SettingSection("登录与账号") {
                    val live = Ech0Store.current
                    val loggedIn = live.username.isNotBlank() || live.accessToken != null
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                when {
                                    live.username.isNotBlank() -> live.username
                                    live.accessToken != null -> "已登录（账号信息待刷新）"
                                    else -> "未登录"
                                },
                                style = MaterialTheme.typography.bodyMediumEmphasized
                            )
                            Text(
                                if (live.accessToken != null) "当前使用 Access Token 或账号密码登录"
                                else "支持账号密码或 Access Token 登录",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        TonalActionButton(onClick = { onOpenLogin?.invoke() }) {
                            Text(
                                if (loggedIn) "切换账号" else "去登录",
                                style = MaterialTheme.typography.labelLargeEmphasized
                            )
                        }
                    }
                }
                SettingSection("实例") {
                    val live = Ech0Store.current
                    Field("实例地址（如 https://echo.example.com）", baseUrl) { baseUrl = it }
                    StorageRow(
                        "当前实例",
                        live.serverName.ifBlank { hostOf(live.baseUrl) }.ifBlank { "未配置" }
                    )
                    StorageRow(
                        "当前账号",
                        when {
                            live.username.isNotBlank() ->
                                live.username + when {
                                    live.isAdmin -> " · 管理员"
                                    localServerCaps().memberPublish -> " · 成员"
                                    else -> ""
                                }
                            live.accessToken != null -> "已登录，账号信息待刷新"
                            else -> "未登录"
                        }
                    )
                    StorageRow(
                        "登录有效期",
                        when {
                            live.accessToken == null -> "未登录"
                            live.tokenExpiresAt <= 0 -> "长期有效"
                            live.tokenExpiresAt * 1000 < System.currentTimeMillis() -> "已过期"
                            else -> {
                                val days = ((live.tokenExpiresAt * 1000 - System.currentTimeMillis()) /
                                    86_400_000L).coerceAtLeast(1)
                                if (days > 730) "长期有效" else "剩余 $days 天"
                            }
                        }
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            version?.let { "Ech0 $it" } ?: "尚未连接",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        val urlDirty = baseUrl.trim().trimEnd('/') != live.baseUrl.trimEnd('/')
                        Button(
                            onClick = { requestSaveBaseUrl() },
                            enabled = urlDirty,
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text("保存并切换")
                        }
                    }
                    SettingDivider()
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (live.accessToken != null) {
                            OutlinedButton(
                                onClick = { showLogoutConfirm = true },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.weight(1f)
                            ) { Text("退出登录") }
                        }
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    Ech0Store.clearCookies()
                                    message = "网页登录状态已清除"
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) { Text("清除网页登录", maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    }
                    Text(
                        "清除网页登录状态只影响内置浏览器 Cookie，不会退出当前账号。",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SettingSection("已保存实例") {
                    if (savedInstances.isEmpty()) {
                        Text(
                            "暂无已保存实例",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    savedInstances.forEach { instance ->
                        val isCurrent = instance.baseUrl.trimEnd('/') ==
                            Ech0Store.current.baseUrl.trimEnd('/')
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    instance.name.ifBlank { hostOf(instance.baseUrl) },
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    instance.baseUrl,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isCurrent) {
                                Text(
                                    "当前",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                TextButton(onClick = {
                                    baseUrl = instance.baseUrl
                                    requestSaveBaseUrl()
                                }) { Text("切换", style = MaterialTheme.typography.labelSmall) }
                                TextButton(onClick = {
                                    scope.launch {
                                        Ech0Store.removeSavedInstance(instance.baseUrl)
                                        instancesRevision++
                                    }
                                }) { Text("删除", style = MaterialTheme.typography.labelSmall) }
                            }
                        }
                    }
                    Text(
                        "只保存地址和显示名，不保存 Token；切换回旧实例需要重新登录。",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (groupVisible(SettingsGroup.NETWORK, page)) {
                if (page is SettingsPage.Home) SettingsGroupHeader(SettingsGroup.NETWORK.title)
                SettingSection("连接与诊断") {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("测试连接", style = MaterialTheme.typography.bodyMediumEmphasized)
                            Text(
                                "检查实例连通性、接口响应和延迟",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        TonalActionButton(onClick = { checkNetwork() }, enabled = !netChecking) {
                            if (netChecking) {
                                Ech0Loading(size = 18.dp, contained = true)
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(if (netStatus == null) "开始测试" else "重新测试")
                        }
                    }
                    netStatus?.let { text ->
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = when (netOk) {
                                true -> MaterialTheme.colorScheme.secondaryContainer
                                false -> MaterialTheme.colorScheme.errorContainer
                                null -> MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text,
                                style = MaterialTheme.typography.labelMedium,
                                color = when (netOk) {
                                    true -> MaterialTheme.colorScheme.onSecondaryContainer
                                    false -> MaterialTheme.colorScheme.onErrorContainer
                                    null -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                    Text(
                        "测试只读取目标地址，不会保存设置或清除登录状态。",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SettingDivider()
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("网络诊断", style = MaterialTheme.typography.bodyMediumEmphasized)
                            Text(
                                "逐项检查实例各接口的连通性与响应耗时",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = { runNetworkDiagnostics() },
                            enabled = !netDiagRunning,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            if (netDiagRunning) {
                                Ech0Loading(size = 18.dp, contained = true)
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(if (netDiagRunning) "诊断中" else "运行诊断")
                        }
                    }
                    SettingDivider()
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("请求诊断", style = MaterialTheme.typography.bodyMediumEmphasized)
                            Text(
                                "最近 20 条请求的方法、状态与耗时",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(
                            onClick = {
                                requestRecords = RequestDiagnostics.recent()
                                showRequestDiagnostics = true
                            },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                        ) { Text("查看") }
                    }
                }

                SettingSection("网络策略") {
                    SettingSwitchRow(
                        title = "慢速实例兼容",
                        subtitle = "把本站 API 读超时放宽到 90 秒，适合自建小主机；上传不受影响",
                        checked = state.slowInstanceMode
                    ) { enabled ->
                        scope.launch { Ech0Store.setSlowInstanceMode(enabled) }
                    }
                    SettingDivider()
                    SettingSwitchRow(
                        title = "仅 Wi-Fi 加载图片",
                        subtitle = "移动网络下已缓存的图片仍可显示",
                        checked = state.wifiOnlyImages
                    ) { enabled ->
                        scope.launch { Ech0Store.setWifiOnlyImages(enabled) }
                    }
                    SettingSwitchRow(
                        title = "仅 Wi-Fi 播放媒体",
                        subtitle = "音乐内嵌播放和视频自动播放",
                        checked = state.wifiOnlyMedia
                    ) { enabled ->
                        scope.launch { Ech0Store.setWifiOnlyMedia(enabled) }
                    }
                    SettingSwitchRow(
                        title = "仅 Wi-Fi 上传",
                        subtitle = "移动网络下选图后不会自动上传",
                        checked = state.wifiOnlyUploads
                    ) { enabled ->
                        scope.launch { Ech0Store.setWifiOnlyUploads(enabled) }
                    }
                    SettingDivider()
                    SettingSwitchRow(
                        title = "预加载下一页",
                        subtitle = "关闭后滚动到最后一条才加载",
                        checked = state.preloadNextPage
                    ) { enabled ->
                        scope.launch { Ech0Store.setPreloadNextPage(enabled) }
                    }
                    Text("信息流缓存间隔", style = MaterialTheme.typography.bodyMedium)
                    val ttlOptions = listOf(3 to "3 分钟", 10 to "10 分钟", 30 to "30 分钟")
                    Ech0ChoiceGroup(
                        options = ttlOptions,
                        selected = state.feedCacheTtlMinutes,
                        onSelect = { minutes ->
                            scope.launch { Ech0Store.setFeedCacheTtlMinutes(minutes) }
                        }
                    )
                }

                SettingSection("流量") {
                    SettingSwitchRow(
                        title = "低流量模式",
                        subtitle = "省流总开关；开启后可单独控制头像、正文图片和扩展卡片",
                        checked = lowDataMode
                    ) { enabled ->
                        lowDataMode = enabled
                        scope.launch { Ech0Store.setLowDataMode(enabled) }
                    }
                    if (lowDataMode) {
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                Modifier.fillMaxWidth().padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SettingSwitchRow(
                                    title = "不加载头像",
                                    checked = state.lowDataAvatars
                                ) { enabled ->
                                    scope.launch { Ech0Store.setLowDataAvatars(enabled) }
                                }
                                SettingSwitchRow(
                                    title = "不加载正文图片",
                                    checked = state.lowDataImages
                                ) { enabled ->
                                    scope.launch { Ech0Store.setLowDataImages(enabled) }
                                }
                                SettingSwitchRow(
                                    title = "不加载扩展卡封面",
                                    checked = state.lowDataExtensionCovers
                                ) { enabled ->
                                    scope.launch { Ech0Store.setLowDataExtensionCovers(enabled) }
                                }
                                SettingSwitchRow(
                                    title = "不预取扩展卡信息",
                                    subtitle = "GitHub / B 站 / 推文 / 音乐，点开或播放时再取",
                                    checked = state.lowDataExtensionMeta
                                ) { enabled ->
                                    scope.launch { Ech0Store.setLowDataExtensionMeta(enabled) }
                                }
                            }
                        }
                    }
                }

                SettingSection("自定义网络") {
                    val uaDirty = uaInput != state.customUserAgent
                    SettingsField(
                        label = "自定义 User-Agent（留空用默认）",
                        value = uaInput,
                        onChange = { if (it.length <= 300) uaInput = it },
                        supportingText = if (uaDirty) "已修改，尚未保存" else "修改后对新请求立即生效"
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TonalActionButton(
                            onClick = {
                                scope.launch {
                                    Ech0Store.setCustomUserAgent(uaInput)
                                    message = "User-Agent 已保存"
                                }
                            },
                            enabled = uaDirty
                        ) { Text("保存 User-Agent") }
                    }
                    SettingDivider()
                    val proxyDirty = proxyInput.trim() != state.proxyUrl.trim()
                    SettingsField(
                        label = "HTTP 代理（host:port，留空关闭）",
                        value = proxyInput,
                        onChange = { if (it.length <= 120) proxyInput = it },
                        supportingText = if (proxyDirty) "已修改，尚未保存" else "错误代理可能导致请求失败"
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TonalActionButton(
                            onClick = {
                                if (!top.saltfish.ech0.data.net.HttpClients.isValidProxy(proxyInput)) {
                                    message = "代理格式应为 host:port"
                                } else {
                                    scope.launch {
                                        Ech0Store.setProxyUrl(proxyInput)
                                        message = if (proxyInput.isBlank()) "代理已关闭" else "代理已保存，新连接立即生效"
                                    }
                                }
                            },
                            enabled = proxyDirty
                        ) { Text("保存代理") }
                    }
                    Text(
                        "代理只影响网络连接，不改变实例地址。",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (groupVisible(SettingsGroup.STORAGE, page)) {
                if (page is SettingsPage.Home) SettingsGroupHeader(SettingsGroup.STORAGE.title)

            SettingSection("存储") {
                val stats = storage
                if (stats != null) {
                    StorageRow("页面缓存", formatBytes(stats.pageBytes))
                    StorageRow("图片缓存", formatBytes(stats.imageBytes))
                    StorageRow("临时文件", formatBytes(stats.tempBytes))
                    StorageRow("草稿暂存", formatBytes(stats.draftBytes))
                    StorageRow("应用数据", formatBytes(stats.appBytes))
                    StorageRow(
                        "上次刷新",
                        if (stats.lastRefreshAt > 0) {
                            formatDateTime(stats.lastRefreshAt / 1000)
                        } else {
                            "暂无"
                        }
                    )
                    StorageRow(
                        "可用空间",
                        "${formatBytes(stats.freeBytes)} / ${formatBytes(stats.totalBytes)}"
                    )
                } else {
                    Text(
                        "正在统计…",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { refreshStorage() },
                        enabled = !storageBusy,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("刷新统计", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            runStorageTask("页面缓存已清理") { DiskCache.clearAll(context) }
                        },
                        enabled = !storageBusy,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("清理页面", maxLines = 1) }
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            runStorageTask("图片缓存已清理") {
                                context.imageLoader.memoryCache?.clear()
                                runCatching { context.imageLoader.diskCache?.clear() }
                            }
                        },
                        enabled = !storageBusy,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("清理图片", maxLines = 1) }
                    OutlinedButton(
                        onClick = {
                            runStorageTask("临时文件已清理") {
                                context.cacheDir.listFiles()
                                    ?.filter { it.name != "image_cache" }
                                    ?.forEach { runCatching { it.deleteRecursively() } }
                            }
                        },
                        enabled = !storageBusy,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("清理临时", maxLines = 1) }
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            runStorageTask("未被草稿引用的暂存图已清理") {
                                PublishStore.cleanupOrphanDraftFiles(context)
                            }
                        },
                        enabled = !storageBusy,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("清理草稿", maxLines = 1) }
                    Spacer(Modifier.weight(1f))
                }
                Text(
                    "清理页面缓存不会退出登录；清理草稿只删除未被草稿引用的暂存图。",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SettingDivider()
                Text("图片磁盘缓存上限", style = MaterialTheme.typography.bodyMedium)
                val cacheOptions = listOf(150 to "150 MB", 300 to "300 MB", 500 to "500 MB")
                Ech0ChoiceGroup(
                    options = cacheOptions,
                    selected = state.imageCacheMaxMb,
                    onSelect = { mb ->
                        scope.launch { Ech0Store.setImageCacheMaxMb(mb) }
                    }
                )
                Text(
                    "修改后下次启动应用生效。",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SettingDivider()
                SettingSwitchRow(
                    title = "自动清理缓存",
                    subtitle = "可用空间低于 500 MB 时自动清理图片和页面缓存",
                    checked = state.autoCleanCache
                ) { enabled ->
                    scope.launch { Ech0Store.setAutoCleanCache(enabled) }
                }
            }

            ImageBedSection(
                config = imageBedConfig,
                onConfigChange = { imageBedConfig = it },
                tokenInput = imageBedTokenInput,
                onTokenInputChange = { imageBedTokenInput = it },
                hasSavedToken = state.imageBed.token.isNotBlank(),
                cacheDir = context.cacheDir
            )
            }

            if (groupVisible(SettingsGroup.APPEARANCE, page)) {
                if (page is SettingsPage.Home) SettingsGroupHeader(SettingsGroup.APPEARANCE.title)

            SettingSection("字体与排版") {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "正文字号 · ${(textScale * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyMediumEmphasized,
                        modifier = Modifier.weight(1f)
                    )
                    if (kotlin.math.abs(textScale - 1f) > 0.005f) {
                        TextButton(onClick = {
                            textScale = 1f
                            scope.launch { Ech0Store.setTextScale(1f) }
                        }) { Text("重置为 100%", style = MaterialTheme.typography.labelSmall) }
                    }
                }
                Ech0Slider(
                    value = textScale,
                    onValueChange = { textScale = it },
                    onValueChangeFinished = {
                        scope.launch { Ech0Store.setTextScale(textScale) }
                    },
                    valueRange = 0.85f..1.3f,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "预览：今天也在认真记录生活。字号调整会同步影响时间线、详情和评论。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SettingDivider()
                Text("行距", style = MaterialTheme.typography.bodyMedium)
                val lineOptions = listOf(0.9f to "紧凑", 1f to "标准", 1.2f to "宽松")
                Ech0ChoiceGroup(
                    options = lineOptions,
                    selected = state.lineHeightScale,
                    isSelected = { scale ->
                        kotlin.math.abs(state.lineHeightScale - scale) < 0.01f
                    },
                    onSelect = { scale ->
                        scope.launch { Ech0Store.setLineHeightScale(scale) }
                    }
                )
                Text("代码字体", style = MaterialTheme.typography.bodyMedium)
                val codeOptions = listOf("monospace" to "等宽", "serif" to "衬线")
                Ech0ChoiceGroup(
                    options = codeOptions,
                    selected = state.codeFont,
                    onSelect = { font ->
                        scope.launch { Ech0Store.setCodeFont(font) }
                    }
                )
            }

            SettingSection("内容与媒体") {
                Text("链接打开方式", style = MaterialTheme.typography.bodyMedium)
                val linkOptions = listOf("inApp" to "应用内", "system" to "系统浏览器")
                Ech0ChoiceGroup(
                    options = linkOptions,
                    selected = state.linkOpenMode,
                    onSelect = { mode ->
                        scope.launch { Ech0Store.setLinkOpenMode(mode) }
                    }
                )
                Text("信息流图片质量", style = MaterialTheme.typography.bodyMedium)
                val imageOptions = listOf("standard" to "标准", "high" to "高清", "original" to "原图")
                Ech0ChoiceGroup(
                    options = imageOptions,
                    selected = state.feedImageQuality,
                    onSelect = { quality ->
                        scope.launch { Ech0Store.setFeedImageQuality(quality) }
                    }
                )
                SettingDivider()
                SettingSwitchRow(
                    title = "自动播放 GIF",
                    subtitle = "关闭后只显示第一帧；修改后下次启动生效",
                    checked = state.autoPlayGif
                ) { enabled ->
                    scope.launch { Ech0Store.setAutoPlayGif(enabled) }
                }
                SettingSwitchRow(
                    title = "自动播放视频",
                    subtitle = "B 站 / YouTube 卡片自动展开内嵌播放器；受仅 Wi-Fi 播放限制",
                    checked = state.autoPlayVideo
                ) { enabled ->
                    scope.launch { Ech0Store.setAutoPlayVideo(enabled) }
                }
                SettingSwitchRow(
                    title = "显示相对时间",
                    subtitle = "关闭后显示完整日期时间",
                    checked = state.showRelativeTime
                ) { enabled ->
                    scope.launch { Ech0Store.setShowRelativeTime(enabled) }
                }
            }

            SettingSection("主题与显示") {
                val options = listOf("system" to "跟随系统", "light" to "浅色", "dark" to "深色")
                Ech0ChoiceGroup(
                    options = options,
                    selected = themeMode,
                    onSelect = { mode ->
                        themeMode = mode
                        scope.launch { Ech0Store.setThemeMode(mode) }
                    }
                )
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("动态取色", style = MaterialTheme.typography.bodyMediumEmphasized)
                        Text(
                            "使用系统壁纸的颜色（Android 12+）",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = dynamicColor,
                        enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
                        onCheckedChange = {
                            dynamicColor = it
                            scope.launch { Ech0Store.setDynamicColor(it) }
                        }
                    )
                }
                SettingDivider()
                SettingSwitchRow(
                    title = "纯黑模式（AMOLED）",
                    subtitle = "深色模式下使用纯黑背景，更省电",
                    checked = state.amoledBlack
                ) { enabled ->
                    scope.launch { Ech0Store.setAmoledBlack(enabled) }
                }
                SettingSwitchRow(
                    title = "高对比度",
                    subtitle = "增强文字、边框与背景的对比",
                    checked = state.highContrast
                ) { enabled ->
                    scope.launch { Ech0Store.setHighContrast(enabled) }
                }
                SettingSwitchRow(
                    title = "减少动画",
                    subtitle = "关闭页面切换、缩放和弹簧动效",
                    checked = state.reduceMotion
                ) { enabled ->
                    scope.launch { Ech0Store.setReduceMotion(enabled) }
                }
                SettingDivider()
                Text("状态栏图标", style = MaterialTheme.typography.bodyMedium)
                val statusOptions = listOf("auto" to "自动", "light" to "浅色", "dark" to "深色")
                Ech0ChoiceGroup(
                    options = statusOptions,
                    selected = state.statusBarIconMode,
                    onSelect = { mode ->
                        scope.launch { Ech0Store.setStatusBarIconMode(mode) }
                    }
                )
            }

            SettingSection("主题色与背景") {
                if (!dynamicColor) {
                    Text("主题色", style = MaterialTheme.typography.bodyMedium)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        AccentPresets.forEach { (seed, label) ->
                            val selected = accentSeed == seed
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(MaterialTheme.shapes.small)
                                    .clickable {
                                        accentSeed = seed
                                        scope.launch { Ech0Store.setAccentSeed(seed) }
                                    }
                                    .padding(4.dp)
                            ) {
                                Box(
                                    Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color(seed))
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outlineVariant,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = "当前主题色",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    TextButton(
                        onClick = { showCustomAccent = !showCustomAccent },
                        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp)
                    ) {
                        Text(
                            if (showCustomAccent) "收起自定义颜色"
                            else "自定义颜色 · #%06X".format(accentSeed and 0xFFFFFFL),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    if (showCustomAccent) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            ColorWheelPicker(
                                color = Color(accentSeed),
                                onColorChange = {
                                    accentSeed = it.toArgb().toLong() and 0xFFFFFFFFL
                                }
                            )
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "拖动色盘 · #%06X".format(accentSeed and 0xFFFFFFL),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.weight(1f))
                            TextButton(onClick = { accentSeed = 0xFF0B57D0 }) {
                                Text("恢复默认", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    // 拖动时即时预览，停止 180ms 后再落盘，避免高频写 DataStore
                    LaunchedEffect(accentSeed) {
                        kotlinx.coroutines.delay(180)
                        if (accentSeed != Ech0Store.current.accentSeed) {
                            Ech0Store.setAccentSeed(accentSeed)
                        }
                    }
                    SettingDivider()
                }

                Text("背景", style = MaterialTheme.typography.bodyMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BackgroundPresets.forEach { (id, label) ->
                        val selected = backgroundStyle == id
                        Column(
                            Modifier
                                .width(74.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .clickable {
                                    backgroundStyle = id
                                    scope.launch { Ech0Store.setBackgroundStyle(id) }
                                }
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(appBackgroundBrush(id))
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant,
                                        shape = MaterialTheme.shapes.medium
                                    )
                            ) {
                                if (selected) {
                                    Box(
                                        Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Filled.Check,
                                            contentDescription = "当前背景",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("自定义图片", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "选择照片后可缩放、拖动剪裁",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TonalActionButton(
                        onClick = {
                            backgroundPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Text(if (backgroundImage.isBlank()) "选择图片" else "更换图片")
                    }
                }
                if (backgroundImage.isNotBlank()) {
                    Row(
                        Modifier.fillMaxWidth().padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = File(backgroundImage),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 56.dp, height = 84.dp)
                                .clip(MaterialTheme.shapes.medium)
                                .clickable {
                                    backgroundStyle = "custom"
                                    scope.launch { Ech0Store.setBackgroundStyle("custom") }
                                }
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (backgroundStyle == "custom") "当前使用中" else "点击缩略图启用",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row {
                                TextButton(onClick = {
                                    backgroundStyle = "custom"
                                    scope.launch { Ech0Store.setBackgroundStyle("custom") }
                                }) { Text("使用", style = MaterialTheme.typography.labelSmall) }
                                TextButton(onClick = {
                                    cropUri = Uri.fromFile(File(backgroundImage))
                                }) { Text("重新剪裁", style = MaterialTheme.typography.labelSmall) }
                                TextButton(
                                    onClick = {
                                        runCatching { File(backgroundImage).delete() }
                                        backgroundImage = ""
                                        if (backgroundStyle == "custom") {
                                            backgroundStyle = "default"
                                            scope.launch { Ech0Store.setBackgroundStyle("default") }
                                        }
                                        scope.launch { Ech0Store.setBackgroundImage("") }
                                    },
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = MaterialTheme.colorScheme.error
                                    )
                                ) { Text("删除", style = MaterialTheme.typography.labelSmall) }
                            }
                        }
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(top = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("背景模糊", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    "让自定义背景更柔和"
                                } else {
                                    "Android 12 以下系统不支持背景模糊，开关不可用"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = backgroundBlur,
                            enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
                            onCheckedChange = {
                                backgroundBlur = it
                                scope.launch { Ech0Store.setBackgroundBlur(it) }
                            }
                        )
                    }
                }
                SettingDivider()
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "背景暗化 · ${(backgroundDim * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyMediumEmphasized,
                        modifier = Modifier.weight(1f)
                    )
                    if (backgroundDim > 0.005f) {
                        TextButton(onClick = { backgroundDim = 0f }) {
                            Text("重置为 0%", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Ech0Slider(
                    value = backgroundDim,
                    onValueChange = { backgroundDim = it },
                    valueRange = 0f..0.6f,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "调整背景图或渐变底色的暗度，不影响卡片和正文。",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            }

            if (groupVisible(SettingsGroup.CONTENT, page)) {
                if (page is SettingsPage.Home) SettingsGroupHeader(SettingsGroup.CONTENT.title)

            SettingSection("图片与发布") {
                Text("默认图片画质", style = MaterialTheme.typography.bodyMediumEmphasized)
                Ech0ChoiceGroup(
                    options = listOf(
                        "compressed" to "压缩",
                        "original" to "原图",
                        "custom" to "自定义"
                    ),
                    selected = imageQualityMode,
                    onSelect = { mode ->
                        val value = when (mode) {
                            "compressed" -> 30
                            "original" -> 0
                            else -> customImageQuality.coerceIn(1, 100)
                        }
                        imageQualityMode = mode
                        imageQuality = value
                        scope.launch { Ech0Store.setDefaultImageQuality(mode, value) }
                    }
                )
                if (imageQualityMode == "custom") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "压缩比例",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "$imageQuality%",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    Ech0Slider(
                        value = imageQuality.toFloat(),
                        onValueChange = {
                            imageQuality = it.roundToInt().coerceIn(1, 100)
                            customImageQuality = imageQuality
                        },
                        onValueChangeFinished = {
                            scope.launch {
                                Ech0Store.setDefaultImageQuality("custom", imageQuality)
                            }
                        },
                        valueRange = 1f..100f
                    )
                }
                Text(
                    when (imageQualityMode) {
                        "compressed" -> "发布时压缩到 30% 质量。"
                        "original" -> "原图不压缩；开启移除 EXIF 时会重新编码。"
                        else -> "发布时按自定义比例压缩。"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SettingDivider()
                Text("默认图片格式", style = MaterialTheme.typography.bodyMediumEmphasized)
                Ech0ChoiceGroup(
                    options = listOf(
                        "webp" to "WebP",
                        "jpeg" to "JPG",
                        "png" to "PNG",
                        "auto" to "原格式"
                    ),
                    selected = imageFormat,
                    onSelect = { value ->
                        imageFormat = value
                        scope.launch { Ech0Store.setDefaultImageFormat(value) }
                    }
                )
                Text(
                    "WebP 体积小；JPG 兼容性好；PNG 无损但更大；原格式尽量保留源文件格式。",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("默认图片布局", style = MaterialTheme.typography.bodyMediumEmphasized)
                val layoutOptions = listOf(
                    "waterfall" to "瀑布流",
                    "grid" to "网格",
                    "horizontal" to "横向",
                    "carousel" to "轮播",
                    "stack" to "堆叠",
                    "none" to "无"
                )
                Ech0ChoiceGroup(
                    options = layoutOptions,
                    selected = state.defaultLayout,
                    onSelect = { value ->
                        scope.launch { Ech0Store.setDefaultLayout(value) }
                    }
                )
                Text(
                    "只影响新发布的说说；已有说说沿用发布时的布局。",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SettingDivider()
                SettingSwitchRow(
                    title = "默认私密",
                    subtitle = "新说说默认仅自己可见",
                    checked = state.defaultPrivate
                ) { enabled ->
                    scope.launch { Ech0Store.setDefaultPrivate(enabled) }
                }
                SettingDivider()
                val parsedDefaultTags = defaultTagsInput.split(',', '，', ' ')
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                val tagsDirty = parsedDefaultTags != state.defaultTags
                SettingsField(
                    label = "默认标签（逗号或空格分隔，最多 5 个）",
                    value = defaultTagsInput,
                    onChange = { if (it.length <= 200) defaultTagsInput = it },
                    supportingText = if (tagsDirty) "已修改，尚未保存" else null
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TonalActionButton(
                        onClick = {
                            scope.launch {
                                Ech0Store.setDefaultTags(parsedDefaultTags)
                                message = "默认标签已保存"
                            }
                        },
                        enabled = tagsDirty
                    ) { Text("保存默认标签") }
                }
            }

            SettingSection("上传与草稿") {
                Text("同时上传数量", style = MaterialTheme.typography.bodyMediumEmphasized)
                val concurrencyOptions = listOf(1 to "1", 2 to "2", 3 to "3")
                Ech0ChoiceGroup(
                    options = concurrencyOptions,
                    selected = state.uploadConcurrency,
                    onSelect = { value ->
                        scope.launch { Ech0Store.setUploadConcurrency(value) }
                    }
                )
                SettingDivider()
                SettingSwitchRow(
                    title = "上传前移除 EXIF",
                    subtitle = "原图模式会以高质量重新编码，去除拍摄位置等信息",
                    checked = state.stripExif
                ) { enabled ->
                    scope.launch { Ech0Store.setStripExif(enabled) }
                }
                SettingDivider()
                Text("上传失败重试", style = MaterialTheme.typography.bodyMediumEmphasized)
                val retryOptions = listOf(0 to "不重试", 1 to "1 次", 2 to "2 次")
                Ech0ChoiceGroup(
                    options = retryOptions,
                    selected = state.uploadRetryCount,
                    onSelect = { value ->
                        scope.launch { Ech0Store.setUploadRetryCount(value) }
                    }
                )
                SettingDivider()
                SettingSwitchRow(
                    title = "发布前确认",
                    subtitle = "点击发表后再确认一次，避免误触",
                    checked = state.publishConfirm
                ) { enabled ->
                    scope.launch { Ech0Store.setPublishConfirm(enabled) }
                }
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("自动保存草稿", style = MaterialTheme.typography.bodyMediumEmphasized)
                        Text(
                            if (promptSaveDraft) {
                                "关闭编辑器时会先询问是否保存"
                            } else {
                                "关闭编辑器时直接存入草稿箱，不再弹窗"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = !promptSaveDraft,
                        onCheckedChange = { auto ->
                            // 存储字段历史上叫“询问草稿”，这里对用户暴露为“自动保存”，逻辑取反
                            promptSaveDraft = !auto
                            scope.launch { Ech0Store.setPromptSaveDraft(!auto) }
                        }
                    )
                }
            }

            SettingSection("评论身份") {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("自动填写默认身份", style = MaterialTheme.typography.bodyMediumEmphasized)
                        Text(
                            "评论时直接用下面的昵称、邮箱和网站",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = commentUseDefault,
                        onCheckedChange = { checked ->
                            commentUseDefault = checked
                            scope.launch {
                                Ech0Store.setCommentIdentity(
                                    nickname = commentNickname.trim(),
                                    email = commentEmail.trim(),
                                    website = commentWebsite.trim(),
                                    useDefault = checked
                                )
                            }
                        }
                    )
                }
                if (commentUseDefault) {
                    SettingDivider()
                    SettingsField(
                        label = "昵称",
                        value = commentNickname,
                        onChange = { if (it.length <= 60) commentNickname = it }
                    )
                    SettingsField(
                        label = "邮箱（必填，不会公开）",
                        value = commentEmail,
                        onChange = { if (it.length <= 120) commentEmail = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                    )
                    SettingsField(
                        label = "网站（可选）",
                        value = commentWebsite,
                        onChange = { if (it.length <= 200) commentWebsite = it }
                    )
                    Button(
                        onClick = {
                            scope.launch {
                                Ech0Store.setCommentIdentity(
                                    nickname = commentNickname.trim(),
                                    email = commentEmail.trim(),
                                    website = commentWebsite.trim(),
                                    useDefault = true
                                )
                                message = "评论身份已保存"
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("保存默认身份") }
                }
                Text(
                    "身份按当前实例和账号保存；切换到其他实例不会复用这里填写的邮箱。",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SettingDivider()
                Text("评论排序", style = MaterialTheme.typography.bodyMediumEmphasized)
                val sortOptions = listOf("oldest" to "最早", "newest" to "最新")
                Ech0ChoiceGroup(
                    options = sortOptions,
                    selected = state.commentSort,
                    onSelect = { value ->
                        scope.launch { Ech0Store.setCommentSort(value) }
                    }
                )
                SettingDivider()
                SettingSwitchRow(
                    title = "发送评论前确认",
                    subtitle = "点击发送后再确认一次",
                    checked = state.commentConfirm
                ) { enabled ->
                    scope.launch { Ech0Store.setCommentConfirm(enabled) }
                }
                TextButton(
                    onClick = {
                        scope.launch {
                            Ech0Store.clearCommentDrafts()
                            message = "评论草稿已清除"
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp)
                ) { Text("清除评论草稿", style = MaterialTheme.typography.labelLarge) }
            }
            }

            if (groupVisible(SettingsGroup.ADVANCED, page)) {
                if (page is SettingsPage.Home) SettingsGroupHeader(SettingsGroup.ADVANCED.title)

            SettingSection("备份与迁移") {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            exportSettingsLauncher.launch(
                                "ech0-settings-${System.currentTimeMillis()}.json"
                            )
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("导出设置", maxLines = 1) }
                    OutlinedButton(
                        onClick = {
                            importSettingsLauncher.launch(arrayOf("application/json", "text/*"))
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("导入设置", maxLines = 1) }
                }
                Text(
                    "导出不包含 Token、Cookie、草稿、队列和评论邮箱。",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SettingSection("重置与清除") {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("重置设置", maxLines = 1) }
                    OutlinedButton(
                        onClick = { showLogoutConfirm = true },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) { Text("清除登录", maxLines = 1) }
                }
                Text(
                    "重置设置会保留登录、草稿、缓存和图床配置（仅关闭开关）；清除登录会退出账号并清空当前实例缓存。",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SettingSection("关于") {
                SettingSwitchRow(
                    title = "自动检查更新",
                    subtitle = "按下方间隔检查 GitHub Release；只提示，不会自动安装",
                    checked = autoCheckUpdate
                ) { enabled ->
                    autoCheckUpdate = enabled
                    scope.launch { Ech0Store.setAutoCheckAppUpdate(enabled) }
                }
                Box(Modifier.fillMaxWidth().alpha(if (autoCheckUpdate) 1f else 0.42f)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("检查间隔", style = MaterialTheme.typography.bodyMediumEmphasized)
                        val intervalOptions = listOf(24 to "24 小时", 168 to "7 天", 0 to "手动")
                        Ech0ChoiceGroup(
                            options = intervalOptions,
                            selected = state.updateCheckIntervalHours,
                            onSelect = { hours ->
                                if (autoCheckUpdate) {
                                    scope.launch { Ech0Store.setUpdateCheckIntervalHours(hours) }
                                }
                            }
                        )
                    }
                }
                Button(
                    onClick = { checkUpdateNow() },
                    enabled = !updateChecking,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    if (updateChecking) {
                        Ech0Loading(size = 18.dp, contained = true)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text("立即检查更新")
                }
                SettingDivider()
                StorageRow("当前版本", BuildConfig.VERSION_NAME)
                StorageRow(
                    "当前实例",
                    state.serverName.ifBlank { hostOf(state.baseUrl) }.ifBlank { "未配置" }
                )
                Text(
                    "升级会保留已有设置；切换实例只影响该实例相关的登录状态和缓存。",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            }

            if (settingsQuery.isNotBlank() &&
                SettingsGroup.entries.none { it.matches(settingsQuery) }
            ) {
                EmptyStateCard(
                    title = "没有匹配的设置",
                    hint = "试试“缓存”“字体”“更新”或“实例”",
                    icon = Icons.Filled.Search
                )
            }

            message?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.size(120.dp))
            }
        }
    }

    cropUri?.let { uri ->
        BackgroundCropDialog(
            uri = uri,
            aspectRatio = screenAspect,
            onDone = { path ->
                backgroundImage = path
                backgroundStyle = "custom"
                scope.launch {
                    Ech0Store.setBackgroundImage(path)
                    Ech0Store.setBackgroundStyle("custom")
                }
                cropUri = null
            },
            onDismiss = { cropUri = null }
        )
    }

    pendingBaseUrl?.let { target ->
        val oldLabel = hostOf(Ech0Store.current.baseUrl)
            .ifBlank { Ech0Store.current.baseUrl.ifBlank { "当前实例" } }
        val newLabel = hostOf(target).ifBlank { target }
        Ech0Dialog(
            title = "切换实例？",
            icon = Icons.Filled.Storage,
            text = "即将从 $oldLabel 切换到 $newLabel。\n\n" +
                "当前登录状态、Cookie 和页面缓存会被清除；" +
                "草稿和发布队列会保留，但需要切回旧实例才能发布。",
            confirmText = "切换",
            onConfirm = {
                pendingBaseUrl = null
                baseUrl = target
                saveBaseUrl(target)
            },
            dismissText = "取消",
            onDismiss = { pendingBaseUrl = null },
            onDismissRequest = { pendingBaseUrl = null }
        )
    }

    if (showNetDiagnostics) {
        Ech0Dialog(
            title = "网络诊断",
            icon = Icons.Filled.Wifi,
            onDismissRequest = {
                if (!netDiagRunning) showNetDiagnostics = false
            },
            confirmText = "重新诊断",
            confirmEnabled = !netDiagRunning,
            onConfirm = { runNetworkDiagnostics() },
            dismissText = "关闭",
            onDismiss = { showNetDiagnostics = false }
        ) {
            Column(
                Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (netDiagRunning) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Ech0Loading(size = 20.dp, contained = true)
                        Spacer(Modifier.width(8.dp))
                        Text("正在诊断…")
                    }
                }
                netDiagResults.forEach { result ->
                    Column {
                        Text(
                            result.label,
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            color = if (result.ok) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.error
                        )
                        Text(
                            result.detail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (netDiagResults.isEmpty() && !netDiagRunning) {
                    Text("暂无结果", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    if (showRequestDiagnostics) {
        Ech0Dialog(
            title = "请求诊断",
            icon = Icons.Filled.Info,
            onDismissRequest = { showRequestDiagnostics = false },
            confirmText = "清空",
            onConfirm = {
                RequestDiagnostics.clear()
                requestRecords = emptyList()
            },
            dismissText = "关闭",
            onDismiss = { showRequestDiagnostics = false }
        ) {
            Column(
                Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    "最近 ${requestRecords.size} 条请求 · 约 ${formatBytes(requestRecords.sumOf { it.bytes.toLong() })}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (requestRecords.isEmpty()) {
                    Text("还没有请求记录", style = MaterialTheme.typography.bodySmall)
                }
                requestRecords.forEach { record ->
                    Column {
                        Text(
                            "${record.method} ${record.host}${record.path}",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            buildString {
                                append(if (record.status == 0) "失败" else "HTTP ${record.status}")
                                append(" · ${record.durationMs} ms")
                                if (record.status == 0 && !record.error.isNullOrBlank()) {
                                    append(" · ${record.error}")
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (record.status in 200..299)
                                MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

    updateRelease?.let { release ->
        Ech0Dialog(
            title = "发现新版本 ${release.versionName}",
            icon = Icons.Filled.Refresh,
            text = release.notes.take(600).ifBlank {
                "当前版本 ${BuildConfig.VERSION_NAME}，可前往 GitHub 查看新版本。"
            },
            onDismissRequest = { updateRelease = null },
            confirmText = "查看",
            onConfirm = {
                if (release.htmlUrl.isNotBlank()) uriHandler.openUri(release.htmlUrl)
                updateRelease = null
            },
            dismissText = "稍后",
            onDismiss = { updateRelease = null }
        )
    }

    if (showResetConfirm) {
        Ech0Dialog(
            title = "重置所有设置？",
            icon = Icons.Filled.Refresh,
            destructive = true,
            text = "外观、阅读、网络、编辑和评论设置会恢复默认；登录状态、草稿、队列和缓存会保留。",
            onDismissRequest = { showResetConfirm = false },
            confirmText = "重置",
            onConfirm = {
                showResetConfirm = false
                scope.launch {
                    Ech0Store.resetSettings()
                    message = "设置已重置"
                    instancesRevision++
                    settingsRevision++
                }
            },
            dismissText = "取消",
            onDismiss = { showResetConfirm = false }
        )
    }

    if (showLogoutConfirm) {
        Ech0Dialog(
            title = if (state.accessToken != null) "退出登录？" else "清除登录状态？",
            icon = Icons.Filled.Logout,
            destructive = true,
            text = "会清除 Token、Cookie、点赞状态和当前实例的页面缓存；草稿与发布队列保留。",
            onDismissRequest = { showLogoutConfirm = false },
            confirmText = "确认",
            onConfirm = {
                showLogoutConfirm = false
                scope.launch {
                    runCatching { Ech0Api.logout() }
                    message = "已退出登录"
                    instancesRevision++
                }
            },
            dismissText = "取消",
            onDismiss = { showLogoutConfirm = false }
        )
    }
}

// ---------- 设置辅助 ----------

private data class StorageStats(
    val pageBytes: Long,
    val imageBytes: Long,
    val tempBytes: Long,
    val draftBytes: Long,
    val appBytes: Long,
    val freeBytes: Long,
    val totalBytes: Long,
    val lastRefreshAt: Long
)

private fun dirSize(file: File): Long = runCatching {
    if (!file.exists()) 0L
    else file.walkTopDown().filter { it.isFile }.sumOf { it.length() }
}.getOrDefault(0L)

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024 * 1024 ->
        String.format(Locale.US, "%.2f GB", bytes.toDouble() / (1024 * 1024 * 1024))
    bytes >= 1024L * 1024 ->
        String.format(Locale.US, "%.1f MB", bytes.toDouble() / (1024 * 1024))
    bytes >= 1024L ->
        String.format(Locale.US, "%.0f KB", bytes.toDouble() / 1024)
    else -> "$bytes B"
}

@Composable
private fun SettingsTopBar(
    title: String,
    onClose: () -> Unit,
    actions: (@Composable () -> Unit)? = null
) {
    OverlayTopBar(title = title, onClose = onClose, actions = actions)
}

/** 设置页统一的主操作 tonal 按钮：使用 primaryContainer，避免和未选中选项的灰底混淆 */
@Composable
private fun TonalActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    content: @Composable RowScope.() -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        contentPadding = contentPadding,
        content = content
    )
}

/** 设置页统一输入框：圆角与登录页 Field 一致，支持禁用/多行/辅助说明 */
@Composable
private fun SettingsField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    enabled: Boolean = true,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 4,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    supportingText: String? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        enabled = enabled,
        singleLine = singleLine,
        maxLines = maxLines,
        shape = MaterialTheme.shapes.large,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        supportingText = supportingText?.let { text ->
            { Text(text, style = MaterialTheme.typography.labelSmall) }
        },
        modifier = modifier
    )
}

@Composable
private fun SettingDivider() {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMediumEmphasized)
            subtitle?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onChange
        )
    }
}

@Composable
private fun ImageBedSection(
    config: ImageBedConfig,
    onConfigChange: (ImageBedConfig) -> Unit,
    tokenInput: String,
    onTokenInputChange: (String) -> Unit,
    hasSavedToken: Boolean,
    cacheDir: File
) {
    val scope = rememberCoroutineScope()
    var advanced by remember { mutableStateOf(false) }
    var showInfo by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var statusOk by remember { mutableStateOf<Boolean?>(null) }
    var testing by remember { mutableStateOf(false) }

    fun persist(next: ImageBedConfig) {
        onConfigChange(next)
        scope.launch { Ech0Store.setImageBed(next) }
    }

    SettingSection("图床上传") {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ImageBedPreset.entries.forEach { preset ->
                ImageBedPresetChip(
                    label = preset.label,
                    selected = config.preset == preset.id,
                    onClick = {
                        if (config.preset != preset.id) {
                            // 切换图床必须清空旧凭证并关闭开关，避免下一次上传用空 Token 失败
                            persist(config.withPresetDefaults(preset))
                            onTokenInputChange("")
                            status = "已切换到 ${preset.label}，请重新填写 Token 后再打开开关"
                            statusOk = null
                        }
                    }
                )
            }
        }
        SettingSwitchRow(
            title = "上传到图床",
            subtitle = "开启时图片先传到图床，图床返回图片链接；关闭时仍走实例本地存储",
            checked = config.enabled
        ) { enabled ->
            val preset = config.presetOrNull()
            val typedToken = tokenInput.trim().ifBlank { config.token }
            val blockReason = when {
                enabled && config.resolvedEndpoint().isBlank() -> "请先填写图床上传地址"
                enabled && preset.tokenRequired && typedToken.isBlank() -> "请先填写图床 Token"
                else -> null
            }
            if (blockReason != null) {
                status = blockReason
                statusOk = false
            } else {
                persist(config.copy(enabled = enabled, token = typedToken.ifBlank { config.token }))
                if (typedToken.isNotBlank()) onTokenInputChange("")
            }
        }
        if (config.presetOrNull().endpointEditable) {
            SettingsField(
                label = "上传地址（含 /api 路径）",
                value = config.endpoint,
                onChange = { onConfigChange(config.copy(endpoint = it.trim())) }
            )
        }
        SettingsField(
            label = if (hasSavedToken) "Token（已保存，留空保持不变）" else "Token",
            value = tokenInput,
            onChange = { onTokenInputChange(it.trim()) },
            visualTransformation = PasswordVisualTransformation()
        )
        if (config.albumField.isNotBlank()) {
            SettingsField(
                label = if (config.albumField == "album_id") "相册 ID（可留空）" else "相册名（可留空）",
                value = config.album,
                onChange = { if (it.length <= 60) onConfigChange(config.copy(album = it)) }
            )
        }
        TextButton(
            onClick = { advanced = !advanced },
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp)
        ) {
            Text(
                if (advanced) "收起高级参数" else "高级参数（字段名 / JSON 路径）",
                style = MaterialTheme.typography.labelLarge
            )
        }
        if (advanced) {
            ImageBedField("文件字段名", config.fileField) {
                onConfigChange(config.copy(fileField = it))
            }
            ImageBedField("认证头名称（留空不发）", config.headerName) {
                onConfigChange(config.copy(headerName = it))
            }
            ImageBedField("认证头前缀（如 Bearer 加空格）", config.headerPrefix) {
                onConfigChange(config.copy(headerPrefix = it))
            }
            ImageBedField("表单 Token 字段（留空不发）", config.formTokenField) {
                onConfigChange(config.copy(formTokenField = it))
            }
            ImageBedField("Query Token 参数（留空不发）", config.queryTokenField) {
                onConfigChange(config.copy(queryTokenField = it))
            }
            ImageBedField("相册字段名（留空不发）", config.albumField) {
                onConfigChange(config.copy(albumField = it))
            }
            SettingsField(
                label = "额外表单字段（JSON 对象）",
                value = config.extraFieldsJson,
                onChange = { if (it.length <= 400) onConfigChange(config.copy(extraFieldsJson = it)) },
                singleLine = false,
                maxLines = 3,
                supportingText = "例如 {\"strategy_id\":\"1\"}，按图床文档填写"
            )
            ImageBedField("图片地址 JSON 路径", config.urlPath) {
                onConfigChange(config.copy(urlPath = it))
            }
            ImageBedField("成功字段路径（留空不校验）", config.successPath) {
                onConfigChange(config.copy(successPath = it))
            }
            ImageBedField("成功字段值", config.successValue) {
                onConfigChange(config.copy(successValue = it))
            }
            ImageBedField("错误信息路径", config.errorPath) {
                onConfigChange(config.copy(errorPath = it))
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    scope.launch {
                        val token = tokenInput.trim().ifBlank { config.token }
                        val preset = config.presetOrNull()
                        val problem = when {
                            config.resolvedEndpoint().isBlank() -> "请填写图床上传地址"
                            preset.tokenRequired && token.isBlank() -> "请先填写图床 Token"
                            else -> null
                        }
                        if (problem != null) {
                            status = problem
                            statusOk = false
                            return@launch
                        }
                        val extraError = runCatching {
                            ImageBedClient.extraFields(config.extraFieldsJson)
                        }.exceptionOrNull()
                        if (extraError != null) {
                            status = extraError.userMessage()
                            statusOk = false
                            return@launch
                        }
                        val saved = config.copy(token = token)
                        Ech0Store.setImageBed(saved)
                        onConfigChange(saved)
                        onTokenInputChange("")
                        status = "图床设置已保存"
                        statusOk = true
                    }
                },
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("保存图床设置")
            }
            OutlinedButton(
                onClick = {
                    scope.launch {
                        val token = tokenInput.trim().ifBlank { config.token }
                        val preset = config.presetOrNull()
                        if (preset.tokenRequired && token.isBlank()) {
                            status = "请先填写图床 Token"
                            statusOk = false
                            return@launch
                        }
                        val extraError = runCatching {
                            ImageBedClient.extraFields(config.extraFieldsJson)
                        }.exceptionOrNull()
                        if (extraError != null) {
                            status = extraError.userMessage()
                            statusOk = false
                            return@launch
                        }
                        testing = true
                        status = "正在上传测试图…"
                        statusOk = null
                        val result = runCatching {
                            ImageBedClient.testUpload(cacheDir, config.copy(token = token))
                        }.rethrowCancellationLike()
                        testing = false
                        result
                            .onSuccess {
                                status = "图床可用（未登记到实例）：$it"
                                statusOk = true
                            }
                            .onFailure {
                                status = "图床测试失败：${it.userMessage()}"
                                statusOk = false
                            }
                    }
                },
                enabled = !testing,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
            ) {
                if (testing) {
                    Ech0Loading(size = 18.dp, contained = true)
                    Spacer(Modifier.width(6.dp))
                }
                Text("测试图床")
            }
        }
        status?.let { text ->
            val statusColor = when (statusOk) {
                true -> MaterialTheme.colorScheme.primary
                false -> MaterialTheme.colorScheme.error
                null -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = when (statusOk) {
                    true -> MaterialTheme.colorScheme.secondaryContainer
                    false -> MaterialTheme.colorScheme.errorContainer
                    null -> MaterialTheme.colorScheme.surfaceContainerHigh
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        when (statusOk) {
                            true -> "✓"
                            false -> "✗"
                            null -> "…"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColor
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text,
                        style = MaterialTheme.typography.bodySmall,
                        color = statusColor
                    )
                }
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextButton(
                onClick = {
                    scope.launch {
                        // 清除凭证后开关必须关闭，否则下一次上传必然失败（或变成无认证上传）
                        val cleared = config.copy(token = "", enabled = false)
                        Ech0Store.setImageBed(cleared)
                        onConfigChange(cleared)
                        onTokenInputChange("")
                        status = "已清除图床 Token，开关已关闭"
                        statusOk = true
                    }
                },
                enabled = config.token.isNotBlank() || tokenInput.isNotBlank(),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text("清除 Token", style = MaterialTheme.typography.labelLarge)
            }
            TextButton(
                onClick = {
                    scope.launch {
                        val defaults = ImageBedConfig()
                        Ech0Store.setImageBed(defaults)
                        onConfigChange(defaults)
                        onTokenInputChange("")
                        status = "已恢复默认图床设置"
                        statusOk = true
                    }
                }
            ) {
                Text("恢复默认", style = MaterialTheme.typography.labelLarge)
            }
        }
        Text(
            config.presetOrNull().hint,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary
        )
        TextButton(
            onClick = { showInfo = !showInfo },
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 8.dp)
        ) {
            Text(
                if (showInfo) "收起说明" else "使用说明",
                style = MaterialTheme.typography.labelLarge
            )
        }
        if (showInfo) {
            Text(
                "Token 用 Android Keystore 加密后只保存在本机。启用后，编辑器和离线发布队列里的图片都会先传到图床，再通过 /api/files/external 登记外链（${
                    if (localServerCaps().memberPublish) "需要登录账号" else "需要管理员账号"
                }）；删除说说只解除实例登记，不会删除图床上的原图。测试图床会在图床留下一张 1×1 测试图。",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ImageBedField(label: String, value: String, onChange: (String) -> Unit) {
    SettingsField(
        label = label,
        value = value,
        onChange = { if (it.length <= 200) onChange(it) }
    )
}

@Composable
private fun ImageBedPresetChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = MaterialTheme.shapes.small,
        color = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.ech0PressScale(interaction, pressedScale = 0.95f)
    ) {
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun StorageRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            value,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SettingsGroupHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelLargeEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp)
    )
}

@Composable
private fun SettingSection(title: String, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().ech0Enter(key = "setting_section_$title"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleSmallEmphasized,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 4.dp, top = 6.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.largeIncreased,
            colors = ech0CardColors(),
            border = ech0CardBorder()
        ) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                content()
            }
        }
    }
}

private fun settingsGroupIcon(group: SettingsGroup): androidx.compose.ui.graphics.vector.ImageVector =
    when (group) {
        SettingsGroup.ACCOUNT -> Icons.Filled.Person
        SettingsGroup.NETWORK -> Icons.Filled.Wifi
        SettingsGroup.STORAGE -> Icons.Filled.Storage
        SettingsGroup.APPEARANCE -> Icons.Filled.Palette
        SettingsGroup.CONTENT -> Icons.Filled.EditNote
        SettingsGroup.ADVANCED -> Icons.Filled.Settings
    }

/** 设置首页的分类分组：小标题 + 单卡片多行（M3 ListItem 样式，带按压反馈与入场） */
@Composable
private fun SettingsCategoryGroup(
    label: String,
    groups: List<SettingsGroup>,
    groupSummary: (SettingsGroup) -> String,
    onOpen: (SettingsGroup) -> Unit,
    startIndex: Int
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelLargeEmphasized,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
        )
        Card(
            shape = MaterialTheme.shapes.largeIncreased,
            colors = ech0CardColors(),
            border = ech0CardBorder(),
            modifier = Modifier.fillMaxWidth().ech0Enter(index = startIndex, key = "settings_section_$label")
        ) {
            Column(Modifier.fillMaxWidth()) {
                groups.forEachIndexed { index, group ->
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        )
                    }
                    SettingsListRow(
                        icon = settingsGroupIcon(group),
                        title = group.title,
                        valueText = groupSummary(group),
                        iconBadge = true,
                        chevron = true,
                        onClick = { onOpen(group) }
                    )
                }
            }
        }
    }
}

/** 分组页头部：形状徽章 + 分组标题 + 当前配置摘要 */
@Composable
private fun SettingsGroupHero(group: SettingsGroup, summary: String) {
    Row(
        Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Ech0ShapeBadge(
            icon = settingsGroupIcon(group),
            size = 52.dp,
            iconSize = 26.dp,
            shape = MaterialShapes.Cookie9Sided,
            morphFrom = MaterialShapes.Circle,
            animateOnEnter = true
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(group.title, style = MaterialTheme.typography.headlineSmallEmphasized)
            Spacer(Modifier.height(2.dp))
            Text(
                summary,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
