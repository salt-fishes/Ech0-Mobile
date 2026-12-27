@file:OptIn(ExperimentalMaterial3Api::class)

package top.saltfish.ech0.ui.detail

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.saltfish.ech0.data.Ech0Api
import top.saltfish.ech0.data.Ech0Store
import top.saltfish.ech0.data.Echo
import top.saltfish.ech0.data.canManageEcho
import top.saltfish.ech0.data.PublicComment
import top.saltfish.ech0.data.isCancellationLike
import top.saltfish.ech0.data.net.hostOf
import top.saltfish.ech0.data.repo.CommentSubmitOutcome
import top.saltfish.ech0.data.repo.CommentSubmitter
import top.saltfish.ech0.data.repo.EchoDetailRepository
import top.saltfish.ech0.data.repo.EchoDetailTarget
import top.saltfish.ech0.data.userMessage
import top.saltfish.ech0.ui.common.AppMessages
import top.saltfish.ech0.ui.common.Avatar
import top.saltfish.ech0.ui.common.CommentComposer
import top.saltfish.ech0.ui.common.CommentIdentity
import top.saltfish.ech0.ui.common.EchoActionsRow
import top.saltfish.ech0.ui.common.EchoContent
import top.saltfish.ech0.ui.common.EchoShareAction
import top.saltfish.ech0.ui.common.Ech0AnimatedText
import top.saltfish.ech0.ui.common.Ech0Loading
import top.saltfish.ech0.ui.common.Ech0OverlayTopBar
import top.saltfish.ech0.ui.common.LocalReduceMotion
import top.saltfish.ech0.ui.common.ech0Enter
import top.saltfish.ech0.ui.common.ech0PressScale
import top.saltfish.ech0.ui.common.ErrorCard
import top.saltfish.ech0.ui.common.UserAvatar
import top.saltfish.ech0.ui.common.ech0CardBorder
import top.saltfish.ech0.ui.common.ech0CardColors
import top.saltfish.ech0.ui.common.ech0InsetColor
import top.saltfish.ech0.ui.common.echoCardKey
import top.saltfish.ech0.ui.common.echoImageAspects
import top.saltfish.ech0.ui.common.echoImageKeys
import top.saltfish.ech0.ui.common.echoRemoteCardKey
import top.saltfish.ech0.ui.common.echoSharedBounds
import top.saltfish.ech0.ui.common.echoSharedElement
import top.saltfish.ech0.ui.common.exportPostOf
import top.saltfish.ech0.ui.common.formatDateTime
import top.saltfish.ech0.ui.common.formatTime
import top.saltfish.ech0.ui.common.imageUrlsOf
import top.saltfish.ech0.ui.common.rememberEchoLike
import top.saltfish.ech0.ui.common.shareTextOf
import top.saltfish.ech0.ui.common.threadComments
import top.saltfish.ech0.ui.events.CommentFocusBus
import top.saltfish.ech0.ui.events.ExportImageBus
import top.saltfish.ech0.ui.events.ImageViewerBus

/**
 * 说说详情（本站 / 友链远端共用）：
 * 数据读取、缓存、评论提交与点赞逻辑分别收口在 EchoDetailRepository / CommentSubmitter / rememberEchoLike，
 * 这里只保留界面与本地交互状态；差异点由 EchoDetailTarget 分支承载。
 */
