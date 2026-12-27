@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)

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
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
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
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.toShape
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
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
import androidx.compose.ui.text.style.TextAlign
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
import top.saltfish.ech0.data.canPublishEcho
import top.saltfish.ech0.data.localServerCaps
import top.saltfish.ech0.data.Echo
import top.saltfish.ech0.data.EchoExtension
import top.saltfish.ech0.data.EchoFileUpsertDto
import top.saltfish.ech0.data.EchoUpsertDto
import top.saltfish.ech0.data.FileDto
import top.saltfish.ech0.data.ImageBedRegisterException
import top.saltfish.ech0.data.MediaUploader
import top.saltfish.ech0.data.Tag
import top.saltfish.ech0.data.TagUpsertDto
import top.saltfish.ech0.ui.common.Ech0Chip
import top.saltfish.ech0.ui.common.Ech0ChoiceGroup
import top.saltfish.ech0.ui.common.Ech0Dialog
import top.saltfish.ech0.ui.common.ech0PressScale
import top.saltfish.ech0.ui.common.rememberMorphShape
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

// ---------- 图片项与上传状态 ----------

sealed interface UploadState {
    data object Pending : UploadState
    data class Uploading(val progress: Float) : UploadState
    data class Done(val fileId: String) : UploadState
    data class Failed(val message: String) : UploadState
}

class ImageItem(
    uri: Uri,
    state: UploadState = UploadState.Pending,
    remoteUrl: String? = null
) {
    /** 编辑后替换本地文件；用 State 保证网格缩略图跟着刷新。 */
    var uri: Uri by mutableStateOf(uri)
    var state: UploadState by mutableStateOf(state)

    /** 服务端文件 URL：本地暂存图丢失后仍可用于草稿预览 */
    var remoteUrl: String? = remoteUrl

    /** 用户已从编辑器移除：若上传随后完成，直接删掉服务端文件，避免留下孤儿文件 */
    var removed: Boolean = false

    /** 当前上传协程；移除图片时可以取消，避免继续消耗流量 */
    var uploadJob: Job? = null

    /** 图床已传成功但实例登记失败时的外链；重试只登记，不重传字节 */
    var bedUrl: String? = null

    /** 实例里是 external 记录：删除不会清图床原图，且可能被其它说说按 URL 共用 */
    var external: Boolean = false
}

/**
 * 上传独立于编辑器生命周期：用户保存草稿后立即退出时，上传仍会完成并把 fileId 回填到草稿；
 * 用户选择「不保存」时，上传完成后直接清理服务端文件。
 */
private val uploadScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

// ---------- 抽屉 → 全屏编辑器 ----------

