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
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Button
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
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.toShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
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
import top.saltfish.ech0.ui.common.Avatar
import top.saltfish.ech0.ui.common.ConfirmDialog
import top.saltfish.ech0.ui.common.ContentPadding
import top.saltfish.ech0.ui.common.Ech0AnimatedText
import top.saltfish.ech0.ui.common.Ech0ChoiceGroup
import top.saltfish.ech0.ui.common.Ech0ButtonGroup
import top.saltfish.ech0.ui.common.Ech0ShapeBadge
import top.saltfish.ech0.ui.common.Ech0Slider
import top.saltfish.ech0.ui.common.Ech0TopPill
import top.saltfish.ech0.ui.common.ech0Enter
import top.saltfish.ech0.ui.common.ech0PressScale
import top.saltfish.ech0.ui.common.EmptyStateCard
import top.saltfish.ech0.ui.common.LocalReduceMotion
import top.saltfish.ech0.ui.common.M3Easing
import top.saltfish.ech0.ui.common.OverlayTopBar
import top.saltfish.ech0.ui.common.ProfileAvatar
import top.saltfish.ech0.ui.common.SettingsListRow
import top.saltfish.ech0.ui.common.ech0CardBorder
import top.saltfish.ech0.ui.common.ech0CardColors
import top.saltfish.ech0.ui.common.ech0InsetColor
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


internal enum class SettingsGroup(val title: String, val keywords: List<String>) {
    ACCOUNT(
        "账号与实例",
        listOf(
            "账号", "实例", "地址", "服务器", "站点", "登录", "token", "版本", "连接",
            "过期", "退出", "cookie", "多实例", "保存实例", "切换",
            "account", "login", "password", "instance", "user"
        )
    ),
    NETWORK(
        "网络与流量",
        listOf(
            "网络", "流量", "连接", "延迟", "低流量", "wifi", "Wi-Fi", "测试", "省流",
            "慢速", "预加载", "刷新间隔", "诊断", "仅", "上传", "播放",
            "请求", "代理", "ua", "user-agent", "超时",
            "network", "proxy", "offline", "timeout", "data saver"
        )
    ),
    STORAGE(
        "缓存与存储",
        listOf(
            "缓存", "存储", "清理", "空间", "草稿", "图片", "临时", "磁盘", "上限", "自动清理",
            "图床", "superbed", "外链", "上传", "相册", "token",
            "cache", "storage", "image bed", "imagebed", "clean", "disk"
        )
    ),
    APPEARANCE(
        "阅读与外观",
        listOf(
            "阅读", "字号", "字体", "外观", "主题", "颜色", "背景", "模糊", "取色", "深色",
            "行距", "代码", "链接", "gif", "视频", "相对时间", "纯黑", "amoled", "对比",
            "动画", "状态栏", "图标", "暗化",
            "font", "theme", "color", "background", "dark", "accent", "animation"
        )
    ),
    CONTENT(
        "编辑与评论",
        listOf(
            "编辑", "评论", "草稿", "图片质量", "发布", "身份", "昵称", "邮箱", "压缩",
            "布局", "私密", "标签", "并发", "重试", "确认", "exif", "排序",
            "格式", "webp", "jpg", "png", "裁剪", "旋转",
            "edit", "comment", "image", "quality", "format", "layout", "upload"
        )
    ),
    ADVANCED(
        "高级与关于",
        listOf(
            "高级", "关于", "更新", "版本", "重置", "自动检查", "导出", "导入", "清除登录",
            "恢复", "设置",
            "update", "about", "export", "import", "reset", "version"
        )
    );

    fun matches(query: String): Boolean =
        query.isBlank() || title.contains(query, ignoreCase = true) ||
            keywords.any { it.contains(query, ignoreCase = true) }
}

internal sealed interface SettingsPage {
    data object Home : SettingsPage
    data class Group(val group: SettingsGroup) : SettingsPage
}

internal val BackgroundPresets = listOf(
    "default" to "默认",
    "paper" to "纸张",
    "mist" to "薄雾",
    "dusk" to "暮色"
)

