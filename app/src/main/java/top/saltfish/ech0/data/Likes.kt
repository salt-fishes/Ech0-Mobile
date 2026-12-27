package top.saltfish.ech0.data

import androidx.compose.runtime.mutableStateMapOf

/**
 * 点赞控制器：
 * - 旧版服务端（< 5.9.5）只有 like 接口（fav_count +1），没有 unlike，点赞是单向的
 * - 5.9.5+ 服务端使用 reactions 接口，可点赞/取消，成功后以服务端聚合为准
 * - 本地先记录（乐观 UI），再发网络请求；请求失败自动回滚
 * - 同一帖在请求中忽略重复点击
 * - 点赞计数在会话内全局共享，列表页与详情页始终一致
 * - 友链远端帖子用 remote:<base>:<id> 作为 key，和本站帖子共用一套计数与已赞状态
 */
object LikeController {
    private val inFlight = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    /** 会话内统一计数（列表/详情共用） */
    private val counts = mutableStateMapOf<String, Int>()

    /** 本会话内本地调整过的帖子：服务端回包时不用覆盖本地计数，避免 +1 两次 */
    private val locallyAdjusted = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    /** 友链远端帖子的本地 key：持久化在 likedIds 里，重启后仍能显示已赞 */
    fun remoteKey(remoteBase: String, id: String): String =
        "remote:${remoteBase.trimEnd('/')}:$id"

    /** 用服务端数据校准计数；本会话内用户操作过的帖子保留本地值 */
    fun sync(id: String, serverCount: Int) {
        if (id !in locallyAdjusted || id !in counts) {
            counts[id] = serverCount
        }
    }

    fun count(id: String, fallback: Int): Int = counts[id] ?: fallback

    /** 本会话内是否已本地调整过（reactions 模式下忽略过期的服务端 reacted/count） */
    fun isLocallyAdjusted(id: String): Boolean = id in locallyAdjusted

    /** 切换实例 / 账号时清空会话计数与乐观状态 */
    fun reset() {
        inFlight.clear()
        counts.clear()
        locallyAdjusted.clear()
    }

    suspend fun like(id: String, baseCount: Int): Result<Unit> =
        likeKey(id, baseCount) { Ech0Api.likeEcho(id) }

    suspend fun likeRemote(remoteBase: String, id: String, baseCount: Int): Result<Unit> =
        likeKey(remoteKey(remoteBase, id), baseCount) {
            Ech0Api.remoteLikeEcho(remoteBase, id)
        }

    /**
     * Reactions 版点赞切换（5.9.5+）：
     * - 先乐观更新计数与本地已赞状态，再发 PUT / DELETE
     * - 成功后以服务端返回的 like 聚合（count, reacted）校准；空列表代表 0 且未赞
     * - 失败 / 取消时回滚计数与已赞状态
     */
    suspend fun toggleReaction(
        echoId: String,
        remoteBase: String?,
        baseCount: Int,
        currentlyLiked: Boolean
    ): Result<Unit> {
        val key = if (remoteBase == null) echoId else remoteKey(remoteBase, echoId)
        if (!inFlight.add(key)) return Result.success(Unit)
        val wantLiked = !currentlyLiked
        val beforeCount = counts[key] ?: baseCount
        val wasAdjusted = key in locallyAdjusted
        locallyAdjusted.add(key)
        counts[key] = (beforeCount + if (wantLiked) 1 else -1).coerceAtLeast(0)
        return try {
            Ech0Store.setLiked(key, wantLiked)
            val fresh = if (remoteBase == null) {
                if (wantLiked) Ech0Api.addReaction(echoId) else Ech0Api.removeReaction(echoId)
            } else {
                if (wantLiked) Ech0Api.remoteAddReaction(remoteBase, echoId)
                else Ech0Api.remoteRemoveReaction(remoteBase, echoId)
            }
            val (serverCount, serverReacted) = likeStateFromReactions(fresh)
            counts[key] = serverCount
            Ech0Store.setLiked(key, serverReacted)
            Result.success(Unit)
        } catch (e: Exception) {
            runCatching { Ech0Store.setLiked(key, currentlyLiked) }
            counts[key] = beforeCount
            if (!wasAdjusted) locallyAdjusted.remove(key)
            if (e.isCancellationLike()) throw e
            Result.failure(e)
        } finally {
            inFlight.remove(key)
        }
    }

    private suspend fun likeKey(
        key: String,
        baseCount: Int,
        request: suspend () -> Unit
    ): Result<Unit> {
        if (!inFlight.add(key)) return Result.success(Unit)
        if (key in Ech0Store.current.likedIds) {
            inFlight.remove(key)
            return Result.success(Unit)
        }
        val before = counts[key] ?: baseCount
        locallyAdjusted.add(key)
        counts[key] = before + 1
        return try {
            Ech0Store.setLiked(key, true)
            request()
            Result.success(Unit)
        } catch (e: Exception) {
            runCatching { Ech0Store.setLiked(key, false) }
            counts[key] = before
            Result.failure(e)
        } finally {
            inFlight.remove(key)
        }
    }
}