@Composable
fun ComposerSheet(
    seed: Int,
    shared: SharePayload,
    onClose: () -> Unit,
    onPublished: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val density = LocalDensity.current
    val canPublish = canPublishEcho(Ech0Store.current)
    val uploadSemaphore = remember {
        Semaphore(Ech0Store.current.uploadConcurrency.coerceIn(1, 3))
    }

    var content by remember { mutableStateOf("") }
    val images = remember { mutableStateListOf<ImageItem>() }
    var tags by remember { mutableStateOf(Ech0Store.current.defaultTags.take(5)) }
    var private by remember { mutableStateOf(Ech0Store.current.defaultPrivate) }
    var layout by remember { mutableStateOf(Ech0Store.current.defaultLayout) }
    var extension by remember { mutableStateOf<EchoExtension?>(null) }
    var createdAtOverride by remember { mutableStateOf<Long?>(null) }
    var publishing by remember { mutableStateOf(false) }
    var toast by remember { mutableStateOf<String?>(null) }
    var showTagEditor by remember { mutableStateOf(false) }
    var tagInput by remember { mutableStateOf("") }
    var showExtensionDialog by remember { mutableStateOf(false) }
    var extensionInitialType by remember { mutableStateOf<String?>(null) }
    var showLayoutPicker by remember { mutableStateOf(false) }
    var showTimeDialog by remember { mutableStateOf(false) }
    var draftId by remember { mutableStateOf(DraftPayload().id) }
    var availableTags by remember { mutableStateOf<List<Tag>>(emptyList()) }
    var quality by remember {
        mutableIntStateOf(Ech0Store.current.defaultImageQuality)
    }
    var qualityMode by remember { mutableStateOf(Ech0Store.current.defaultImageQualityMode) }
    var customQuality by remember {
        mutableIntStateOf(
            if (Ech0Store.current.defaultImageQualityMode == "custom") {
                Ech0Store.current.defaultImageQuality
            } else {
                60
            }
        )
    }
    var imageFormat by remember { mutableStateOf(Ech0Store.current.defaultImageFormat) }
    var showQualityDialog by remember { mutableStateOf(false) }
    var showPublishConfirm by remember { mutableStateOf(false) }
    var publishMenu by remember { mutableStateOf(false) }
    var editingEcho by remember { mutableStateOf<Echo?>(null) }
    var existingFiles by remember { mutableStateOf<List<EchoFileUpsertDto>>(emptyList()) }
    var showClosePrompt by remember { mutableStateOf(false) }
    var autoSaveOnDraftClose by remember { mutableStateOf(false) }
    var imageRevision by remember { mutableIntStateOf(0) }
    var editingImage by remember { mutableStateOf<ImageItem?>(null) }
    /** 草稿已写入存储（自动保存或恢复），关闭时用于判断是否需要清理记录 */
    var savedDraft by remember { mutableStateOf(false) }
    /** 已经发布 / 已决定丢弃：阻止迟到的自动保存把草稿又写回来 */
    var draftFinalized by remember { mutableStateOf(false) }
    /** 编辑器已经关闭：上传完成后改为回填草稿，而不是更新已消失的界面 */
    var composerClosed by remember { mutableStateOf(false) }
    /** 关闭时选择不保存：迟到的上传结果直接删除服务端文件 */
    var discardUploads by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }
    val bodyScroll = rememberScrollState()
    val tagFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { SiteStore.tags() }.onSuccess { availableTags = it }
    }

    // 打开话题面板：自动滚动到输入框并聚焦，避免面板被键盘挡在屏幕外
    LaunchedEffect(showTagEditor) {
        if (showTagEditor) {
            delay(140)
            runCatching { tagFocus.requestFocus() }
            delay(220)
            runCatching { bodyScroll.animateScrollTo(bodyScroll.maxValue) }
        }
    }

    suspend fun deleteServerFile(fileId: String): Result<Unit> =
        runCatching { Ech0Api.deleteFile(fileId) }
            .onFailure { PendingFileDeletions.enqueue(context, fileId) }

    /** 真正执行压缩 + 上传；只在发布时批量调用，或用户手动重试单张。 */
    suspend fun uploadImage(item: ImageItem, onProgress: (Float) -> Unit = {}): Boolean {
        if (!NetworkPolicy.canUpload()) {
            item.state = UploadState.Failed("仅 Wi-Fi 上传已开启")
            imageRevision++
            return false
        }
        item.state = UploadState.Uploading(0f)
        onProgress(0f)
        imageRevision++
        return uploadSemaphore.withPermit {
            try {
                var reported = 0f
                fun report(p: Float) {
                    val next = maxOf(reported, p.coerceIn(0f, 1f))
                    if (next > reported) {
                        reported = next
                        item.state = UploadState.Uploading(next)
                        onProgress(next)
                    }
                }
                var uploaded: FileDto? = null
                var isExternal = false
                val cachedBedUrl = item.bedUrl
                if (cachedBedUrl != null) {
                    // 图床字节已经存在，只重试实例登记，避免重复上传
                    uploaded = MediaUploader.registerOnly(cachedBedUrl)
                    isExternal = true
                    report(1f)
                } else {
                    val result = runCatching {
                        if (quality <= 0) {
                            Compressor.copyOriginal(
                                context,
                                item.uri,
                                stripExif = Ech0Store.current.stripExif,
                                format = imageFormat
                            )
                        } else {
                            Compressor.compressImage(
                                context,
                                item.uri,
                                quality = quality,
                                format = imageFormat
                            )
                        }
                    }.getOrElse {
                        // 解码/编码失败时回退原图直传，避免单张特殊图片永远失败
                        Compressor.copyOriginal(
                            context,
                            item.uri,
                            stripExif = false,
                            format = "auto"
                        )
                    }
                    var lastError: Exception? = null
                    val retries = Ech0Store.current.uploadRetryCount
                    for (attempt in 0..retries) {
                        try {
                            uploaded = MediaUploader.upload(
                                result.file,
                                result.contentType,
                                "image",
                                result.width,
                                result.height
                            ) { p -> report(p) }
                            break
                        } catch (e: ImageBedRegisterException) {
                            // 字节已经传到图床，整张重传只会产生重复图片；缓存外链后交给用户重试登记
                            item.bedUrl = e.remoteUrl
                            throw e
                        } catch (e: Exception) {
                            if (e.isCancellationLike()) throw e
                            lastError = e
                            if (attempt < retries) delay(500L * (attempt + 1))
                        }
                    }
                    // 某些服务端/网关对 WebP 或特殊编码不兼容：失败后用 JPEG 再试一次
                    if (uploaded == null && !result.contentType.equals("image/jpeg", ignoreCase = true)) {
                        runCatching {
                            val fallback = Compressor.compressImage(
                                context,
                                item.uri,
                                quality = 85,
                                format = "jpeg"
                            )
                            MediaUploader.upload(
                                fallback.file,
                                fallback.contentType,
                                "image",
                                fallback.width,
                                fallback.height
                            ) { p -> report(p) }
                        }.onSuccess {
                            uploaded = it
                            isExternal = it.storage_type == "external"
                        }.onFailure {
                            lastError = it as? Exception ?: Exception(it)
                        }
                    }
                    if (uploaded == null) {
                        throw (lastError ?: IllegalStateException("上传失败"))
                    }
                    isExternal = uploaded!!.storage_type == "external"
                }
                val file = uploaded ?: throw IllegalStateException("上传失败")
                item.bedUrl = null
                item.external = isExternal
                val localKey = item.uri.toString()
                val known = DraftUploadRegistry.get(localKey)
                if (known != null) {
                    // 同 URL 的 external 记录可能被别的说说共用；重复上传返回同一个 id 时不要删
                    if (file.id != known.first && !isExternal) deleteServerFile(file.id)
                    item.state = UploadState.Done(known.first)
                    item.remoteUrl = known.second
                } else if (item.removed || discardUploads) {
                    if (!isExternal) deleteServerFile(file.id)
                    return@withPermit false
                } else if (composerClosed) {
                    var attached = PublishStore.attachDraftImage(
                        draftId,
                        localKey,
                        file.id,
                        file.url
                    )
                    if (!attached) {
                        delay(400)
                        attached = PublishStore.attachDraftImage(
                            draftId,
                            localKey,
                            file.id,
                            file.url
                        )
                    }
                    if (attached) {
                        DraftUploadRegistry.put(localKey, file.id, file.url)
                        item.state = UploadState.Done(file.id)
                        item.remoteUrl = file.url
                    } else {
                        if (!isExternal) deleteServerFile(file.id)
                        return@withPermit false
                    }
                } else {
                    DraftUploadRegistry.put(localKey, file.id, file.url)
                    item.state = UploadState.Done(file.id)
                    item.remoteUrl = file.url
                }
                imageRevision++
                true
            } catch (e: Exception) {
                if (e.isCancellationLike()) return@withPermit false
                item.state = UploadState.Failed(e.userMessage())
                imageRevision++
                false
            }
        }
    }

    fun replaceImage(item: ImageItem, newUri: Uri) {
        item.uploadJob?.cancel()
        item.uploadJob = null
        val oldKey = item.uri.toString()
        val oldFileId = (item.state as? UploadState.Done)?.fileId
            ?: DraftUploadRegistry.get(oldKey)?.first
        DraftUploadRegistry.remove(oldKey)
        DraftFiles.delete(item.uri)
        item.uri = newUri
        item.state = UploadState.Pending
        item.remoteUrl = null
        imageRevision++
        if (!oldFileId.isNullOrBlank() && !item.external) {
            uploadScope.launch { deleteServerFile(oldFileId) }
        }
    }

    fun removeImage(item: ImageItem) {
        item.uploadJob?.cancel()
        item.uploadJob = null
        item.removed = true
        images.remove(item)
        imageRevision++
        DraftFiles.delete(item.uri)
        val key = item.uri.toString()
        val fileId = (item.state as? UploadState.Done)?.fileId
            ?: DraftUploadRegistry.get(key)?.first
        DraftUploadRegistry.remove(key)
        if (fileId.isNullOrBlank() || item.external) return
        uploadScope.launch {
            deleteServerFile(fileId).onFailure {
                if (!it.isCancellationLike()) {
                    toast = "服务器文件删除失败：${it.userMessage()}"
                }
            }
        }
    }

    // 编辑说说 / 草稿恢复 / 分享注入
    LaunchedEffect(seed) {
        ComposerBus.editEcho?.let { original ->
            editingEcho = original
            content = original.content
            tags = original.tags.map { it.name }
            private = original.private
            layout = original.layout ?: "waterfall"
            createdAtOverride = original.created_at.takeIf { it > 0 }
            extension = original.extension
            existingFiles = original.echo_files.mapIndexedNotNull { index, ef ->
                (ef.file?.id ?: ef.file_id).takeIf { it.isNotBlank() }
                    ?.let { EchoFileUpsertDto(it, index) }
            }
            ComposerBus.editEcho = null
            return@LaunchedEffect
        }
        ComposerBus.restoreDraft?.let { draft ->
            val currentBase = Ech0Api.base().trimEnd('/')
            if (draft.baseUrl.isNotBlank() && draft.baseUrl.trimEnd('/') != currentBase) {
                toast = "该草稿属于另一个实例，请切回原实例后继续编辑"
                ComposerBus.restoreDraft = null
                return@LaunchedEffect
            }
            draftId = draft.id
            content = draft.content
            tags = draft.tags
            private = draft.private
            layout = draft.layout
            createdAtOverride = draft.createdAtOverride
            extension = draft.extensionType?.let { type ->
                val payload = draft.extensionPayloadJson?.let {
                    runCatching { Json.parseToJsonElement(it).jsonObject }.getOrNull()
                }
                EchoExtension(type = type, payload = payload)
            }
            savedDraft = true
            var missing = 0
            draft.images.take(9).forEachIndexed { index, raw ->
                val storedId = draft.imageFileIds.getOrNull(index).orEmpty()
                var remoteUrl = draft.imageUrls.getOrNull(index).orEmpty()
                var fileId = if (raw.startsWith("uploaded:")) {
                    raw.removePrefix("uploaded:")
                } else {
                    storedId
                }
                var localKey = raw
                var previewUri: Uri? = null
                if (raw.startsWith("uploaded:")) {
                    if (remoteUrl.isBlank()) {
                        remoteUrl = DraftUploadRegistry.get(raw)?.second.orEmpty()
                    }
                    previewUri = remoteUrl.takeIf { it.isNotBlank() }?.let { Uri.parse(it) }
                } else {
                    val localUri = runCatching { Uri.parse(raw) }.getOrNull()
                    val prepared = if (localUri != null && localUri.scheme == "content") {
                        runCatching { DraftFiles.stage(context, localUri) }.getOrNull()
                            ?: localUri
                    } else {
                        localUri
                    }
                    if (prepared != null) localKey = prepared.toString()
                    val known = DraftUploadRegistry.get(localKey)
                        ?: DraftUploadRegistry.get(raw)
                    if (fileId.isBlank()) fileId = known?.first.orEmpty()
                    if (remoteUrl.isBlank()) remoteUrl = known?.second.orEmpty()
                    previewUri = when {
                        prepared != null && DraftFiles.exists(prepared) -> prepared
                        fileId.isNotBlank() && remoteUrl.isNotBlank() -> Uri.parse(remoteUrl)
                        else -> null
                    }
                }
                if (previewUri == null) {
                    missing++
                    DraftUploadRegistry.remove(localKey)
                    if (fileId.isNotBlank()) {
                        uploadScope.launch { deleteServerFile(fileId) }
                    }
                    return@forEachIndexed
                }
                val item = ImageItem(
                    previewUri,
                    if (fileId.isNotBlank()) UploadState.Done(fileId) else UploadState.Pending,
                    remoteUrl.takeIf { it.isNotBlank() }
                )
                images.add(item)
            }
            imageRevision++
            if (missing > 0) toast = "有 $missing 张草稿图片已失效，请重新添加"
            ComposerBus.restoreDraft = null
            return@LaunchedEffect
        }
        if (seed > 0) {
            if (shared.text.isNotBlank()) content = shared.text
            shared.images.take(9).forEach { uri ->
                runCatching { DraftFiles.stage(context, uri) }.getOrNull()?.let { staged ->
                    val item = ImageItem(staged)
                    images.add(item)
                    imageRevision++
                }
            }
        }
    }

    val pickImages = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(9)
    ) { uris ->
        scope.launch {
            uris.take(9 - images.size).forEach { uri ->
                runCatching { DraftFiles.stage(context, uri) }
                    .onSuccess { staged ->
                        val item = ImageItem(staged)
                        images.add(item)
                        imageRevision++
                    }
                    .onFailure { toast = "读取图片失败：${it.userMessage()}" }
            }
        }
    }

    fun currentDraftPayload() = DraftPayload(
        id = draftId,
        baseUrl = Ech0Api.base().trimEnd('/'),
        content = content,
        images = images.map { it.uri.toString() },
        imageFileIds = images.map { item ->
            (item.state as? UploadState.Done)?.fileId
                ?: DraftUploadRegistry.get(item.uri.toString())?.first.orEmpty()
        },
        imageUrls = images.map { item ->
            item.remoteUrl
                ?: DraftUploadRegistry.get(item.uri.toString())?.second
                ?: item.uri.toString().takeIf { it.startsWith("http") }.orEmpty()
        },
        tags = tags,
        private = private,
        layout = layout,
        extensionType = extension?.type,
        extensionPayloadJson = extension?.payload?.toString(),
        createdAtOverride = createdAtOverride
    )

    // 草稿自动保存（600ms 防抖）；编辑已有帖子时不写草稿
    LaunchedEffect(
        content,
        imageRevision,
        tags,
        private,
        layout,
        extension,
        createdAtOverride,
        editingEcho
    ) {
        if (editingEcho != null || draftFinalized) return@LaunchedEffect
        if (content.isBlank() && images.isEmpty()) {
            // 用户把已保存草稿清空：同步删除记录，避免草稿箱残留旧内容
            if (!savedDraft) return@LaunchedEffect
            delay(600)
            if (draftFinalized || content.isNotBlank() || images.isNotEmpty()) return@LaunchedEffect
            PublishStore.deleteDraft(draftId)
            savedDraft = false
            return@LaunchedEffect
        }
        delay(600)
        if (draftFinalized) return@LaunchedEffect
        runCatching {
            PublishStore.saveDraft(currentDraftPayload()) { !draftFinalized }
        }.onSuccess {
            savedDraft = true
        }
    }

    fun publish() {
        if (publishing || closing) return
        if (!canPublish) {
            toast = if (localServerCaps().memberPublish) {
                "请先登录后再发布说说"
            } else {
                "仅管理员账号可发布，请先在「我的」登录"
            }
            return
        }
        val editing = editingEcho
        if (content.isBlank() && images.isEmpty() && existingFiles.isEmpty()) {
            toast = "写点什么，或添加一张图片"
            return
        }
        publishing = true
        focusManager.clearFocus()
        val pendingCount = images.count { it.state !is UploadState.Done }
        PublishProgress.beginImages(pendingCount)
        scope.launch {
            // 图片先留在本地；只有点「发表」时才压缩并上传
            val pending = images.filter { it.state !is UploadState.Done }
            val uploaded = if (pending.isEmpty()) {
                true
            } else {
                coroutineScope {
                    pending.mapIndexed { index, item ->
                        async {
                            item.uploadJob?.cancel()
                            item.uploadJob = null
                            uploadImage(item) { progress ->
                                PublishProgress.imageProgress(index, progress)
                            }.also { ok ->
                                if (ok) PublishProgress.imageProgress(index, 1f)
                            }
                        }
                    }.awaitAll().all { it }
                }
            }
            if (!uploaded) {
                publishing = false
                val failMessage = images.asSequence()
                    .mapNotNull { (it.state as? UploadState.Failed)?.message }
                    .firstOrNull()
                val detail = failMessage?.let { "上传失败：$it" }
                    ?: "有图片上传失败，请重试或移除"
                PublishProgress.finish(false, detail)
                toast = detail
                return@launch
            }

            PublishProgress.publishing(if (editing != null) "正在保存…" else "正在发布…")

            if (editing != null) {
                // 编辑：不新建、不入队；失败时留在编辑器里，避免重复发帖
                try {
                    Ech0Api.updateEcho(
                        EchoUpsertDto(
                            id = editing.id,
                            content = content,
                            echo_files = existingFiles,
                            layout = layout,
                            private = private,
                            extension = extension,
                            tags = tags.map { TagUpsertDto(name = it) },
                            created_at = createdAtOverride ?: editing.created_at
                        )
                    )
                    ComposerBus.editEcho = null
                    PublishProgress.finish(true, "已保存")
                    onPublished()
                } catch (e: Exception) {
                    if (e.isCancellationLike()) {
                        PublishProgress.dismiss()
                        return@launch
                    }
                    PublishProgress.finish(false, "保存失败：${e.userMessage()}")
                    toast = "保存失败：${e.userMessage()}"
                } finally {
                    publishing = false
                }
                return@launch
            }

            val files = images.mapIndexedNotNull { index, item ->
                (item.state as? UploadState.Done)?.let { EchoFileUpsertDto(it.fileId, index) }
            }
            val payload = DraftPayload(
                id = draftId,
                baseUrl = Ech0Api.base().trimEnd('/'),
                content = content,
                images = images.map { item ->
                    (item.state as? UploadState.Done)?.let { "uploaded:${it.fileId}" }
                        ?: item.uri.toString()
                },
                imageFileIds = images.map { (it.state as? UploadState.Done)?.fileId.orEmpty() },
                imageUrls = images.map { item ->
                    item.remoteUrl ?: item.uri.toString().takeIf { it.startsWith("http") }.orEmpty()
                },
                tags = tags,
                private = private,
                layout = layout,
                extensionType = extension?.type,
                extensionPayloadJson = extension?.payload?.toString(),
                createdAtOverride = createdAtOverride
            )
            try {
                Ech0Api.createEcho(
                    EchoUpsertDto(
                        content = content,
                        echo_files = files,
                        layout = layout,
                        private = private,
                        extension = extension,
                        tags = tags.map { TagUpsertDto(name = it) },
                        created_at = createdAtOverride
                    )
                )
                // 发布成功：草稿记录和本地暂存图都清理，服务端附件已挂到新说说上
                draftFinalized = true
                composerClosed = true
                discardUploads = true
                PublishStore.finishDraft(context, currentDraftPayload())
                images.forEach { DraftUploadRegistry.remove(it.uri.toString()) }
                PublishProgress.finish(true, "发布成功")
                onPublished()
            } catch (e: Exception) {
                if (e.isCancellationLike()) {
                    PublishProgress.dismiss()
                    return@launch
                }
                // 转队列：草稿与队列原子切换；已上传的图片标记 uploaded:<id> 复用，不再重复上传
                draftFinalized = true
                composerClosed = true
                PublishStore.moveDraftToQueue(draftId, payload)
                images.filter { it.state is UploadState.Done }
                    .forEach { DraftFiles.delete(it.uri) }
                images.forEach { DraftUploadRegistry.remove(it.uri.toString()) }
                PublishScheduler.kick(context)
                PublishProgress.finish(true, "已加入发布队列，联网后自动发布")
                toast = "已加入发布队列，联网后自动发布"
                onPublished()
            } finally {
                publishing = false
            }
        }
    }

    fun closeWithDraftAction(save: Boolean) {
        if (closing) return
        if (publishing) {
            toast = "正在发布，请稍候…"
            return
        }
        closing = true
        draftFinalized = true
        composerClosed = true
        if (!save) discardUploads = true
        val payload = currentDraftPayload()
        // 用独立作用域收尾：即使界面先一步销毁，也能可靠写入 / 清理草稿
        uploadScope.launch {
            if (save) {
                val saved = runCatching { PublishStore.saveDraft(payload) }.isSuccess
                if (!saved) {
                    closing = false
                    AppMessages.show("草稿保存失败，请重试")
                    return@launch
                }
                savedDraft = true
                AppMessages.show("草稿已保存")
            } else {
                runCatching { PublishStore.discardDraft(context, payload) }
                savedDraft = false
            }
            onClose()
        }
    }

    fun requestClose() {
        if (closing) return
        if (publishing) {
            toast = "正在发布，请稍候…"
            return
        }
        if (editingEcho != null) {
            draftFinalized = true
            composerClosed = true
            onClose()
            return
        }
        val hasDraftContent = content.isNotBlank() || images.isNotEmpty()
        if (!hasDraftContent) {
            // 没有文字也没有图片：若之前保存过草稿（用户清空后关闭），一并删除
            if (savedDraft) {
                closeWithDraftAction(false)
            } else {
                draftFinalized = true
                composerClosed = true
                onClose()
            }
            return
        }
        if (Ech0Store.current.promptSaveDraft) {
            showClosePrompt = true
        } else {
            closeWithDraftAction(true)
        }
    }

    BackHandler { requestClose() }

    // 兜底：如果外层导航（系统返回 / 进程回收前）直接移除了编辑器，仍尽量保住草稿
    DisposableEffect(Unit) {
        onDispose {
            if (!draftFinalized && editingEcho == null) {
                val hasContent = content.isNotBlank() || images.isNotEmpty()
                if (hasContent) {
                    composerClosed = true
                    val payload = currentDraftPayload()
                    uploadScope.launch {
                        runCatching { PublishStore.saveDraft(payload) }
                            .onSuccess { AppMessages.show("草稿已保存") }
                    }
                }
            }
        }
    }

    // 展开/半屏：0 = 抽屉，1 = 全屏
    val reduceMotion = LocalReduceMotion.current
    fun submitNewTag() {
        val t = tagInput.trim().removePrefix("#").removeSuffix("#")
        if (t.isNotBlank() && t !in tags && tags.size < 5) tags = tags + t
        tagInput = ""
        showTagEditor = false
    }
    val expandSpec = if (reduceMotion) snap<Float>()
    else MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    val settleSpec = if (reduceMotion) snap<Float>()
    else MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    val expandAnim = remember { Animatable(0f) }
    var expanded by remember { mutableStateOf(false) }
    LaunchedEffect(expanded, expandSpec) {
        expandAnim.animateTo(
            if (expanded) 1f else 0f,
            expandSpec
        )
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val screenHeight = maxHeight
        val halfHeight = screenHeight * 0.62f
        val sheetFraction = expandAnim.value.coerceIn(0f, 1f)
        val sheetHeight = lerp(halfHeight, screenHeight, sheetFraction)
        val halfHeightPx = with(density) { halfHeight.toPx() }

        // 遮罩：非全屏时可点关闭
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(0.30f * (1f - sheetFraction * 0.7f)))
                .pointerInput(Unit) {
                    detectTapGestures { if (expandAnim.value < 0.5f) requestClose() }
                }
        )

        Box(Modifier.fillMaxSize().imePadding(), contentAlignment = Alignment.BottomCenter) {
            Surface(
                shape = RoundedCornerShape(
                    topStart = lerp(32.dp, 0.dp, sheetFraction),
                    topEnd = lerp(32.dp, 0.dp, sheetFraction)
                ),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(sheetHeight)
            ) {
                Column(Modifier.fillMaxSize()) {
                    // 拖拽把手（上拉全屏 / 下拉关闭）
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .pointerInput(Unit) {
                                detectVerticalDragGestures(
                                    onDragEnd = {
                                        val current = expandAnim.value
                                        scope.launch {
                                            if (current < -0.12f) {
                                                requestClose()
                                            } else {
                                                val target = if (current > 0.5f) 1f else 0f
                                                expandAnim.animateTo(
                                                    target,
                                                    settleSpec
                                                )
                                                expanded = target == 1f
                                            }
                                        }
                                    }
                                ) { change, dragAmount ->
                                    change.consume()
                                    scope.launch {
                                        expandAnim.snapTo(
                                            (expandAnim.value - dragAmount / halfHeightPx)
                                                .coerceIn(-0.25f, 1f)
                                        )
                                    }
                                }
                            }
                            .padding(top = 10.dp, bottom = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier
                                .width(40.dp)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(0.4f))
                        )
                    }

                    // 顶栏：取消（长按存草稿） | 写说说 | 发表
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Box(
                            Modifier
                                .align(Alignment.CenterStart)
                                .clip(RoundedCornerShape(20.dp))
                                .combinedClickable(
                                    onClick = { requestClose() },
                                    onLongClick = {
                                        if (content.isNotBlank() || images.isNotEmpty()) {
                                            closeWithDraftAction(true)
                                        } else {
                                            requestClose()
                                        }
                                    }
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .semantics {
                                    role = Role.Button
                                    contentDescription = "取消，长按存入草稿箱"
                                }
                        ) {
                            Text(
                                "取消",
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Column(
                            Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                if (editingEcho != null) "编辑说说" else "写说说",
                                style = MaterialTheme.typography.titleMediumEmphasized
                            )
                            if (editingEcho == null && savedDraft &&
                                (content.isNotBlank() || images.isNotEmpty())
                            ) {
                                Text(
                                    "草稿已自动保存",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        SplitButtonLayout(
                            modifier = Modifier.align(Alignment.CenterEnd),
                            leadingButton = {
                                Button(
                                    onClick = {
                                        if (Ech0Store.current.publishConfirm) {
                                            showPublishConfirm = true
                                        } else {
                                            publish()
                                        }
                                    },
                                    enabled = canPublish && !publishing &&
                                        (content.isNotBlank() || images.isNotEmpty() || existingFiles.isNotEmpty()),
                                    shape = RoundedCornerShape(
                                        topStart = 24.dp,
                                        bottomStart = 24.dp,
                                        topEnd = 8.dp,
                                        bottomEnd = 8.dp
                                    ),
                                    contentPadding = SplitButtonDefaults.MediumLeadingButtonContentPadding
                                ) {
                                    Text(
                                        when {
                                            publishing && editingEcho != null -> "保存中…"
                                            publishing -> "发布中…"
                                            editingEcho != null -> "保存"
                                            else -> "发表"
                                        },
                                        style = MaterialTheme.typography.labelLargeEmphasized
                                    )
                                }
                            },
                            trailingButton = {
                                Box {
                                    FilledIconButton(
                                        onClick = { publishMenu = true },
                                        enabled = canPublish && !publishing,
                                        shape = RoundedCornerShape(
                                            topStart = 8.dp,
                                            bottomStart = 8.dp,
                                            topEnd = 24.dp,
                                            bottomEnd = 24.dp
                                        )
                                    ) {
                                        Icon(
                                            Icons.Filled.ArrowDropDown,
                                            contentDescription = "更多发布选项"
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = publishMenu,
                                        onDismissRequest = { publishMenu = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("定时发布…") },
                                            leadingIcon = {
                                                Icon(Icons.Filled.Schedule, contentDescription = null)
                                            },
                                            onClick = {
                                                publishMenu = false
                                                showTimeDialog = true
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text(if (private) "设为公开" else "设为私密") },
                                            leadingIcon = {
                                                Icon(
                                                    if (private) Icons.Filled.Public
                                                    else Icons.Filled.Lock,
                                                    contentDescription = null
                                                )
                                            },
                                            onClick = {
                                                publishMenu = false
                                                private = !private
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("存草稿并关闭") },
                                            leadingIcon = {
                                                Icon(Icons.Filled.Save, contentDescription = null)
                                            },
                                            onClick = {
                                                publishMenu = false
                                                closeWithDraftAction(true)
                                            }
                                        )
                                    }
                                }
                            }
                        )
                    }

                    // 无发布权限提示条（发布禁用的原因就近呈现）
                    if (!canPublish) {
                        val notice = if (localServerCaps().memberPublish) {
                            "登录后即可发表说说"
                        } else {
                            "仅管理员可发表说说，当前账号无发布权限"
                        }
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 2.dp)
                        ) {
                            Row(
                                Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.Lock, contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    notice,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    // 正文 + 编辑区
                    Box(Modifier.weight(1f)) {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .verticalScroll(bodyScroll)
                                .padding(horizontal = 16.dp)
                        ) {
                            BasicTextField(
                                value = content,
                                onValueChange = { content = it },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    lineHeight = 27.sp
                                ).copy(color = MaterialTheme.colorScheme.onSurface),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                decorationBox = { inner ->
                                    Box {
                                        if (content.isBlank()) {
                                            Text(
                                                "此刻想说什么…",
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        inner()
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 84.dp)
                            )
                            Spacer(Modifier.height(10.dp))

                            if (editingEcho == null) {
                                ImageGridEditor(
                                    images = images,
                                    showUploadState = !publishing,
                                    onAdd = {
                                        pickImages.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    onRetry = { item ->
                                        item.state = UploadState.Pending
                                        imageRevision++
                                        toast = "发布时会重新上传"
                                    },
                                    onRemove = { removeImage(it) },
                                    onEdit = { editingImage = it },
                                    onMove = { from, to ->
                                        if (from != to &&
                                            from in images.indices && to in images.indices
                                        ) {
                                            images.add(to, images.removeAt(from))
                                            imageRevision++
                                        }
                                    },
                                    onLayoutClick = { showLayoutPicker = true }
                                )
                                if (images.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Ech0Chip(
                                            label = "画质：${when (qualityMode) {
                                                "original" -> "原图"
                                                "compressed" -> "压缩"
                                                else -> "自定义 $quality%"
                                            }} · ${when (imageFormat) {
                                                "jpeg" -> "JPG"
                                                "png" -> "PNG"
                                                "auto" -> "原格式"
                                                else -> "WebP"
                                            }}",
                                            leadingIcon = Icons.Filled.Tune,
                                            onClick = { showQualityDialog = true }
                                        )
                                        Ech0Chip(
                                            label = "布局：${layoutLabel(layout)}",
                                            leadingIcon = Icons.Filled.Widgets,
                                            onClick = { showLayoutPicker = true }
                                        )
                                    }
                                }
                            } else if (existingFiles.isNotEmpty()) {
                                ExistingImageEditor(
                                    echo = editingEcho,
                                    remainingIds = existingFiles.map { it.file_id }.toSet(),
                                    onRemove = { fileId ->
                                        // 编辑旧帖只解除附件关系，不删服务端文件（可能被其他帖子引用）
                                        existingFiles = existingFiles
                                            .filterNot { it.file_id == fileId }
                                            .mapIndexed { index, dto ->
                                                dto.copy(sort_order = index)
                                            }
                                    }
                                )
                            }
                            Spacer(Modifier.height(10.dp))

                            // 标签（增删时高度平滑过渡）
                            FlowRow(
                                Modifier.fillMaxWidth().animateContentSize(
                                    animationSpec = if (reduceMotion) snap()
                                    else MaterialTheme.motionScheme.defaultSpatialSpec()
                                ),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                tags.forEach { tag ->
                                    TopicChip(
                                        label = "#$tag",
                                        selected = true,
                                        trailingIcon = Icons.Filled.Close,
                                        trailingContentDescription = "移除",
                                        onClick = { tags = tags - tag }
                                    )
                                }
                                if (!showTagEditor && tags.size < 5) {
                                    TopicChip(
                                        label = "添加话题",
                                        selected = false,
                                        leadingIcon = Icons.Filled.Add,
                                        onClick = { showTagEditor = true }
                                    )
                                }
                            }
                            if (showTagEditor) {
                                val unselected = availableTags.filter { it.name !in tags }
                                Surface(
                                    shape = MaterialTheme.shapes.large,
                                    color = MaterialTheme.colorScheme.surfaceContainer,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp)
                                ) {
                                    Column(
                                        Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                if (tags.size >= 5) "已达 5 个话题上限"
                                                else "选择已有话题 · 最多 5 个",
                                                style = MaterialTheme.typography.labelSmallEmphasized,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.weight(1f)
                                            )
                                            TextButton(
                                                onClick = { showTagEditor = false },
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                            ) { Text("收起", style = MaterialTheme.typography.labelSmall) }
                                        }
                                        if (unselected.isNotEmpty() && tags.size < 5) {
                                            FlowRow(
                                                Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                unselected.take(20).forEach { tag ->
                                                    TopicChip(
                                                        label = "#${tag.name}",
                                                        selected = false,
                                                        onClick = {
                                                            if (tags.size < 5) tags = tags + tag.name
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            OutlinedTextField(
                                                value = tagInput,
                                                onValueChange = { tagInput = it },
                                                singleLine = true,
                                                prefix = { Text("#") },
                                                placeholder = { Text("输入新话题") },
                                                shape = MaterialTheme.shapes.large,
                                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                                keyboardActions = KeyboardActions(
                                                    onDone = { submitNewTag() }
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .focusRequester(tagFocus)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            FilledIconButton(
                                                onClick = { submitNewTag() },
                                                enabled = tagInput.trim().removePrefix("#")
                                                    .removeSuffix("#").isNotBlank() && tags.size < 5
                                            ) {
                                                Icon(Icons.Filled.Add, contentDescription = "添加话题")
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))

                            // 扩展卡状态
                            if (extension != null) {
                                StatusRow(
                                    icon = Icons.Filled.Widgets,
                                    text = "卡片：${extensionTypeLabel(extension?.type.orEmpty())} · 点按编辑",
                                    onClick = {
                                        extensionInitialType = null
                                        showExtensionDialog = true
                                    },
                                    onClear = { extension = null }
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            if (createdAtOverride != null) {
                                StatusRow(
                                    icon = Icons.Filled.Schedule,
                                    text = "补记时间：${formatDateTime(createdAtOverride!!)}",
                                    onClear = { createdAtOverride = null }
                                )
                                Spacer(Modifier.height(8.dp))
                            }
                            Spacer(Modifier.height(62.dp))
                        }

                    }

                    // 底部工具条：等宽分栏 + 明确选中态（可见性 / 附加内容 / 时间 / 展开收起）
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ToolIcon(
                            if (private) Icons.Filled.Lock else Icons.Filled.Public,
                            if (private) "私密" else "公开",
                            active = private,
                            modifier = Modifier.weight(1f)
                        ) { private = !private }
                        ToolIcon(
                            Icons.Filled.Widgets, "卡片",
                            active = extension != null,
                            modifier = Modifier.weight(1f)
                        ) {
                            extensionInitialType = null
                            showExtensionDialog = true
                        }
                        ToolIcon(
                            Icons.Filled.MyLocation, "位置",
                            active = extension?.type == "LOCATION",
                            modifier = Modifier.weight(1f)
                        ) {
                            extensionInitialType = "LOCATION"
                            showExtensionDialog = true
                        }
                        ToolIcon(
                            Icons.Filled.Tag,
                            if (tags.isNotEmpty()) "话题·${tags.size}" else "话题",
                            active = showTagEditor || tags.isNotEmpty(),
                            modifier = Modifier.weight(1f)
                        ) { showTagEditor = !showTagEditor }
                        ToolIcon(
                            Icons.Filled.Schedule, "补记",
                            active = createdAtOverride != null,
                            modifier = Modifier.weight(1f)
                        ) { showTimeDialog = true }
                        ToolIcon(
                            if (expanded) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                            if (expanded) "收起" else "全屏",
                            modifier = Modifier.weight(1f)
                        ) { expanded = !expanded }
                    }
                }
            }
        }
    }

    if (showLayoutPicker) {
        LayoutPickerDialog(current = layout) { picked -> layout = picked; showLayoutPicker = false }
    }
    if (showExtensionDialog) {
        ExtensionEditorDialog(
            initial = extension,
            initialType = extensionInitialType,
            onSave = {
                extension = it
                showExtensionDialog = false
                extensionInitialType = null
            },
            onDismiss = {
                showExtensionDialog = false
                extensionInitialType = null
            }
        )
    }
    if (showTimeDialog) {
        TimeOverrideDialog(initial = createdAtOverride) { ts ->
            createdAtOverride = ts
            showTimeDialog = false
        }
    }
    if (showQualityDialog) {
        QualityPickerDialog(
            currentQuality = quality,
            currentMode = qualityMode,
            currentFormat = imageFormat
        ) { pickedMode, pickedQuality, pickedFormat ->
            qualityMode = pickedMode
            quality = pickedQuality
            if (pickedMode == "custom") customQuality = pickedQuality
            imageFormat = pickedFormat
            showQualityDialog = false
        }
    }

    editingImage?.let { item ->
        ImageEditDialog(
            uri = item.uri,
            onDone = { newUri ->
                editingImage = null
                replaceImage(item, newUri)
            },
            onDismiss = { editingImage = null }
        )
    }

    if (showPublishConfirm) {
        Ech0Dialog(
            title = if (editingEcho != null) "保存修改？" else "发布这条说说？",
            icon = Icons.Filled.Save,
            text = "发布前确认已开启，本操作会立即提交。",
            onDismissRequest = { showPublishConfirm = false },
            confirmText = "确认",
            onConfirm = {
                showPublishConfirm = false
                publish()
            },
            dismissText = "取消",
            onDismiss = { showPublishConfirm = false }
        )
    }

    if (showClosePrompt) {
        Ech0Dialog(
            title = "保留这条草稿？",
            icon = Icons.Filled.Save,
            onDismissRequest = { showClosePrompt = false },
            dismissText = null,
            confirmText = null
        ) {
            Text(
                "内容已自动保存为草稿。可以保留到草稿箱，或丢弃本次编辑。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .clickable { autoSaveOnDraftClose = !autoSaveOnDraftClose }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = autoSaveOnDraftClose,
                    onCheckedChange = { autoSaveOnDraftClose = it }
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    "以后自动保留，不再询问",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = {
                    showClosePrompt = false
                    autoSaveOnDraftClose = false
                }) {
                    Text("继续编辑", style = MaterialTheme.typography.labelLargeEmphasized)
                }
                TextButton(
                    onClick = {
                        showClosePrompt = false
                        closeWithDraftAction(false)
                    }
                ) {
                    Text(
                        "丢弃草稿",
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Button(
                    onClick = {
                        showClosePrompt = false
                        if (autoSaveOnDraftClose) {
                            scope.launch { Ech0Store.setPromptSaveDraft(false) }
                        }
                        closeWithDraftAction(true)
                    }
                ) {
                    Text("保留草稿", style = MaterialTheme.typography.labelLargeEmphasized)
                }
            }
        }
    }

    // Snackbar：Expressive 弹簧弹入 / 缩小淡出（容器常驻以播放退出动画）
    val lastToast = remember { mutableStateOf("") }
    toast?.let { message ->
        lastToast.value = message
        LaunchedEffect(message) {
            delay(1800)
            toast = null
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val reduceMotion = LocalReduceMotion.current
        AnimatedVisibility(
            visible = toast != null,
            enter = if (reduceMotion) fadeIn(tween(0)) else scaleIn(
                initialScale = 0.85f,
                animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
            ) + fadeIn(tween(120)),
            exit = if (reduceMotion) fadeOut(tween(0)) else fadeOut(tween(150)) + scaleOut(targetScale = 0.9f)
        ) {
            Snackbar { Text(lastToast.value) }
        }
    }
}

private fun extensionTypeLabel(type: String): String = when (type.uppercase()) {
    "WEBSITE" -> "网站"
    "VIDEO" -> "视频"
    "MUSIC" -> "音乐"
    "GITHUBPROJ" -> "GitHub"
    "LOCATION" -> "位置"
    "TWEET" -> "推文"
    else -> type
}

@Composable
private fun TopicChip(
    label: String,
    onClick: () -> Unit,
    selected: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    trailingContentDescription: String? = null
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = MaterialTheme.shapes.small,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.ech0PressScale(interaction, pressedScale = 0.94f)
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
            }
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            if (trailingIcon != null) {
                Spacer(Modifier.width(5.dp))
                Icon(
                    trailingIcon,
                    contentDescription = trailingContentDescription,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun StatusRow(
    text: String,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    onClear: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier
            .fillMaxWidth()
            .let { m -> if (onClick != null) m.clickable(onClick = onClick) else m }
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onClear, modifier = Modifier.size(30.dp)) {
                Icon(
                    Icons.Filled.Close, contentDescription = "清除",
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun ToolIcon(
    icon: ImageVector,
    label: String,
    active: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val reduceMotion = LocalReduceMotion.current
    val interaction = remember { MutableInteractionSource() }
    val morph by animateFloatAsState(
        targetValue = if (active) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "toolIconMorph"
    )
    val bg by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        animationSpec = tween(if (reduceMotion) 0 else 180),
        label = "toolIconBg"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (active) 1.08f else 1f,
        animationSpec = if (reduceMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "toolIconScale"
    )
    val badgeShape = rememberMorphShape(
        MaterialShapes.Circle,
        MaterialShapes.Cookie4Sided,
        morph
    )
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .ech0PressScale(interaction, pressedScale = 0.9f)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = badgeShape,
            color = bg,
            contentColor = if (active) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    icon,
                    label,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer {
                            scaleX = iconScale
                            scaleY = iconScale
                        }
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            label,
            style = if (active) MaterialTheme.typography.labelSmallEmphasized
            else MaterialTheme.typography.labelSmall,
            color = if (active) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

// ---------- 九宫格编辑器（QQ空间式：末位 + 号，逐张进度，单张重试） ----------