internal val AccentPresets = listOf(
    0xFF0B57D0L to "蓝",
    0xFF00696DL to "青",
    0xFF6750A4L to "紫",
    0xFF8B5000L to "琥珀",
    0xFF9C4146L to "红",
    0xFF3F6212L to "绿"
)

// ---------- 我的 ----------

@Composable
fun MeScreen(nav: AppNav) {
    val state = Ech0Store.current
    var queueCount by remember { mutableStateOf(0) }
    var draftCount by remember { mutableStateOf(0) }
    LaunchedEffect(PublishBus.tick) {
        runCatching {
            queueCount = PublishStore.queue().count { it.state != "done" }
            draftCount = PublishStore.drafts().size
        }
    }

    val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val scrollState = rememberScrollState()
    val compactTopBar by remember { derivedStateOf { scrollState.value > 64 } }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = ContentPadding)
                .padding(top = statusTop + 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MeHeroHeader(
                username = state.username,
                avatarUrl = state.avatarUrl,
                instance = state.serverName.ifBlank { hostOf(state.baseUrl) }
                    .ifBlank { "未配置实例" },
                onSettings = nav.openSettings
            )
            val loggedIn = state.username.isNotBlank()

            if (!loggedIn) {
                // 整卡可点的登录入口（游客最该点的东西最显眼）
                val loginInteraction = remember { MutableInteractionSource() }
                Card(
                    onClick = nav.openLogin,
                    interactionSource = loginInteraction,
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = ech0CardColors(),
                    border = ech0CardBorder(),
                    modifier = Modifier.fillMaxWidth().ech0Enter(key = "me_login").ech0PressScale(
                        loginInteraction,
                        pressedScale = 0.98f
                    )
                ) {
                    ListItem(
                        headlineContent = { Text("登录 Ech0", style = MaterialTheme.typography.titleMediumEmphasized) },
                        supportingContent = {
                            Text(
                                if (state.baseUrl.isBlank()) "先连接实例，再登录你的账号"
                                else "登录后可发布说说、管理草稿与队列"
                            )
                        },
                        leadingContent = {
                            Ech0ShapeBadge(
                                icon = Icons.Filled.Person,
                                size = 52.dp,
                                iconSize = 28.dp,
                                shape = MaterialShapes.Cookie4Sided
                            )
                        },
                        trailingContent = {
                            Icon(
                                Icons.Filled.ChevronRight, contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                    )
                }
                if (state.baseUrl.isBlank()) {
                    EmptyStateCard(
                        icon = Icons.Filled.Public,
                        title = "还没有连接实例",
                        hint = "填入自建站点地址后即可登录",
                        actionText = "填写实例地址",
                        onAction = nav.openSetup
                    )
                }
            } else {
                // 紧凑账号概览：草稿 / 待发 / 实例，全部来自本地已有数据
                AccountOverviewCard(
                    draftCount = draftCount,
                    queueCount = queueCount,
                    instance = hostOf(state.baseUrl).ifBlank { state.serverName.ifBlank { "未配置" } },
                    onDrafts = nav.openDrafts,
                    onQueue = nav.openQueue,
                    onAccount = nav.openAccountSettings
                )
            }

            // 内容分组：草稿箱 / 发布队列
            MeGroupLabel("内容")
            Card(
                shape = MaterialTheme.shapes.largeIncreased,
                colors = ech0CardColors(),
                border = ech0CardBorder(),
                modifier = Modifier.fillMaxWidth().ech0Enter(index = 1, key = "me_content_card")
            ) {
                Column {
                    SettingsListRow(
                        icon = Icons.AutoMirrored.Filled.Notes,
                        title = "草稿箱",
                        iconBadge = true,
                        valueText = if (draftCount > 0) "$draftCount 篇" else "暂无草稿",
                        chevron = true,
                        onClick = nav.openDrafts
                    )
                    MeMenuDivider()
                    SettingsListRow(
                        icon = Icons.Filled.Schedule,
                        title = "发布队列",
                        iconBadge = true,
                        valueText = if (queueCount > 0) "待发 $queueCount 条" else "无待发",
                        chevron = true,
                        onClick = nav.openQueue
                    )
                }
            }

            // 系统分组：账号与实例 / 设置 / 关于
            MeGroupLabel("系统")
            Card(
                shape = MaterialTheme.shapes.largeIncreased,
                colors = ech0CardColors(),
                border = ech0CardBorder(),
                modifier = Modifier.fillMaxWidth().ech0Enter(index = 2, key = "me_system_card")
            ) {
                Column {
                    if (loggedIn) {
                        SettingsListRow(
                            icon = Icons.Filled.ManageAccounts,
                            title = "账号与实例",
                            iconBadge = true,
                            chevron = true,
                            onClick = nav.openAccountSettings
                        )
                        MeMenuDivider()
                    }
                    SettingsListRow(
                        icon = Icons.Filled.Settings,
                        title = "设置",
                        iconBadge = true,
                        chevron = true,
                        onClick = nav.openSettings
                    )
                    MeMenuDivider()
                    SettingsListRow(
                        icon = Icons.Filled.Info,
                        title = "关于",
                        iconBadge = true,
                        chevron = true,
                        onClick = nav.openAbout
                    )
                }
            }

            Spacer(Modifier.height(dockContentPadding()))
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
            MeCompactTopBar(
                username = state.username,
                avatarUrl = state.avatarUrl,
                onSettings = nav.openSettings
            )
        }
    }
}

