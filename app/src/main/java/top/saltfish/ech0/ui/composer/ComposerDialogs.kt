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
import androidx.compose.material.icons.filled.Check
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

internal fun layoutLabel(value: String): String =
    layoutOptions.firstOrNull { it.first == value }?.second ?: value

@Composable
private fun LayoutPreview(value: String, selected: Boolean) {
    val tint = if (selected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.size(54.dp, 38.dp)) {
        val gap = 2.dp.toPx()
        val radius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        val alpha = if (selected) 0.85f else 0.40f
        fun block(x: Float, y: Float, bw: Float, bh: Float, a: Float = alpha) {
            drawRoundRect(tint.copy(alpha = a), Offset(x, y), Size(bw, bh), radius)
        }
        when (value) {
            "waterfall" -> {
                val cw = (size.width - gap) / 2f
                block(0f, 0f, cw, size.height * 0.58f)
                block(0f, size.height * 0.58f + gap, cw, size.height * 0.42f - gap)
                block(cw + gap, 0f, cw, size.height * 0.36f)
                block(cw + gap, size.height * 0.36f + gap, cw, size.height * 0.64f - gap)
            }
            "grid" -> {
                val cw = (size.width - 2 * gap) / 3f
                val ch = (size.height - gap) / 2f
                for (col in 0..2) for (row in 0..1) {
                    block(col * (cw + gap), row * (ch + gap), cw, ch)
                }
            }
            "horizontal" -> {
                val cw = (size.width - 2 * gap) / 3f
                for (col in 0..2) block(col * (cw + gap), 0f, cw, size.height)
            }
            "carousel" -> {
                block(0f, 0f, size.width, size.height * 0.82f)
                for (i in 0..2) {
                    drawCircle(
                        tint.copy(alpha = if (i == 0) 0.85f else 0.30f),
                        radius = 1.2.dp.toPx(),
                        center = Offset(
                            size.width / 2f + (i - 1) * 7.dp.toPx(),
                            size.height * 0.94f
                        )
                    )
                }
            }
            "stack" -> {
                block(size.width * 0.10f, 0f, size.width * 0.90f, size.height * 0.78f)
                block(0f, size.height * 0.22f, size.width * 0.90f, size.height * 0.78f)
            }
            else -> {
                block(0f, 0f, size.width, size.height, 0.18f)
                drawLine(
                    tint.copy(alpha = 0.65f),
                    Offset(size.width * 0.22f, size.height * 0.78f),
                    Offset(size.width * 0.78f, size.height * 0.22f),
                    1.5.dp.toPx()
                )
            }
        }
    }
}