@Composable
fun EchoDetailScreen(
    target: EchoDetailTarget,
    onClose: () -> Unit,
    onEdit: ((Echo) -> Unit)? = null
) {
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val listState = rememberLazyListState()
    val remote = target as? EchoDetailTarget.Remote
    val cached = remember(target) { EchoDetailRepository.loadCache(context, target) }
    var echo by remember(target) { mutableStateOf(cached?.echo) }
    var serverName by remember(target) { mutableStateOf(cached?.serverName.orEmpty()) }
    var serverLogo by remember(target) { mutableStateOf(cached?.serverLogo) }
    var error by remember(target) { mutableStateOf<String?>(null) }
    var reloadKey by remember(target) { mutableIntStateOf(0) }
    val comments = remember(target) {
        mutableStateListOf<PublicComment>().apply {
            cached?.comments?.let { addAll(it) }
        }
    }
    var commentsLoading by remember(target) { mutableStateOf(cached == null) }

    var replyTo by remember(target) { mutableStateOf<PublicComment?>(null) }
    var commentDraft by remember(target) { mutableStateOf("") }
    var commentDraftLoaded by remember(target) { mutableStateOf(false) }
    var sending by remember(target) { mutableStateOf(false) }
    var commentHint by remember(target) { mutableStateOf<String?>(null) }
    var commentResetKey by remember(target) { mutableIntStateOf(0) }
    var commentSort by remember(target) { mutableStateOf(Ech0Store.current.commentSort) }
    var commentFocusTick by remember(target) { mutableIntStateOf(0) }
    // 评论输入面板默认收起，仅点击「评论 / 写评论 / 回复某条评论」或从评论入口进入时展开
    var composerVisible by remember(target) { mutableStateOf(false) }

    fun closeComposer() {
        composerVisible = false
        replyTo = null
        focusManager.clearFocus()
        keyboard?.hide()
    }

    // 面板收起时提示通过全局 Snackbar 展示；展开时成功类提示短暂显示后自动收起
    LaunchedEffect(commentHint) {
        val h = commentHint ?: return@LaunchedEffect
        if (h == "发送中…") return@LaunchedEffect
        if (!composerVisible) {
            AppMessages.show(h)
            commentHint = null
            return@LaunchedEffect
        }
        if (h == "评论成功" || h == "已提交，待站长审核" ||
            h == "已提交，待对方站长审核" || h == "链接已复制"
        ) {
            delay(2600)
            if (commentHint == h) commentHint = null
        }
    }

    LaunchedEffect(target) {
        commentDraft = Ech0Store.commentDraft(target.draftKey)
        commentDraftLoaded = true
    }
    LaunchedEffect(commentDraft, commentDraftLoaded, target) {
        if (!commentDraftLoaded) return@LaunchedEffect
        delay(600)
        Ech0Store.saveCommentDraft(target.draftKey, commentDraft)
    }

    // 从首页 / 友链的评论按钮进入时自动展开并聚焦输入框
    LaunchedEffect(target) {
        if (CommentFocusBus.consume(target.focusKey)) {
            composerVisible = true
            commentFocusTick++
        }
    }

    val like = rememberEchoLike(
        echoId = target.echoId,
        favCount = echo?.fav_count ?: 0,
        reactions = echo?.reactions ?: emptyList(),
        remoteBase = remote?.base,
        onError = { commentHint = it }
    )

    LaunchedEffect(target, reloadKey) {
        if (echo == null) error = null
        try {
            val fetched = EchoDetailRepository.fetch(target) ?: return@LaunchedEffect
            echo = fetched.echo
            if (target is EchoDetailTarget.Remote && fetched.serverName != null) {
                serverName = fetched.serverName
                serverLogo = fetched.serverLogo
            }
            if (fetched.comments != null) {
                comments.clear()
                comments.addAll(fetched.comments)
            }
            EchoDetailRepository.saveCache(
                context = context,
                target = target,
                echo = fetched.echo,
                comments = comments.toList(),
                serverName = serverName,
                serverLogo = serverLogo
            )
        } catch (e: Exception) {
            if (e.isCancellationLike()) return@LaunchedEffect
            if (echo == null) error = e.userMessage()
        } finally {
            commentsLoading = false
        }
    }

    fun submitComment(identity: CommentIdentity, content: String) {
        if (content.isBlank() || sending) return
        if (identity.email.isBlank()) {
            commentHint = "请先填写邮箱（Ech0 要求，不会公开）"
            return
        }
        sending = true
        commentHint = "发送中…"
        val parentId = replyTo?.id
        scope.launch {
            try {
                val outcome = CommentSubmitter.submit(
                    target = target,
                    parentId = parentId,
                    nickname = identity.nickname,
                    email = identity.email,
                    website = identity.website,
                    content = content,
                    onHint = { commentHint = it }
                )
                when (outcome) {
                    is CommentSubmitOutcome.Closed -> {
                        commentHint = if (outcome.remote) "对方站长已关闭评论" else "站长已关闭评论"
                    }
                    is CommentSubmitOutcome.Failure -> commentHint = outcome.message
                    is CommentSubmitOutcome.Success -> {
                        replyTo = null
                        commentDraft = ""
                        commentResetKey++
                        composerVisible = false
                        focusManager.clearFocus()
                        keyboard?.hide()
                        commentHint = when {
                            outcome.status != "pending" -> "评论成功"
                            target is EchoDetailTarget.Remote -> "已提交，待对方站长审核"
                            else -> "已提交，待站长审核"
                        }
                        val fresh = when (target) {
                            is EchoDetailTarget.Local ->
                                runCatching { Ech0Api.comments(target.echoId) }.getOrNull()
                            is EchoDetailTarget.Remote ->
                                runCatching { Ech0Api.remoteComments(target.base, target.echoId) }.getOrNull()
                        }
                        if (fresh != null) {
                            comments.clear()
                            comments.addAll(fresh)
                            echo?.let { current ->
                                EchoDetailRepository.saveCache(
                                    context = context,
                                    target = target,
                                    echo = current,
                                    comments = comments.toList(),
                                    serverName = serverName,
                                    serverLogo = serverLogo
                                )
                            }
                        }
                        scope.launch { runCatching { listState.animateScrollToItem(2) } }
                    }
                }
            } finally {
                sending = false
            }
        }
    }

    val reduceMotion = LocalReduceMotion.current
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // 返回键优先收起评论输入面板，再退出详情
    BackHandler(enabled = composerVisible) { closeComposer() }

    Column(
        Modifier
            .fillMaxSize()
            .pointerInput(replyTo?.id, commentDraft.isBlank()) {
                awaitPointerEventScope {
                    while (true) {
                        awaitFirstDown(requireUnconsumed = false)
                        val up = waitForUpOrCancellation()
                        if (up != null && !up.isConsumed && replyTo != null && commentDraft.isBlank()) {
                            replyTo = null
                            focusManager.clearFocus()
                        }
                    }
                }
            }
    ) {
        // 顶栏
        Ech0OverlayTopBar(
            title = "说说详情",
            onClose = onClose,
            actions = {
                when (target) {
                    is EchoDetailTarget.Local -> {
                        val current = echo
                        if (current != null && canManageEcho(Ech0Store.current, current) && onEdit != null) {
                            IconButton(onClick = { onEdit(current) }) {
                                Icon(Icons.Filled.Edit, contentDescription = "编辑")
                            }
                        }
                    }
                    is EchoDetailTarget.Remote -> {
                        IconButton(onClick = {
                            runCatching { uriHandler.openUri(target.pageUrl) }
                        }) {
                            Icon(Icons.Filled.OpenInNew, contentDescription = "在浏览器打开")
                        }
                    }
                }
            }
        )

        error?.let { err ->
            Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.TopCenter) {
                ErrorCard(
                    message = err,
                    onRetry = {
                        error = null
                        reloadKey++
                    }
                )
            }
            return@Column
        }

        val e = echo ?: run {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Ech0Loading(size = 40.dp)
            }
            return@Column
        }
        val orderedComments = if (commentSort == "newest") {
            comments.reversed()
        } else {
            comments
        }
        val threads = threadComments(orderedComments)
        val imageBase = remote?.base ?: ""
        val imageKeys = remember(e, imageBase) { echoImageKeys(e, imageBase) }
        val shareUrl = if (remote != null) remote.pageUrl else "${Ech0Api.base()}/echo/${target.echoId}"

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().weight(1f),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 6.dp,
                bottom = 24.dp + if (composerVisible) 0.dp else navBottom
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val sharedCard = Modifier.echoSharedBounds(
                    if (remote != null) echoRemoteCardKey(remote.base, e) else echoCardKey(e)
                )
                Card(
                    modifier = sharedCard,
                    shape = MaterialTheme.shapes.largeIncreased,
                    colors = ech0CardColors(),
                    border = ech0CardBorder()
                ) {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (remote != null) {
                                Avatar(e.username, 38.dp, url = serverLogo)
                            } else {
                                UserAvatar(e.username, 38.dp)
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    if (remote != null) {
                                        e.username.ifBlank { serverName.ifBlank { "匿名" } }
                                    } else {
                                        e.username.ifBlank { "匿名" }
                                    },
                                    style = MaterialTheme.typography.titleSmallEmphasized
                                )
                                Text(
                                    formatDateTime(e.created_at) + if (e.private) " · 私密" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (remote != null) {
                                    Text(
                                        "来自 ${serverName.ifBlank { hostOf(remote.base) }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (like.likeCount > 0) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Whatshot,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Ech0AnimatedText(
                                        text = " ${like.likeCount}",
                                        style = MaterialTheme.typography.labelMediumEmphasized,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        EchoContent(
                            echo = e,
                            baseUrl = imageBase,
                            markdownStyle = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                            collapsible = false,
                            blockSpacing = 12.dp,
                            trailingSpacing = 0.dp,
                            tagLimit = null,
                            metingSourceBase = remote?.base,
                            imageModifier = { i ->
                                imageKeys.getOrNull(i)?.let { key ->
                                    Modifier.echoSharedElement(key)
                                } ?: Modifier
                            },
                            onImageClick = { index, origins ->
                                ImageViewerBus.open(
                                    urls = imageUrlsOf(e.echo_files, imageBase),
                                    initialIndex = index,
                                    keys = imageKeys,
                                    origins = origins,
                                    aspects = echoImageAspects(e)
                                )
                            }
                        )
                    }
                }
            }

            item {
                val clipboard = LocalClipboardManager.current
                val shareItems = buildList {
                    add(EchoShareAction("分享文字与链接", Icons.Filled.Share) {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareTextOf(e.content, shareUrl))
                        }
                        context.startActivity(Intent.createChooser(intent, "分享说说"))
                    })
                    add(EchoShareAction("复制链接", Icons.Filled.Link) {
                        clipboard.setText(AnnotatedString(shareUrl))
                        commentHint = "链接已复制"
                    })
                    if (remote == null) {
                        add(EchoShareAction("在浏览器打开", Icons.Filled.OpenInNew) {
                            runCatching { uriHandler.openUri(shareUrl) }
                        })
                    }
                    add(EchoShareAction("导出为图片", Icons.Filled.SaveAlt) {
                        if (remote == null) {
                            ExportImageBus.open(exportPostOf(e))
                        } else {
                            ExportImageBus.open(
                                exportPostOf(
                                    echo = e,
                                    baseUrl = remote.base,
                                    sourceName = serverName.ifBlank { hostOf(remote.base) }
                                )
                            )
                        }
                    })
                }
                EchoActionsRow(
                    liked = like.liked,
                    likeCount = like.likeCount,
                    likeEnabled = like.enabled,
                    likeScale = like.scale,
                    onLikeClick = like.onLikeClick,
                    commentLabel = "评论 ${comments.size}",
                    onComment = {
                        composerVisible = true
                        commentFocusTick++
                        scope.launch { runCatching { listState.animateScrollToItem(2) } }
                    },
                    shareItems = shareItems
                )
            }

            item(key = "comments") {
                Surface(
                    shape = MaterialTheme.shapes.largeIncreased,
                    color = ech0InsetColor(),
                    modifier = Modifier.fillMaxWidth().ech0Enter(key = "detail_comments")
                ) {
                    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 8.dp, top = 2.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Ech0AnimatedText(
                                text = "评论 ${comments.size}",
                                style = MaterialTheme.typography.titleSmallEmphasized
                            )
                            Spacer(Modifier.weight(1f))
                            if (comments.isNotEmpty()) {
                                val newestFirst = commentSort == "newest"
                                TextButton(
                                    onClick = {
                                        val next = if (newestFirst) "oldest" else "newest"
                                        commentSort = next
                                        scope.launch {
                                            Ech0Store.setCommentSort(next)
                                            AppMessages.show(
                                                if (next == "newest") "评论排序：最新在前"
                                                else "评论排序：最早在前"
                                            )
                                        }
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.SwapVert,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        if (newestFirst) "最新在前" else "最早在前",
                                        style = MaterialTheme.typography.labelMediumEmphasized
                                    )
                                }
                            }
                        }
                        if (commentsLoading && comments.isEmpty()) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Ech0Loading(size = 18.dp, contained = true)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "评论加载中…",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (comments.isEmpty() && !commentsLoading) {
                            Text(
                                "还没有评论，来说两句吧",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                            )
                        }
                        threads.forEach { thread ->
                            CommentRow(
                                comment = thread.root,
                                serverLogo = serverLogo,
                                echoUsername = e.username,
                                useServerAvatar = remote != null,
                                onReply = {
                                    replyTo = thread.root
                                    composerVisible = true
                                }
                            )
                            thread.replies.forEach { reply ->
                                CommentRow(
                                    comment = reply,
                                    serverLogo = serverLogo,
                                    echoUsername = e.username,
                                    useServerAvatar = remote != null,
                                    onReply = {
                                        replyTo = reply
                                        composerVisible = true
                                    },
                                    compact = true
                                )
                            }
                        }
                        if (!composerVisible) {
                            FilledTonalButton(
                                onClick = {
                                    composerVisible = true
                                    commentFocusTick++
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("写评论", style = MaterialTheme.typography.labelLargeEmphasized)
                            }
                        }
                    }
                }
            }
        }

        // 评论输入区：默认收起，点击「评论 / 写评论 / 回复」后展开并聚焦
        AnimatedVisibility(
            visible = composerVisible,
            enter = if (reduceMotion) {
                fadeIn(tween(0))
            } else {
                slideInVertically(tween(220)) { it / 3 } + fadeIn(tween(160))
            },
            exit = if (reduceMotion) {
                fadeOut(tween(0))
            } else {
                slideOutVertically(tween(180)) { it / 3 } + fadeOut(tween(120))
            }
        ) {
            CommentComposer(
                hint = commentHint,
                sending = sending,
                replyToName = replyTo?.nickname,
                resetKey = commentResetKey,
                focusSignal = commentFocusTick,
                onCancelReply = {
                    replyTo = null
                    focusManager.clearFocus()
                },
                onDismiss = { closeComposer() },
                onDraftChange = { commentDraft = it },
                initialDraft = commentDraft,
                onSubmit = { identity, content -> submitComment(identity, content) }
            )
        }
    }
}