@Composable
private fun MeGroupLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLargeEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, top = 6.dp)
    )
}

@Composable
private fun MeMenuDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 72.dp, end = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    )
}

@Composable
private fun AccountOverviewCard(
    draftCount: Int,
    queueCount: Int,
    instance: String,
    onDrafts: () -> Unit,
    onQueue: () -> Unit,
    onAccount: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.largeIncreased,
        colors = ech0CardColors(),
        border = ech0CardBorder(),
        modifier = Modifier.fillMaxWidth().ech0Enter(key = "me_overview")
    ) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OverviewMetric("$draftCount", "草稿", Modifier.weight(1f), onClick = onDrafts)
            VerticalDivider(
                modifier = Modifier.height(30.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            )
            OverviewMetric("$queueCount", "待发", Modifier.weight(1f), onClick = onQueue)
            VerticalDivider(
                modifier = Modifier.height(30.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            )
            OverviewMetric(instance, "实例", Modifier.weight(1.25f), compact = true, onClick = onAccount)
        }
    }
}

@Composable
private fun OverviewMetric(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .ech0PressScale(interaction, pressedScale = 0.94f)
            .clickable(interactionSource = interaction, indication = LocalIndication.current, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Ech0AnimatedText(
            text = value,
            style = if (compact) MaterialTheme.typography.titleSmallEmphasized
            else MaterialTheme.typography.titleLargeEmphasized,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(
            label,
            style = MaterialTheme.typography.labelSmallEmphasized,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MeHeroHeader(
    username: String,
    avatarUrl: String,
    instance: String,
    onSettings: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .ech0Enter(key = "me_hero")
            .padding(top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileAvatar(name = username.ifBlank { "访客" }, avatarUrl = avatarUrl, size = 44.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("我的", style = MaterialTheme.typography.headlineSmallEmphasized)
            Spacer(Modifier.height(2.dp))
            Text(
                if (username.isBlank()) "未登录 · $instance" else "@$username · $instance",
                style = MaterialTheme.typography.labelMediumEmphasized,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Ech0TopPill(color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.9f)) {
            IconButton(onClick = onSettings) {
                Icon(Icons.Filled.Settings, contentDescription = "设置")
            }
        }
    }
}

@Composable
private fun MeCompactTopBar(
    username: String,
    avatarUrl: String,
    onSettings: () -> Unit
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
                    Modifier.padding(start = 6.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProfileAvatar(
                        name = username.ifBlank { "访客" },
                        avatarUrl = avatarUrl,
                        size = 24.dp
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("我的", style = MaterialTheme.typography.titleSmallEmphasized, maxLines = 1)
                }
            }
            Spacer(Modifier.weight(1f))
            Ech0TopPill(color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.82f)) {
                IconButton(onClick = onSettings) {
                    Icon(Icons.Filled.Settings, contentDescription = "设置")
                }
            }
        }
    }
}
