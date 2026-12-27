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
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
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
import top.saltfish.ech0.data.serverCapsForVersion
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
import top.saltfish.ech0.ui.common.Ech0Loading
import top.saltfish.ech0.ui.common.Ech0ShapeBadge
import top.saltfish.ech0.ui.common.ech0Enter
import top.saltfish.ech0.ui.common.ContentPadding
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

// ---------- 登录 ----------
@Composable
fun LoginScreen(onClose: () -> Unit, onLoggedIn: () -> Unit = {}) {
    val scope = rememberCoroutineScope()
    var baseUrl by remember { mutableStateOf(Ech0Store.current.baseUrl) }
    var loginMode by remember { mutableStateOf("password") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var probeVersion by remember { mutableStateOf<String?>(null) }

    // 输入实例地址后静默探测版本，提前提示该实例支持哪些账号登录/发布；探测失败不打扰
    LaunchedEffect(baseUrl) {
        val candidate = baseUrl.trim().trimEnd('/')
        val storedBase = Ech0Store.current.baseUrl.trimEnd('/')
        probeVersion = if (
            candidate.isNotBlank() &&
            candidate == storedBase &&
            Ech0Store.current.serverVersion.isNotBlank()
        ) {
            Ech0Store.current.serverVersion
        } else {
            null
        }
        if (candidate.isBlank()) return@LaunchedEffect
        delay(450)
        val hello = runCatching { Ech0Api.probeHello(candidate) }.getOrNull() ?: return@LaunchedEffect
        probeVersion = hello.version
        if (candidate == Ech0Store.current.baseUrl.trimEnd('/') && hello.version.isNotBlank()) {
            Ech0Store.setServerVersion(hello.version)
        }
    }

    Column(Modifier.fillMaxSize()) {
        OverlayTopBar("登录", onClose)
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(ContentPadding),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Ech0ShapeBadge(
                    icon = Icons.Filled.Person,
                    size = 72.dp,
                    iconSize = 34.dp,
                    shape = MaterialShapes.Cookie9Sided,
                    morphFrom = MaterialShapes.Circle,
                    animateOnEnter = true
                )
                Text("登录 Ech0", style = MaterialTheme.typography.headlineSmallEmphasized)
                Text(
                    "登录 Ech0 账号，发布说说与管理内容",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = ech0CardColors(),
                border = ech0CardBorder(),
                modifier = Modifier.fillMaxWidth().ech0Enter(index = 1, key = "login_card")
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Field("实例地址（如 https://echo.example.com）", baseUrl) { baseUrl = it }
                    probeVersion?.takeIf { it.isNotBlank() }?.let { ver ->
                        val caps = serverCapsForVersion(ver)
                        Text(
                            "Ech0 $ver · " + if (caps.memberPublish) {
                                "成员或管理员均可登录"
                            } else {
                                "仅管理员可发布，成员可登录浏览"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Ech0ChoiceGroup(
                        options = listOf("password" to "账号密码", "token" to "Access Token"),
                        selected = loginMode,
                        onSelect = { mode ->
                            if (loginMode != mode) {
                                loginMode = mode
                                message = null
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    val reduceMotion = LocalReduceMotion.current
                    AnimatedContent(
                        targetState = loginMode,
                        transitionSpec = {
                            if (reduceMotion) {
                                fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                            } else {
                                fadeIn(tween(160)) togetherWith fadeOut(tween(100))
                            }
                        },
                        label = "loginMode"
                    ) { mode ->
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (mode == "token") {
                                Field("Access Token", token, ImeAction.Done, secret = true) { token = it }
                                Text(
                                    "在 Ech0 Web 端个人设置中生成的长期 Token，仅保存在本机。",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Field("用户名", username, ImeAction.Next) { username = it }
                                Field("密码", password, ImeAction.Done, secret = true) { password = it }
                            }
                        }
                    }
                    message?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Button(
                        onClick = {
                            if (busy) return@Button
                            busy = true
                            message = null
                            scope.launch {
                                try {
                                    if (baseUrl.isBlank()) {
                                        message = "请输入实例地址"
                                        return@launch
                                    }
                                    if (loginMode == "token") {
                                        val trimmed = token.trim()
                                        if (trimmed.isBlank()) {
                                            message = "请先粘贴 Access Token"
                                            return@launch
                                        }
                                        val prevBase = Ech0Store.current.baseUrl
                                        val prevToken = Ech0Store.current.accessToken
                                        val prevExpires = Ech0Store.current.tokenExpiresAt
                                        try {
                                            Ech0Store.setBaseUrl(baseUrl)
                                            baseUrl = Ech0Store.current.baseUrl
                                            Ech0Store.setToken(
                                                trimmed,
                                                System.currentTimeMillis() / 1000 + 365 * 86400 * 10
                                            )
                                            val u = SiteStore.currentUser(force = true)
                                            Ech0Store.setUser(u.username, u.is_admin, u.avatar.orEmpty(), u.id)
                                            runCatching { SiteStore.hello(force = true) }
                                            runCatching {
                                                val s = SiteStore.settings(force = true)
                                                Ech0Store.setServerName(
                                                    s.site_title.ifBlank { s.server_name }
                                                )
                                            }
                                            onLoggedIn()
                                            onClose()
                                        } catch (e: Exception) {
                                            if (e.isCancellationLike()) return@launch
                                            // 校验失败恢复原登录态，避免误粘贴覆盖已有有效 Token
                                            val sameInstance = baseUrl.trim().trimEnd('/')
                                                .equals(prevBase.trimEnd('/'), ignoreCase = true)
                                            runCatching {
                                                Ech0Store.setToken(
                                                    if (sameInstance) prevToken else null,
                                                    if (sameInstance) prevExpires else 0
                                                )
                                            }
                                            message = e.userMessage()
                                        }
                                    } else {
                                        if (username.isBlank() || password.isBlank()) {
                                            message = "请输入用户名和密码"
                                            return@launch
                                        }
                                        Ech0Store.setBaseUrl(baseUrl)
                                        baseUrl = Ech0Store.current.baseUrl
                                        Ech0Api.login(username.trim(), password)
                                        runCatching {
                                            val s = SiteStore.settings(force = true)
                                            Ech0Store.setServerName(s.site_title.ifBlank { s.server_name })
                                        }
                                        onLoggedIn()
                                        onClose()
                                    }
                                } catch (e: Exception) {
                                    if (e.isCancellationLike()) return@launch
                                    message = e.userMessage()
                                } finally {
                                    busy = false
                                }
                            }
                        },
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (busy) {
                            Ech0Loading(
                                size = 20.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            when {
                                busy && loginMode == "token" -> "验证中…"
                                busy -> "登录中…"
                                loginMode == "token" -> "验证并登录"
                                else -> "登录"
                            },
                            style = MaterialTheme.typography.labelLargeEmphasized
                        )
                    }
                }
            }
            Spacer(Modifier.size(200.dp))
        }
    }
}

@Composable
internal fun Field(
    label: String,
    value: String,
    imeAction: ImeAction = ImeAction.Next,
    secret: Boolean = false,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        shape = MaterialTheme.shapes.large,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(imeAction = imeAction),
        visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
        modifier = Modifier.fillMaxWidth()
    )
}
