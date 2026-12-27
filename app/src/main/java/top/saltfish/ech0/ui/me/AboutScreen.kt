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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.OutlinedTextField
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
import top.saltfish.ech0.ui.common.ech0Enter
import top.saltfish.ech0.ui.common.Ech0ChoiceGroup
import top.saltfish.ech0.ui.common.Ech0ButtonGroup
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

// ---------- 关于 ----------

@Composable
fun AboutScreen(onClose: () -> Unit) {
    var hello by remember { mutableStateOf<top.saltfish.ech0.data.Hello?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var showTech by remember { mutableStateOf(false) }
    var showChangelog by remember { mutableStateOf(false) }
    var checkingUpdate by remember { mutableStateOf(false) }
    var updateText by remember { mutableStateOf<String?>(null) }
    var releaseToShow by remember { mutableStateOf<AppRelease?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        runCatching { hello = SiteStore.hello() }
            .rethrowCancellationLike()
            .onFailure { error = it.userMessage() }
    }
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current

    Column(Modifier.fillMaxSize()) {
        OverlayTopBar("关于", onClose)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = ContentPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 应用标识
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = ech0CardColors(),
                border = ech0CardBorder(),
                modifier = Modifier.fillMaxWidth().ech0Enter(key = "about_app")
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(top.saltfish.ech0.R.drawable.ic_tree_logo),
                        contentDescription = null,
                        modifier = Modifier.size(72.dp)
                    )
                    Text("Ech0 Mobile", style = MaterialTheme.typography.titleLargeEmphasized)
                    Text(
                        "v${BuildConfig.VERSION_NAME} · Material 3 Expressive",
                        style = MaterialTheme.typography.labelMediumEmphasized,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "自托管说说平台的全功能 Android 客户端",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 实例信息
            Card(
                shape = MaterialTheme.shapes.largeIncreased,
                colors = ech0CardColors(),
                border = ech0CardBorder(),
                modifier = Modifier.fillMaxWidth().ech0Enter(index = 1, key = "about_instance")
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "实例信息",
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        color = MaterialTheme.colorScheme.primary
                    )
                    val h = hello
                    if (h != null) {
                        AboutLine("实例", Ech0Api.base())
                        AboutLine("版本", "Ech0 ${h.version} (${h.commit.take(7)})")
                        AboutLine("作者", h.author)
                        AboutLine("许可", h.license)
                    } else {
                        Text(
                            error ?: "连接实例中…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 开源与链接
            Card(
                shape = MaterialTheme.shapes.largeIncreased,
                colors = ech0CardColors(),
                border = ech0CardBorder(),
                modifier = Modifier.fillMaxWidth().ech0Enter(index = 2, key = "about_links")
            ) {
                Column(Modifier.fillMaxWidth().padding(0.dp)) {
                    val repo = "https://github.com/$DefaultGitHubRepo"
                    SettingsListRow(
                        icon = Icons.Filled.Refresh,
                        title = "检查更新",
                        iconBadge = true,
                        valueText = if (checkingUpdate) "检查中…" else "当前 v${BuildConfig.VERSION_NAME}",
                        chevron = true,
                        onClick = {
                            if (!checkingUpdate) {
                                checkingUpdate = true
                                updateText = null
                                scope.launch {
                                    UpdateChecker.check(DefaultGitHubRepo).fold(
                                        onSuccess = { release ->
                                            if (release != null) {
                                                releaseToShow = release
                                            } else {
                                                updateText = "已是最新版本 v${BuildConfig.VERSION_NAME}"
                                            }
                                        },
                                        onFailure = { updateText = it.userMessage() }
                                    )
                                    checkingUpdate = false
                                }
                            }
                        }
                    )
                    top.saltfish.ech0.ui.common.SettingsListRow(
                        icon = Icons.Filled.Public,
                        title = "Ech0 Mobile 项目",
                        iconBadge = true,
                        valueText = "GitHub",
                        chevron = true,
                        onClick = { runCatching { uriHandler.openUri(repo) } }
                    )
                    top.saltfish.ech0.ui.common.SettingsListRow(
                        icon = Icons.Filled.AdminPanelSettings,
                        title = "开源许可",
                        iconBadge = true,
                        valueText = "AGPL-3.0",
                        chevron = true,
                        onClick = { runCatching { uriHandler.openUri("https://www.gnu.org/licenses/agpl-3.0.html") } }
                    )
                    top.saltfish.ech0.ui.common.SettingsListRow(
                        icon = Icons.Filled.Info,
                        title = "更新记录",
                        iconBadge = true,
                        valueText = "GitHub Release",
                        chevron = true,
                        onClick = { showChangelog = true }
                    )
                    updateText?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // 技术栈：默认收起，避免 About 首屏全是开发者信息
            Card(
                shape = MaterialTheme.shapes.largeIncreased,
                colors = ech0CardColors(),
                border = ech0CardBorder(),
                modifier = Modifier.fillMaxWidth().ech0Enter(index = 3, key = "about_tech")
            ) {
                Column(Modifier.fillMaxWidth()) {
                    SettingsListRow(
                        icon = Icons.Filled.Settings,
                        title = "技术栈与构建信息",
                        iconBadge = true,
                        valueText = if (showTech) "收起" else "Jetpack Compose · OkHttp",
                        chevron = !showTech,
                        onClick = { showTech = !showTech }
                    )
                    if (showTech) {
                        Column(
                            Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AboutLine("UI", "Jetpack Compose · Material 3 Expressive")
                            AboutLine("网络", "OkHttp · Coil")
                            AboutLine("存储", "DataStore · 磁盘缓存")
                            AboutLine("后台", "WorkManager 发布队列")
                        }
                    }
                }
            }
            Spacer(Modifier.size(40.dp))
        }
    }

    if (showChangelog) {
        AppChangelogDialog { showChangelog = false }
    }
    releaseToShow?.let { release ->
        AppReleaseSheet(
            release = release,
            currentVersion = BuildConfig.VERSION_NAME,
            onDismiss = { releaseToShow = null }
        )
    }
}

@Composable
private fun AboutLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(
            label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(56.dp)
        )
        Text(
            value,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f)
        )
    }
}
