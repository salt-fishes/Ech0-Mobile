package top.saltfish.ech0.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.saltfish.ech0.data.Ech0Store

data class CommentIdentity(
    val nickname: String,
    val email: String,
    val website: String
)

/**
 * 评论输入区：默认身份开启时自动带入昵称 / 邮箱 / 网站；
 * 关闭后每次展开三个字段，也可在输入区里临时修改。
 */
@Composable
fun CommentComposer(
    hint: String?,
    sending: Boolean,
    replyToName: String?,
    resetKey: Int,
    onCancelReply: () -> Unit,
    onSubmit: (CommentIdentity, String) -> Unit,
    onDraftChange: ((String) -> Unit)? = null,
    initialDraft: String = "",
    focusSignal: Int = 0,
    modifier: Modifier = Modifier,
    /** 非空时在面板顶部显示把手与收起按钮（按需展开场景使用） */
    onDismiss: (() -> Unit)? = null
) {
    val store = Ech0Store.current
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    var useDefault by remember { mutableStateOf(store.commentUseDefault) }
    var nickname by remember {
        mutableStateOf(store.commentNickname.ifBlank { store.username.ifBlank { "游客" } })
    }
    var email by remember { mutableStateOf(store.commentEmail) }
    var website by remember { mutableStateOf(store.commentWebsite) }
    var content by remember { mutableStateOf(initialDraft) }
    var showIdentityEditor by remember { mutableStateOf(false) }
    var pendingSubmit by remember { mutableStateOf<Pair<CommentIdentity, String>?>(null) }
    var pendingIdentitySave by remember { mutableStateOf<Pair<CommentIdentity, String>?>(null) }
    var identityPromptShown by remember { mutableStateOf(false) }
    val fieldShape = RoundedCornerShape(18.dp)

    // 父级异步恢复草稿时只填充一次，避免每次输入都把光标重置到末尾
    LaunchedEffect(initialDraft) {
        if (content.isBlank() && initialDraft.isNotBlank()) {
            content = initialDraft
        }
    }

    // 评论身份按实例 / 账号隔离；旧版本全局身份只迁移到当前实例
    LaunchedEffect(store.baseUrl, store.username) {
        val stored = Ech0Store.currentCommentIdentity() ?: return@LaunchedEffect
        useDefault = stored.useDefault
        nickname = stored.nickname.ifBlank { store.username.ifBlank { "游客" } }
        email = stored.email
        website = stored.website
    }

    LaunchedEffect(resetKey) {
        if (resetKey > 0) {
            content = ""
            onDraftChange?.invoke("")
        }
    }

    // 点评论开始回复：自动聚焦并弹出输入法，不再显示「回复 xx（取消）」那一行
    LaunchedEffect(replyToName) {
        if (replyToName != null) {
            delay(120)
            runCatching { focusRequester.requestFocus() }
            keyboard?.show()
        }
    }

    // 从详情页「评论」按钮 / 卡片评论入口触发：滚动后聚焦输入框
    LaunchedEffect(focusSignal) {
        if (focusSignal > 0) {
            delay(160)
            runCatching { focusRequester.requestFocus() }
            keyboard?.show()
        }
    }

    val identity = CommentIdentity(
        nickname = nickname.ifBlank { store.username.ifBlank { "游客" } },
        email = email.trim(),
        website = website.trim()
    )

    fun submit(identity: CommentIdentity, text: String, saveAsDefault: Boolean) {
        if (saveAsDefault) {
            useDefault = true
            scope.launch {
                Ech0Store.setCommentIdentity(
                    nickname = identity.nickname,
                    email = identity.email,
                    website = identity.website,
                    useDefault = true
                )
            }
        }
        if (Ech0Store.current.commentConfirm) {
            pendingSubmit = identity to text
        } else {
            onSubmit(identity, text)
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        tonalElevation = 3.dp,
        shadowElevation = 6.dp
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            if (onDismiss != null) {
                Box(Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 2.dp)) {
                    Box(
                        Modifier
                            .align(Alignment.Center)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.align(Alignment.CenterEnd).size(32.dp)
                    ) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "收起评论输入",
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            hint?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.labelSmallEmphasized,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp)
                )
            }
            val reduceMotion = LocalReduceMotion.current
            AnimatedVisibility(
                visible = replyToName != null,
                enter = expandVertically(tween(if (reduceMotion) 0 else 180)) + fadeIn(tween(if (reduceMotion) 0 else 140)),
                exit = shrinkVertically(tween(if (reduceMotion) 0 else 150)) + fadeOut(tween(if (reduceMotion) 0 else 100))
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, end = 2.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "回复 ${replyToName.orEmpty()}",
                        style = MaterialTheme.typography.labelMediumEmphasized,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onCancelReply,
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 8.dp,
                            vertical = 0.dp
                        )
                    ) {
                        Text("取消回复", style = MaterialTheme.typography.labelSmallEmphasized)
                    }
                }
            }
        // 身份摘要：单行展示，完整编辑收进弹窗（昵称 / 邮箱 / 网站 / 保存为默认）
        val identityReady = identity.email.isNotBlank()
        Row(
            Modifier.fillMaxWidth().padding(start = 6.dp, end = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                if (identityReady) "以 ${identity.nickname} 评论" else "评论需先填写昵称和邮箱",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            TextButton(
                onClick = { showIdentityEditor = true },
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Text(
                    if (identityReady) "修改身份" else "填写身份",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = content,
            onValueChange = {
                if (it.length <= 500) {
                    content = it
                    onDraftChange?.invoke(it)
                }
            },
            placeholder = {
                Text(if (replyToName != null) "回复 $replyToName…" else "说两句…")
            },
            maxLines = 4,
            shape = fieldShape,
            trailingIcon = {
                IconButton(
                    onClick = {
                        if (content.isNotBlank() && !sending) {
                            val text = content.trim()
                            if (identity.email.isBlank()) {
                                // 身份不完整：先打开身份编辑，不发送也不清空正文
                                showIdentityEditor = true
                            } else if (!useDefault && !identityPromptShown) {
                                pendingIdentitySave = identity to text
                            } else {
                                submit(identity, text, saveAsDefault = false)
                            }
                        }
                    },
                    enabled = !sending && content.isNotBlank()
                ) {
                    if (sending) {
                        Ech0Loading(size = 22.dp, contained = true)
                    } else {
                        Icon(
                            Icons.Filled.Send,
                            contentDescription = "发送",
                            tint = if (content.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                            else MaterialTheme.colorScheme.primary
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .onFocusChanged { focusState ->
                    // 点界面其他位置取消回复；已经写了评论草稿时保留回复目标
                    if (!focusState.isFocused && replyToName != null && content.isBlank() && !sending) {
                        onCancelReply()
                    }
                }
        )
        }
    }

    pendingSubmit?.let { pending ->
        Ech0Dialog(
            title = "发送评论？",
            text = pending.second,
            icon = Icons.Filled.Send,
            confirmText = "发送",
            onConfirm = {
                pendingSubmit = null
                onSubmit(pending.first, pending.second)
            },
            dismissText = "取消",
            onDismiss = { pendingSubmit = null },
            onDismissRequest = { pendingSubmit = null }
        )
    }

    pendingIdentitySave?.let { pending ->
        Ech0Dialog(
            title = "保存为默认身份？",
            icon = Icons.Filled.Person,
            text = "下次评论会自动填入「${pending.first.nickname}」的身份信息，可在「修改身份」里调整。",
            confirmText = "保存并发送",
            onConfirm = {
                pendingIdentitySave = null
                identityPromptShown = true
                submit(pending.first, pending.second, saveAsDefault = true)
            },
            dismissText = "仅本次发送",
            onDismiss = {
                pendingIdentitySave = null
                identityPromptShown = true
                submit(pending.first, pending.second, saveAsDefault = false)
            },
            onDismissRequest = { pendingIdentitySave = null }
        )
    }

    if (showIdentityEditor) {
        var editNickname by remember { mutableStateOf(identity.nickname) }
        var editEmail by remember { mutableStateOf(identity.email) }
        var editWebsite by remember { mutableStateOf(identity.website) }
        var saveDefault by remember { mutableStateOf(useDefault) }
        Ech0Dialog(
            title = "评论身份",
            icon = Icons.Filled.Person,
            onDismissRequest = { showIdentityEditor = false },
            confirmText = "保存",
            confirmEnabled = editEmail.isNotBlank(),
            onConfirm = {
                nickname = editNickname
                email = editEmail
                website = editWebsite
                useDefault = saveDefault
                scope.launch {
                    Ech0Store.setCommentIdentity(
                        nickname = editNickname.trim(),
                        email = editEmail.trim(),
                        website = editWebsite.trim(),
                        useDefault = saveDefault
                    )
                }
                showIdentityEditor = false
            },
            dismissText = "取消",
            onDismiss = { showIdentityEditor = false }
        ) {
            OutlinedTextField(
                value = editNickname,
                onValueChange = { editNickname = it },
                label = { Text("昵称") },
                singleLine = true,
                shape = fieldShape,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = editEmail,
                onValueChange = { editEmail = it },
                label = { Text("邮箱（必填，不公开）") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = fieldShape,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = editWebsite,
                onValueChange = { editWebsite = it },
                label = { Text("网站（可选）") },
                singleLine = true,
                shape = fieldShape,
                modifier = Modifier.fillMaxWidth()
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "保存为默认身份",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = saveDefault, onCheckedChange = { saveDefault = it })
            }
        }
    }
}
