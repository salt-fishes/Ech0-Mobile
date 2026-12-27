package top.saltfish.ech0.ui.composer

import top.saltfish.ech0.ui.events.ComposerBus
import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.CancellationSignal
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.SplitButtonDefaults
import androidx.compose.material3.SplitButtonLayout
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Slider
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.math.roundToInt
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import top.saltfish.ech0.SharePayload
import top.saltfish.ech0.data.Ech0Api
import top.saltfish.ech0.data.Ech0Store
import top.saltfish.ech0.data.Echo
import top.saltfish.ech0.data.EchoExtension
import top.saltfish.ech0.data.EchoFileUpsertDto
import top.saltfish.ech0.data.EchoUpsertDto
import top.saltfish.ech0.data.FileDto
import top.saltfish.ech0.data.ImageBedRegisterException
import top.saltfish.ech0.data.MediaUploader
import top.saltfish.ech0.data.Tag
import top.saltfish.ech0.data.TagUpsertDto
import top.saltfish.ech0.ui.common.Ech0ChoiceGroup
import top.saltfish.ech0.ui.common.Ech0Dialog
import top.saltfish.ech0.ui.common.Ech0Slider
import top.saltfish.ech0.ui.common.PublishProgress
import top.saltfish.ech0.data.isCancellationLike
import top.saltfish.ech0.data.net.HttpClients
import top.saltfish.ech0.data.net.NetworkPolicy
import top.saltfish.ech0.data.net.await
import top.saltfish.ech0.data.repo.SiteStore
import top.saltfish.ech0.media.Compressor
import top.saltfish.ech0.publish.DraftFiles
import top.saltfish.ech0.publish.DraftPayload
import top.saltfish.ech0.publish.DraftUploadRegistry
import top.saltfish.ech0.publish.PendingFileDeletions
import top.saltfish.ech0.publish.PublishStore
import top.saltfish.ech0.ui.common.AppMessages
import top.saltfish.ech0.ui.common.LocalReduceMotion
import top.saltfish.ech0.ui.common.detectExtension
import top.saltfish.ech0.ui.common.formatDateTime
import top.saltfish.ech0.data.userMessage
import top.saltfish.ech0.work.PublishScheduler
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.Instant
import java.time.format.DateTimeFormatter

