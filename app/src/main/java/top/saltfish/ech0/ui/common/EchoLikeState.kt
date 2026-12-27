package top.saltfish.ech0.ui.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.saltfish.ech0.data.Ech0Store
import top.saltfish.ech0.data.LikeController
import top.saltfish.ech0.data.ReactionCount
import top.saltfish.ech0.data.isServerLiked
import top.saltfish.ech0.data.likeBaseCount
import top.saltfish.ech0.data.localServerCaps
import top.saltfish.ech0.data.remoteServerCaps
import top.saltfish.ech0.data.userMessage

/** 首页 / 友链 / 详情共用的点赞 UI 状态 */
@Stable
class EchoLikeState(
    val liked: Boolean,
    val likeCount: Int,
    val enabled: Boolean,
    val scale: Float,
    val onLikeClick: () -> Unit
)

/**
 * 统一的点赞状态机（按服务端版本自动适配）：
 * - < 5.9.5：旧 like 接口单向点赞，计数取 fav_count；已赞状态来自 Ech0Store.likedIds
 * - >= 5.9.5：reactions 接口可点赞/取消，计数与 reacted 取 reactions[key = "like"]，
 *   乐观更新失败回滚，成功后以服务端聚合为准；本会话本地调整优先，避免过期列表回跳
 * - 计数走 LikeController 的会话级共享状态，列表与详情始终保持一致
 */
@Composable
fun rememberEchoLike(
    echoId: String,
    favCount: Int,
    reactions: List<ReactionCount> = emptyList(),
    remoteBase: String? = null,
    onError: ((String) -> Unit)? = null
): EchoLikeState {
    val scope = rememberCoroutineScope()
    val reduceMotion = LocalReduceMotion.current
    val caps = if (remoteBase == null) localServerCaps() else remoteServerCaps(remoteBase)
    val likeKey = remember(echoId, remoteBase) {
        if (remoteBase == null) echoId else LikeController.remoteKey(remoteBase, echoId)
    }
    val storedLiked = likeKey in Ech0Store.current.likedIds
    val serverLiked = isServerLiked(caps, reactions)
    val adjusted = LikeController.isLocallyAdjusted(likeKey)
    val resolvedLiked =
        if (caps.usesReactions && !adjusted) storedLiked || serverLiked else storedLiked
    var optimistic by remember(likeKey) { mutableStateOf<Boolean?>(null) }
    val liked = optimistic ?: resolvedLiked
    var busy by remember(likeKey) { mutableStateOf(false) }
    var pulse by remember(likeKey) { mutableStateOf(false) }

    val baseCount = likeBaseCount(caps, favCount, reactions)
    LaunchedEffect(likeKey, baseCount, caps.usesReactions) {
        LikeController.sync(likeKey, baseCount)
    }
    val scale by animateFloatAsState(
        targetValue = if (pulse && !reduceMotion) 1.35f else 1f,
        animationSpec = if (reduceMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "echoLike"
    )
    LaunchedEffect(pulse) {
        if (pulse) {
            delay(220)
            pulse = false
        }
    }
    val likeCount = LikeController.count(likeKey, baseCount)

    fun reportFailure(error: Throwable?) {
        val message = error?.userMessage() ?: "点赞失败，请稍后重试"
        onError?.invoke(message)
        AppMessages.show(message)
    }

    return EchoLikeState(
        liked = liked,
        likeCount = likeCount,
        enabled = !busy,
        scale = scale,
        onLikeClick = {
            if (!busy) {
                if (caps.usesReactions) {
                    val wantLiked = !liked
                    busy = true
                    optimistic = wantLiked
                    if (wantLiked) pulse = true
                    scope.launch {
                        val result = LikeController.toggleReaction(
                            echoId = echoId,
                            remoteBase = remoteBase,
                            baseCount = baseCount,
                            currentlyLiked = liked
                        )
                        optimistic = null
                        if (result.isFailure) reportFailure(result.exceptionOrNull())
                        busy = false
                    }
                } else if (liked) {
                    AppMessages.show("已赞过 · 服务端不支持取消点赞")
                } else {
                    busy = true
                    pulse = true
                    optimistic = true
                    scope.launch {
                        val result = if (remoteBase == null) {
                            LikeController.like(echoId, favCount)
                        } else {
                            LikeController.likeRemote(remoteBase, echoId, favCount)
                        }
                        if (result.isFailure) {
                            optimistic = null
                            reportFailure(result.exceptionOrNull())
                        } else {
                            optimistic = null
                        }
                        busy = false
                    }
                }
            }
        }
    )
}