@Composable
fun LayoutPickerDialog(current: String = "waterfall", onPick: (String) -> Unit) {
    Ech0Dialog(
        title = "图片布局",
        onDismissRequest = {},
        dismissText = null,
        confirmText = null
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            layoutOptions.forEach { (value, label) ->
                Surface(
                    onClick = { onPick(value) },
                    shape = MaterialTheme.shapes.large,
                    color = if (value == current) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = if (value == current) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LayoutPreview(value, selected = value == current)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            label,
                            style = if (value == current) MaterialTheme.typography.bodyLargeEmphasized
                            else MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        if (value == current) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = "当前布局",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------- 扩展卡编辑（6 种，payload 字段对照 web/src/typings/echo.d.ts） ----------


@Composable
fun QualityPickerDialog(
    currentQuality: Int,
    currentMode: String,
    currentFormat: String,
    onPick: (mode: String, quality: Int, format: String) -> Unit
) {
    var mode by remember { mutableStateOf(currentMode) }
    var quality by remember { mutableStateOf(currentQuality) }
    var format by remember { mutableStateOf(currentFormat) }
    var qualityMenu by remember { mutableStateOf(false) }
    var formatMenu by remember { mutableStateOf(false) }
    var customQuality by remember {
        mutableIntStateOf(
            if (currentMode == "custom" && currentQuality in 1..100) currentQuality else 60
        )
    }
    val qualityLabel = when (mode) {
        "original" -> "原图"
        "compressed" -> "压缩 · 30%"
        else -> "自定义 · $quality%"
    }
    val formatLabel = when (format) {
        "jpeg" -> "JPG"
        "png" -> "PNG"
        "auto" -> "原格式"
        else -> "WebP"
    }

    Ech0Dialog(
        title = "图片画质与格式",
        onDismissRequest = { onPick(mode, quality, format) },
        confirmText = "完成",
        onConfirm = { onPick(mode, quality, format) },
        dismissText = null
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { qualityMenu = true }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("画质", modifier = Modifier.weight(1f))
                    Text(qualityLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Icon(Icons.Filled.ChevronRight, contentDescription = null)
                }
                DropdownMenu(
                    expanded = qualityMenu,
                    onDismissRequest = { qualityMenu = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("压缩") },
                        onClick = {
                            mode = "compressed"
                            quality = 30
                            qualityMenu = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("原图") },
                        onClick = {
                            mode = "original"
                            quality = 0
                            qualityMenu = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("自定义") },
                        onClick = {
                            mode = "custom"
                            quality = customQuality.coerceIn(1, 100)
                            qualityMenu = false
                        }
                    )
                }
            }

            if (mode == "custom") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "压缩比例",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "$quality%",
                        style = MaterialTheme.typography.labelMediumEmphasized
                    )
                }
                Ech0Slider(
                    value = quality.toFloat(),
                    onValueChange = {
                        quality = it.roundToInt().coerceIn(1, 100)
                        customQuality = quality
                    },
                    valueRange = 1f..100f
                )
            }

            HorizontalDivider()

            Box {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { formatMenu = true }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("格式", modifier = Modifier.weight(1f))
                    Text(formatLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Icon(Icons.Filled.ChevronRight, contentDescription = null)
                }
                DropdownMenu(
                    expanded = formatMenu,
                    onDismissRequest = { formatMenu = false }
                ) {
                    listOf(
                        "webp" to "WebP",
                        "jpeg" to "JPG",
                        "png" to "PNG",
                        "auto" to "原格式"
                    ).forEach { (value, label) ->
                        DropdownMenuItem(
                            text = { Text(label) },
                            onClick = {
                                format = value
                                formatMenu = false
                            }
                        )
                    }
                }
            }
        }
    }
}

// ---------- 补记时间 ----------

@Composable
fun TimeOverrideDialog(initial: Long? = null, onPick: (Long?) -> Unit) {
    val zone = ZoneId.systemDefault()
    var selected by remember(initial) {
        mutableStateOf(
            initial?.let { LocalDateTime.ofInstant(Instant.ofEpochSecond(it), zone) }
                ?: LocalDateTime.now()
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val dateFormat = remember { DateTimeFormatter.ofPattern("yyyy 年 M 月 d 日") }
    val timeFormat = remember { DateTimeFormatter.ofPattern("HH:mm") }

    Ech0Dialog(
        title = "补记时间",
        icon = Icons.Filled.Schedule,
        onDismissRequest = { onPick(initial) },
        confirmText = "确定",
        onConfirm = { onPick(selected.atZone(zone).toEpochSecond()) },
        dismissText = "清除补记",
        onDismiss = { onPick(null) }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                "补记 = 修改这条说说的发布时间，会按你选择的日期和时间发布。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                onClick = { showDatePicker = true },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(dateFormat.format(selected), style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.weight(1f))
                    Text("选择日期", style = MaterialTheme.typography.labelSmallEmphasized)
                }
            }
            Surface(
                onClick = { showTimePicker = true },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(timeFormat.format(selected), style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.weight(1f))
                    Text("选择时间", style = MaterialTheme.typography.labelSmallEmphasized)
                }
            }
            TextButton(onClick = { selected = LocalDateTime.now() }) {
                Text("使用当前时间", style = MaterialTheme.typography.labelMediumEmphasized)
            }
        }
    }

    if (showDatePicker) {
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = selected.toLocalDate()
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        selected = LocalDateTime.of(date, selected.toLocalTime())
                    }
                    showDatePicker = false
                }) { Text("确定") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("取消") }
            }
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = selected.hour,
            initialMinute = selected.minute,
            is24Hour = true
        )
        Ech0Dialog(
            title = "选择时间",
            icon = Icons.Filled.Schedule,
            onDismissRequest = { showTimePicker = false },
            confirmText = "确定",
            onConfirm = {
                selected = selected.withHour(timeState.hour).withMinute(timeState.minute)
                showTimePicker = false
            },
            dismissText = "取消",
            onDismiss = { showTimePicker = false }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                TimePicker(state = timeState)
            }
        }
    }
}
