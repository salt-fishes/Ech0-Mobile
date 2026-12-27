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
import top.saltfish.ech0.ui.common.Ech0ChoiceGroup
import top.saltfish.ech0.ui.common.Ech0ButtonGroup
import top.saltfish.ech0.ui.common.Ech0Dialog
import top.saltfish.ech0.ui.common.ech0PressScale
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

// ---------- 草稿箱 ----------

@Composable
fun DraftsScreen(
    onClose: () -> Unit,
    onEdit: (top.saltfish.ech0.publish.DraftPayload) -> Unit
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val drafts = remember { mutableStateListOf<top.saltfish.ech0.publish.DraftPayload>() }
    var pendingDelete by remember { mutableStateOf<top.saltfish.ech0.publish.DraftPayload?>(null) }
    LaunchedEffect(Unit) { runCatching { PendingFileDeletions.flush(context) } }
    LaunchedEffect(PublishBus.tick) {
        val latest = PublishStore.drafts()
        drafts.clear()
        drafts.addAll(latest)
    }

    Column(Modifier.fillMaxSize()) {
        OverlayTopBar("草稿箱", onClose)
        if (drafts.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    icon = Icons.AutoMirrored.Filled.Notes,
                    title = "暂无草稿",
                    hint = "在编辑器里保存的草稿会出现在这里"
                )
            }
            return
        }
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(drafts, key = { it.id }) { draft ->
                Box(Modifier.animateItem()) {
                    val draftInteraction = remember(draft.id) { androidx.compose.foundation.interaction.MutableInteractionSource() }
                    Card(
                        onClick = { onEdit(draft) },
                        interactionSource = draftInteraction,
                        shape = MaterialTheme.shapes.largeIncreased,
                        colors = ech0CardColors(),
                        border = ech0CardBorder(),
                        modifier = Modifier.ech0PressScale(draftInteraction, pressedScale = 0.98f)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    draft.content.ifBlank { "（无文字 · ${draft.images.size} 张图）" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    "${formatDateTime(draft.updatedAt)} · ${draft.images.size} 图${if (draft.private) " · 私密" else ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { pendingDelete = draft },
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "删除草稿",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Icon(
                                Icons.Filled.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { draft ->
        Ech0Dialog(
            title = "删除草稿？",
            icon = Icons.Filled.Delete,
            destructive = true,
            text = "删除后无法恢复。",
            onDismissRequest = { pendingDelete = null },
            confirmText = "删除",
            onConfirm = {
                pendingDelete = null
                drafts.remove(draft)
                scope.launch { PublishStore.discardDraft(context, draft) }
            },
            dismissText = "取消",
            onDismiss = { pendingDelete = null }
        )
    }
}

// ---------- 发布队列 ----------

@Composable
fun QueueScreen(onClose: () -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val queue = remember { mutableStateListOf<top.saltfish.ech0.publish.QueueItem>() }
    var pendingDelete by remember { mutableStateOf<top.saltfish.ech0.publish.QueueItem?>(null) }

    suspend fun refreshQueue() {
        val latest = PublishStore.queue()
        if (latest != queue.toList()) {
            queue.clear()
            queue.addAll(latest)
        }
    }

    LaunchedEffect(PublishBus.tick) { refreshQueue() }
    // 队列状态由 Worker 在后台更新：页面打开时轻量轮询，避免一直停在「发送中」
    LaunchedEffect(Unit) {
        while (true) {
            delay(1500)
            refreshQueue()
        }
    }

    Column(Modifier.fillMaxSize()) {
        OverlayTopBar("发布队列", onClose)
        if (queue.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                EmptyStateCard(
                    icon = Icons.Filled.Schedule,
                    title = "队列为空",
                    hint = "发布中的说说会在这里显示进度"
                )
            }
            return
        }
        LazyColumn(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(queue, key = { it.payload.id }) { item ->
                Box(Modifier.animateItem()) {
                    Card(
                        shape = MaterialTheme.shapes.largeIncreased,
                        colors = ech0CardColors(),
                        border = ech0CardBorder()
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val (stateColor, container) = when (item.state) {
                                    "running" -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primaryContainer
                                    "failed" -> MaterialTheme.colorScheme.error to MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant to ech0InsetColor()
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = container
                                ) {
                                    Text(
                                        when (item.state) {
                                            "running" -> "发送中"
                                            "failed" -> "失败"
                                            else -> "待发送"
                                        } + if (item.attempts > 0) " · 重试${item.attempts}次" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = stateColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                                Text(
                                    formatDateTime(item.enqueuedAt),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.size(6.dp))
                            Text(
                                item.payload.content.ifBlank { "（无文字 · ${item.payload.images.size} 图）" },
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            item.lastError?.let {
                                Text(
                                    it,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error,
                                    maxLines = 1
                                )
                            }
                            Spacer(Modifier.size(4.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val retryLabel = when (item.state) {
                                    "failed" -> "立即重试"
                                    "pending" -> "立即发送"
                                    else -> "发送中…"
                                }
                                TextButton(
                                    enabled = item.state != "running",
                                    onClick = {
                                        scope.launch {
                                            PublishStore.updateItem(
                                                item.copy(state = "pending", attempts = 0, lastError = null)
                                            )
                                            refreshQueue()
                                            PublishScheduler.kick(context)
                                        }
                                    }
                                ) { Text(retryLabel) }
                                TextButton(
                                    enabled = item.state != "running",
                                    onClick = { pendingDelete = item }
                                ) {
                                    Text(
                                        "删除",
                                        color = if (item.state != "running") MaterialTheme.colorScheme.error
                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { item ->
        Ech0Dialog(
            title = "删除这条待发说说？",
            icon = Icons.Filled.Delete,
            destructive = true,
            text = "删除后这条说说不会发布，已上传的临时文件也会清理。",
            onDismissRequest = { pendingDelete = null },
            confirmText = "删除",
            onConfirm = {
                pendingDelete = null
                scope.launch {
                    PublishStore.discardQueueItem(context, item)
                    refreshQueue()
                }
            },
            dismissText = "取消",
            onDismiss = { pendingDelete = null }
        )
    }
}
