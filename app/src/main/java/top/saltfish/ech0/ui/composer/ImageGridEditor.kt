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
fun ImageGridEditor(
    images: List<ImageItem>,
    showUploadState: Boolean = true,
    onAdd: () -> Unit,
    onRetry: (ImageItem) -> Unit,
    onRemove: (ImageItem) -> Unit,
    onEdit: (ImageItem) -> Unit,
    onMove: (from: Int, to: Int) -> Unit,
    onLayoutClick: () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val haptics = LocalHapticFeedback.current
    var gridEditMode by remember { mutableStateOf(false) }
    var draggingIndex by remember { mutableStateOf(-1) }
    var dropTargetIndex by remember { mutableStateOf(-1) }
    BackHandler(enabled = gridEditMode) { gridEditMode = false }
    LaunchedEffect(images.isEmpty()) {
        if (images.isEmpty()) gridEditMode = false
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val cellPx = with(LocalDensity.current) { (maxWidth / 3).toPx() }
        Column(
            Modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = if (reduceMotion) snap()
                    else MaterialTheme.motionScheme.defaultSpatialSpec()
                )
        ) {
        if (images.isNotEmpty()) {
            Row(
                Modifier.fillMaxWidth().padding(start = 4.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.DragIndicator,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    if (gridEditMode) "长按拖动排序 · 点 × 删除"
                    else "${images.size}/9 · 轻点预览 · 长按管理",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (gridEditMode) {
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { gridEditMode = false }) {
                        Text("完成", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        (images + listAddSlot(images.size < 9)).chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { item ->
                    if (item == null) {
                        // 加号位：描边卡片 + 图标 + 文案，圆角与图片格一致
                        Column(
                            Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(4.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable(onClick = onAdd)
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.Filled.Add,
                                        contentDescription = "添加图片",
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                if (images.isEmpty()) "添加图片" else "继续添加",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        val itemIndex = images.indexOf(item)
                        var dragging by remember(item.uri) { mutableStateOf(false) }
                        var dragOffset by remember(item.uri) { mutableStateOf(Offset.Zero) }
                        val isDropTarget = draggingIndex >= 0 &&
                            dropTargetIndex == itemIndex &&
                            draggingIndex != itemIndex
                        val dragScale by animateFloatAsState(
                            targetValue = if (dragging) 1.06f else 1f,
                            animationSpec = if (reduceMotion) snap()
                            else MaterialTheme.motionScheme.fastSpatialSpec(),
                            label = "dragScale"
                        )
                        val dragElevation by animateDpAsState(
                            targetValue = if (dragging) 12.dp else 0.dp,
                            animationSpec = if (reduceMotion) snap()
                            else MaterialTheme.motionScheme.fastSpatialSpec(),
                            label = "dragElevation"
                        )
                        val dragCorner by animateDpAsState(
                            targetValue = if (dragging) 20.dp else 16.dp,
                            animationSpec = if (reduceMotion) snap()
                            else MaterialTheme.motionScheme.fastSpatialSpec(),
                            label = "dragCorner"
                        )
                        val dragShape = RoundedCornerShape(dragCorner)
                        val targetBorder by animateColorAsState(
                            targetValue = if (isDropTarget) MaterialTheme.colorScheme.primary
                            else Color.Transparent,
                            animationSpec = if (reduceMotion) snap()
                            else MaterialTheme.motionScheme.fastEffectsSpec(),
                            label = "dropTargetBorder"
                        )
                        Box(
                            Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(4.dp)
                                .zIndex(if (dragging) 2f else 0f)
                                .graphicsLayer {
                                    translationX = dragOffset.x
                                    translationY = dragOffset.y
                                    scaleX = dragScale
                                    scaleY = dragScale
                                    shadowElevation = dragElevation.toPx()
                                    shape = dragShape
                                    clip = false
                                }
                                .pointerInput(item.uri, images.size, cellPx, gridEditMode) {
                                    if (!gridEditMode) return@pointerInput
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = {
                                            if (itemIndex >= 0) {
                                                dragging = true
                                                dragOffset = Offset.Zero
                                                draggingIndex = itemIndex
                                                dropTargetIndex = itemIndex
                                                haptics.performHapticFeedback(
                                                    HapticFeedbackType.LongPress
                                                )
                                            }
                                        },
                                        onDrag = { change, amount ->
                                            if (dragging) {
                                                change.consume()
                                                dragOffset += amount
                                                val colDelta = (dragOffset.x / cellPx).roundToInt()
                                                val rowDelta = (dragOffset.y / cellPx).roundToInt()
                                                val target = (itemIndex + rowDelta * 3 + colDelta)
                                                    .coerceIn(0, images.lastIndex)
                                                if (target != dropTargetIndex) {
                                                    dropTargetIndex = target
                                                    haptics.performHapticFeedback(
                                                        HapticFeedbackType.TextHandleMove
                                                    )
                                                }
                                            }
                                        },
                                        onDragEnd = {
                                            if (dragging && itemIndex >= 0 &&
                                                dropTargetIndex in images.indices &&
                                                dropTargetIndex != itemIndex
                                            ) {
                                                onMove(itemIndex, dropTargetIndex)
                                            }
                                            dragging = false
                                            dragOffset = Offset.Zero
                                            draggingIndex = -1
                                            dropTargetIndex = -1
                                        },
                                        onDragCancel = {
                                            dragging = false
                                            dragOffset = Offset.Zero
                                            draggingIndex = -1
                                            dropTargetIndex = -1
                                        }
                                    )
                                }
                                .then(
                                    if (!gridEditMode) {
                                        Modifier.combinedClickable(
                                            onClick = { onEdit(item) },
                                            onLongClick = {
                                                gridEditMode = true
                                                haptics.performHapticFeedback(
                                                    HapticFeedbackType.LongPress
                                                )
                                            }
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clip(dragShape)
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                        ) {
                            AsyncImage(
                                model = item.uri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (dragging || isDropTarget) {
                                Box(
                                    Modifier
                                        .matchParentSize()
                                        .background(
                                            if (isDropTarget) {
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                                            } else {
                                                Color.Transparent
                                            }
                                        )
                                        .border(
                                            width = if (dragging) 1.5.dp else 2.dp,
                                            color = if (dragging) {
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
                                            } else {
                                                targetBorder
                                            },
                                            shape = if (dragging) dragShape else RoundedCornerShape(16.dp)
                                        )
                                )
                            }
                            when (val st = item.state) {
                                is UploadState.Uploading -> if (showUploadState) {
                                    Box(
                                        Modifier.fillMaxSize().background(Color.Black.copy(0.35f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularWavyProgressIndicator(
                                            progress = { st.progress },
                                            color = Color.White,
                                            trackColor = Color.White.copy(0.3f),
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                }

                                is UploadState.Failed -> {
                                    Box(
                                        Modifier
                                            .fillMaxSize()
                                            .background(MaterialTheme.colorScheme.errorContainer.copy(0.7f))
                                            .clickable { onRetry(item) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Filled.Refresh, "重试",
                                            tint = MaterialTheme.colorScheme.onErrorContainer,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }

                                is UploadState.Done -> {
                                    Box(
                                        Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(5.dp)
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF2E7D32))
                                    )
                                }

                                UploadState.Pending -> {}
                            }
                            androidx.compose.animation.AnimatedVisibility(
                                visible = gridEditMode,
                                modifier = Modifier.align(Alignment.TopStart),
                                enter = fadeIn(tween(if (reduceMotion) 0 else 120)) +
                                    scaleIn(
                                        initialScale = 0.7f,
                                        animationSpec = tween(if (reduceMotion) 0 else 160)
                                    ),
                                exit = fadeOut(tween(if (reduceMotion) 0 else 100)) +
                                    scaleOut(
                                        targetScale = 0.7f,
                                        animationSpec = tween(if (reduceMotion) 0 else 120)
                                    )
                            ) {
                                Box(
                                    Modifier
                                        .padding(5.dp)
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.DragIndicator,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            androidx.compose.animation.AnimatedVisibility(
                                visible = gridEditMode,
                                modifier = Modifier.align(Alignment.TopEnd),
                                enter = fadeIn(tween(if (reduceMotion) 0 else 120)) +
                                    scaleIn(
                                        initialScale = 0.7f,
                                        animationSpec = tween(if (reduceMotion) 0 else 160)
                                    ),
                                exit = fadeOut(tween(if (reduceMotion) 0 else 100)) +
                                    scaleOut(
                                        targetScale = 0.7f,
                                        animationSpec = tween(if (reduceMotion) 0 else 120)
                                    )
                            ) {
                                Box(
                                    Modifier
                                        .padding(5.dp)
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.92f))
                                        .clickable { onRemove(item) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.Close, "删除图片",
                                        tint = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                repeat(3 - row.size) {
                    Spacer(Modifier.weight(1f).aspectRatio(1f).padding(4.dp))
                }
            }
        }
    }
    }
}

private fun listAddSlot(show: Boolean): List<ImageItem?> = if (show) listOf(null) else emptyList()

// ---------- 编辑旧帖：只解除附件关系，不删除服务端文件 ----------

@Composable
internal fun ExistingImageEditor(
    echo: Echo?,
    remainingIds: Set<String>,
    onRemove: (String) -> Unit
) {
    val files = echo?.echo_files.orEmpty().mapNotNull { ef ->
        val id = ef.file?.id ?: ef.file_id
        if (id.isBlank() || id !in remainingIds) null else id to ef.file?.url.orEmpty()
    }
    if (files.isEmpty()) return
    Column(Modifier.fillMaxWidth()) {
        Text(
            "图片：${files.size} 张，点 × 移除（只解除与本帖的关联）",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        files.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { (id, url) ->
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        AsyncImage(
                            model = Ech0Api.resolveUrl(url),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(5.dp)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(0.55f))
                                .clickable { onRemove(id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Close, "移除",
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
                repeat(3 - row.size) {
                    Spacer(Modifier.weight(1f).aspectRatio(1f).padding(4.dp))
                }
            }
        }
    }
}

// ---------- 布局选择 ----------

internal val layoutOptions = listOf(
    "waterfall" to "瀑布流",
    "grid" to "网格",
    "horizontal" to "横向",
    "carousel" to "轮播",
    "stack" to "堆叠",
    "none" to "隐藏"
)