@Composable
private fun CommentRow(
    comment: PublicComment,
    serverLogo: String?,
    echoUsername: String,
    useServerAvatar: Boolean,
    onReply: () -> Unit,
    compact: Boolean = false
) {
    val interaction = remember { MutableInteractionSource() }
    Row(
        Modifier
            .fillMaxWidth()
            .ech0PressScale(interaction, pressedScale = 0.985f)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onReply
            )
            .padding(
                start = if (compact) 48.dp else 16.dp,
                end = 16.dp,
                top = 6.dp,
                bottom = 6.dp
            )
    ) {
        val avatarSize = if (compact) 24.dp else 32.dp
        if (useServerAvatar) {
            Avatar(
                comment.nickname,
                avatarSize,
                url = if (comment.nickname == echoUsername) serverLogo else null
            )
        } else {
            UserAvatar(comment.nickname, avatarSize)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    comment.nickname.ifBlank { "游客" },
                    style = MaterialTheme.typography.labelLargeEmphasized
                )
                if (comment.hot) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.Filled.Whatshot, contentDescription = "热评",
                        tint = androidx.compose.ui.graphics.Color(0xFFFF8D28),
                        modifier = Modifier.size(14.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    formatTime(comment.created_at),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                comment.content,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp)
            )
            if (comment.status != "approved") {
                Spacer(Modifier.height(3.dp))
                Text(
                    "（待审核）",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "回复",
                style = MaterialTheme.typography.labelSmallEmphasized,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