@Composable
fun ExtensionEditorDialog(
    initial: EchoExtension?,
    initialType: String? = null,
    onSave: (EchoExtension) -> Unit,
    onDismiss: () -> Unit
) {
    var type by remember { mutableStateOf(initialType ?: initial?.type ?: "WEBSITE") }
    var f1 by remember { mutableStateOf("") }
    var f2 by remember { mutableStateOf("") }
    var f3 by remember { mutableStateOf("") }
    var linkInput by remember { mutableStateOf(extensionPrimaryLink(initial)) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var locationError by remember { mutableStateOf<String?>(null) }

    fun applyLocation(latitude: Double, longitude: Double) {
        f2 = String.format(java.util.Locale.US, "%.6f", latitude)
        f3 = String.format(java.util.Locale.US, "%.6f", longitude)
        if (f1.isBlank()) f1 = "当前位置"
    }

    suspend fun awaitLocation(manager: LocationManager, provider: String): Location? =
        suspendCancellableCoroutine { cont ->
            val signal = CancellationSignal()
            cont.invokeOnCancellation { signal.cancel() }
            manager.getCurrentLocation(provider, signal, context.mainExecutor) { location ->
                if (cont.isActive) cont.resume(location)
            }
        }

    fun fetchLocation() {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (manager == null) {
            locationError = "设备不支持定位"
            return
        }
        val fine = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        val coarse = context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) {
            locationError = "定位权限未授予"
            return
        }
        // Android 12+ 用户可能只给「大致位置」：此时不能用 GPS provider
        val providers = buildList {
            if (fine && manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                add(LocationManager.GPS_PROVIDER)
            }
            if (manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                add(LocationManager.NETWORK_PROVIDER)
            }
            if (fine && manager.isProviderEnabled(LocationManager.PASSIVE_PROVIDER)) {
                add(LocationManager.PASSIVE_PROVIDER)
            }
        }
        if (providers.isEmpty()) {
            locationError = if (!fine) {
                "只授予了大致位置：请允许精确位置，或在系统设置里打开网络定位"
            } else {
                "请先在系统设置里打开定位"
            }
            return
        }
        locationError = "正在定位…"
        scope.launch {
            var found: Location? = null
            for (provider in providers) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    found = runCatching {
                        withTimeoutOrNull(8000) { awaitLocation(manager, provider) }
                    }.getOrNull()
                }
                if (found == null) {
                    found = runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
                }
                if (found != null) break
            }
            if (found != null) {
                applyLocation(found.latitude, found.longitude)
                locationError = null
            } else {
                locationError = "定位超时：请到开阔处或打开 Wi-Fi/移动网络后重试"
            }
        }
    }

    val locationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) fetchLocation() else locationError = "定位权限被拒绝"
    }

    fun requestLocation() {
        val fine = context.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        val coarse = context.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED
        if (fine || coarse) fetchLocation()
        else locationPermission.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    var detectedHint by remember { mutableStateOf<String?>(null) }

    // 回填：切换卡片类型时用已有内容填充；检测链接后直接写字段，不能再触发回填
    fun backfill(t: String) {
        val matched = initial?.takeIf { it.type == t }
        val p = matched?.payload
        linkInput = extensionPrimaryLink(matched)
        f1 = when (t) {
            "MUSIC" -> p?.get("url")?.toString()?.trim('"').orEmpty()
            "VIDEO" -> p?.get("videoId")?.toString()?.trim('"').orEmpty()
            "GITHUBPROJ" -> p?.get("repoUrl")?.toString()?.trim('"').orEmpty()
            "WEBSITE" -> p?.get("site")?.toString()?.trim('"').orEmpty()
            "LOCATION" -> p?.get("placeholder")?.toString()?.trim('"').orEmpty()
            "TWEET" -> p?.get("url")?.toString()?.trim('"').orEmpty()
            else -> ""
        }
        f2 = when (t) {
            "WEBSITE" -> p?.get("title")?.toString()?.trim('"').orEmpty()
            "LOCATION" -> p?.get("latitude")?.toString().orEmpty()
            "TWEET" -> p?.get("username")?.toString()?.trim('"').orEmpty()
            else -> ""
        }
        f3 = when (t) {
            "LOCATION" -> p?.get("longitude")?.toString().orEmpty()
            "TWEET" -> p?.get("statusId")?.toString()?.trim('"').orEmpty()
            else -> ""
        }
    }
    LaunchedEffect(Unit) { backfill(type) }

    fun applyDetected(ext: EchoExtension) {
        val p = ext.payload
        type = ext.type
        f1 = when (ext.type) {
            "MUSIC" -> p?.get("url")?.toString()?.trim('"').orEmpty()
            "VIDEO" -> p?.get("videoId")?.toString()?.trim('"').orEmpty()
            "GITHUBPROJ" -> p?.get("repoUrl")?.toString()?.trim('"').orEmpty()
            "WEBSITE" -> p?.get("site")?.toString()?.trim('"').orEmpty()
            "LOCATION" -> p?.get("placeholder")?.toString()?.trim('"').orEmpty()
            "TWEET" -> p?.get("url")?.toString()?.trim('"').orEmpty()
            else -> f1
        }
        f2 = when (ext.type) {
            "WEBSITE" -> p?.get("title")?.toString()?.trim('"').orEmpty()
            "LOCATION" -> p?.get("latitude")?.toString().orEmpty()
            "TWEET" -> p?.get("username")?.toString()?.trim('"').orEmpty()
            else -> ""
        }
        f3 = when (ext.type) {
            "LOCATION" -> p?.get("longitude")?.toString().orEmpty()
            "TWEET" -> p?.get("statusId")?.toString()?.trim('"').orEmpty()
            else -> ""
        }
        detectedHint = "已识别为" + when (ext.type) {
            "GITHUBPROJ" -> "GitHub 仓库"
            "VIDEO" -> "视频"
            "MUSIC" -> "音乐"
            "WEBSITE" -> "网站"
            "LOCATION" -> "位置"
            "TWEET" -> "X 推文"
            else -> ext.type
        }
    }

    fun detectFromLink(raw: String) {
        val text = raw.trim()
        if (!text.startsWith("http://") && !text.startsWith("https://")) return
        val host = runCatching { java.net.URI(text).host.orEmpty() }.getOrDefault("")
        // b23.tv 短链需要跟随跳转才能拿到 BV 号
        if (host.equals("b23.tv", ignoreCase = true)) {
            scope.launch {
                val finalUrl = runCatching {
                    HttpClients.thirdParty.newCall(
                        okhttp3.Request.Builder().url(text).get().build()
                    ).await().use { it.request.url.toString() }
                }.getOrNull()
                val ext = finalUrl?.let { detectExtension(it) }
                if (ext != null && linkInput.trim() == text) {
                    linkInput = text
                    applyDetected(ext)
                }
            }
            return
        }
        val ext = detectExtension(text) ?: run {
            val coords = parseLatLng(text)
            when {
                coords != null && isMapHost(host) -> EchoExtension(
                    "LOCATION",
                    buildJsonObject {
                        put("placeholder", "地图位置")
                        put("latitude", coords.first)
                        put("longitude", coords.second)
                    }
                )
                host.isNotBlank() -> EchoExtension(
                    "WEBSITE",
                    buildJsonObject {
                        put("site", text)
                        put("title", host)
                    }
                )
                else -> return
            }
        }
        linkInput = text
        applyDetected(ext)
    }

    val labels: Triple<String, String?, String?> = when (type) {
        "MUSIC" -> Triple("音乐链接", null, null)
        "VIDEO" -> Triple("视频 ID（B站 BV 号 / YouTube ID）", null, null)
        "GITHUBPROJ" -> Triple("仓库地址", null, null)
        "WEBSITE" -> Triple("网址", "标题", null)
        "LOCATION" -> Triple("地点名", "纬度", "经度")
        "TWEET" -> Triple("推文链接", "用户名", "Status ID")
        else -> Triple("", null, null)
    }

    fun currentExtension(): EchoExtension {
        val payload = when (type) {
            "MUSIC" -> buildJsonObject { put("url", f1.trim()) }
            "VIDEO" -> buildJsonObject { put("videoId", f1.trim()) }
            "GITHUBPROJ" -> buildJsonObject { put("repoUrl", f1.trim()) }
            "WEBSITE" -> buildJsonObject {
                put("site", f1.trim())
                put("title", f2.trim().ifBlank { f1.trim() })
            }
            "LOCATION" -> buildJsonObject {
                put("placeholder", f1.trim())
                put("latitude", f2.trim().toDoubleOrNull() ?: 0.0)
                put("longitude", f3.trim().toDoubleOrNull() ?: 0.0)
            }
            "TWEET" -> buildJsonObject {
                put("url", f1.trim())
                put("username", f2.trim())
                put("statusId", f3.trim())
            }
            else -> buildJsonObject { }
        }
        return EchoExtension(type = type, payload = payload)
    }

    Ech0Dialog(
        title = "扩展卡片",
        icon = Icons.Filled.Widgets,
        onDismissRequest = onDismiss,
        confirmText = "保存",
        onConfirm = { onSave(currentExtension()) },
        dismissText = "取消",
        onDismiss = onDismiss
    ) {
        Column(
            Modifier
                .heightIn(max = 520.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
                OutlinedTextField(
                    value = linkInput,
                    onValueChange = { input ->
                        linkInput = input
                        detectedHint = null
                        if (input.isNotBlank()) detectFromLink(input)
                    },
                    label = { Text("粘贴链接，自动识别") },
                    placeholder = { Text("https://…") },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "支持 GitHub / B 站 / YouTube / 网易云 / QQ 音乐 / X 推文 / 地图 / 网站",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Ech0ChoiceGroup(
                    options = listOf(
                        "WEBSITE" to "网站",
                        "VIDEO" to "视频",
                        "MUSIC" to "音乐",
                        "GITHUBPROJ" to "GitHub",
                        "LOCATION" to "位置",
                        "TWEET" to "推文"
                    ),
                    selected = type,
                    onSelect = { t ->
                        backfill(t)
                        type = t
                        detectedHint = null
                    }
                )
                detectedHint?.let {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            it,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = f1,
                    onValueChange = { f1 = it },
                    label = { Text(labels.first) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                )
                labels.second?.let {
                    OutlinedTextField(
                        value = f2,
                        onValueChange = { f2 = it },
                        label = { Text(it) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                labels.third?.let {
                    OutlinedTextField(
                        value = f3,
                        onValueChange = { f3 = it },
                        label = { Text(it) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (type == "LOCATION") {
                    TextButton(onClick = { requestLocation() }) {
                        Icon(
                            Icons.Filled.MyLocation,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("使用当前位置")
                    }
                    locationError?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
        }
    }
}

// ---------- 链接识别辅助 ----------

private fun extensionPrimaryLink(ext: EchoExtension?): String {
    val payload = ext?.payload ?: return ""
    fun str(key: String): String =
        runCatching { payload[key]?.toString()?.trim('"').orEmpty() }.getOrDefault("")
    return when (ext.type.uppercase()) {
        "GITHUBPROJ" -> str("repoUrl")
        "MUSIC" -> str("url")
        "VIDEO" -> {
            val id = str("videoId")
            when {
                id.startsWith("BV", ignoreCase = true) -> "https://www.bilibili.com/video/$id"
                id.isNotBlank() -> "https://www.youtube.com/watch?v=$id"
                else -> ""
            }
        }
        "TWEET" -> str("url")
        "WEBSITE" -> str("site")
        "LOCATION" -> {
            val lat = str("latitude")
            val lng = str("longitude")
            if (lat.isNotBlank() && lng.isNotBlank() && lat != "0.0" && lng != "0.0") {
                "https://www.openstreetmap.org/?mlat=$lat&mlon=$lng#map=16/$lat/$lng"
            } else ""
        }
        else -> ""
    }
}

private fun parseLatLng(text: String): Pair<Double, Double>? {
    val match = Regex("""(-?\d{1,3}(?:\.\d+)?)\s*[,，]\s*(-?\d{1,3}(?:\.\d+)?)""")
        .find(text) ?: return null
    val lat = match.groupValues[1].toDoubleOrNull() ?: return null
    val lng = match.groupValues[2].toDoubleOrNull() ?: return null
    if (lat !in -90.0..90.0 || lng !in -180.0..180.0) return null
    return lat to lng
}

private fun isMapHost(host: String): Boolean {
    val h = host.lowercase(java.util.Locale.ROOT)
    return listOf(
        "maps.google.", "google.com", "google.cn",
        "amap.com", "openstreetmap.org", "maps.apple.com",
        "map.baidu.com", "map.qq.com"
    ).any { h == it || h.endsWith(".$it") || h.contains(it) }
}

// ---------- 上传画质 ----------
