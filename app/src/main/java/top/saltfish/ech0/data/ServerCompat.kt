package top.saltfish.ech0.data

import androidx.compose.runtime.mutableStateMapOf
import top.saltfish.ech0.data.net.canonicalBaseUrl

/**
 * 服务端语义版本号（只比较 major.minor.patch）。
 * 解析范围：`v6.0.1`、`6.0.1`、`6.0.1-dev`、`5.9` 等；无法解析时调用方按旧版兜底。
 */
data class ServerVersion(val major: Int, val minor: Int, val patch: Int) :
    Comparable<ServerVersion> {
    override fun compareTo(other: ServerVersion): Int =
        compareValuesBy(this, other, { it.major }, { it.minor }, { it.patch })
}

/**
 * 服务端版本决定的能力差异（阈值来自 Ech0 服务端 CHANGELOG）：
 * - 5.9.5：点赞改为 emoji reactions，移除 `/api/echo/like/{id}` 与 `fav_count`
 * - 6.0.0：`owner` 并入 `admin`，普通成员也可发布；Meting 只使用站点配置，不再回退公共实例
 */
data class ServerCaps(
    val usesReactions: Boolean,
    val memberPublish: Boolean,
    val metingRequiresConfig: Boolean
) {
    companion object {
        /** 未知版本 / 旧版服务端的默认能力，与兼容逻辑一致 */
        val Legacy = ServerCaps(
            usesReactions = false,
            memberPublish = false,
            metingRequiresConfig = false
        )
    }
}

private val MinReactionsVersion = ServerVersion(5, 9, 5)
private val MinMemberPublishVersion = ServerVersion(6, 0, 0)
private val ServerVersionRegex =
    Regex("""^[vV]?(\d+)(?:\.(\d+))?(?:\.(\d+))?(?:[-+._].*)?$""")

private const val LikeReactionKey = "like"

fun parseServerVersion(raw: String?): ServerVersion? {
    val text = raw?.trim().orEmpty()
    if (text.isEmpty()) return null
    val match = ServerVersionRegex.matchEntire(text) ?: return null
    val major = match.groupValues[1].toIntOrNull() ?: return null
    val minor = match.groupValues[2].toIntOrNull() ?: 0
    val patch = match.groupValues[3].toIntOrNull() ?: 0
    return ServerVersion(major, minor, patch)
}

fun serverCapsForVersion(version: String?): ServerCaps {
    val parsed = parseServerVersion(version) ?: return ServerCaps.Legacy
    return ServerCaps(
        usesReactions = parsed >= MinReactionsVersion,
        memberPublish = parsed >= MinMemberPublishVersion,
        metingRequiresConfig = parsed >= MinMemberPublishVersion
    )
}

/** 当前连接实例的版本能力；版本未知或解析失败时按旧版行为兜底 */
fun localServerCaps(): ServerCaps = serverCapsForVersion(Ech0Store.current.serverVersion)

// ---------- 友链远端实例版本（按来源地址缓存，供 reactions / Meting 判断） ----------

private val remoteVersionRegistry = mutableStateMapOf<String, String>()

private fun remoteVersionKey(base: String): String =
    runCatching { canonicalBaseUrl(base) }
        .getOrDefault(base.trim().trimEnd('/'))
        .trimEnd('/')

fun rememberRemoteServerVersion(base: String, version: String?) {
    if (base.isBlank() || version.isNullOrBlank()) return
    remoteVersionRegistry[remoteVersionKey(base)] = version.trim()
}

fun remoteServerVersion(base: String): String? = remoteVersionRegistry[remoteVersionKey(base)]

fun remoteServerCaps(base: String): ServerCaps = serverCapsForVersion(remoteServerVersion(base))

fun clearRemoteServerVersions() {
    remoteVersionRegistry.clear()
}

// ---------- 登录 / 发布 / 作者权限 ----------

fun isLoggedIn(state: Ech0State): Boolean =
    !state.accessToken.isNullOrBlank() || state.username.isNotBlank() || state.isAdmin

/**
 * 是否能发布说说：
 * - 6.0.0+：任意已登录账号（管理员或成员）
 * - 旧版：仅管理员（保持原行为）
 */
fun canPublishEcho(state: Ech0State): Boolean {
    val caps = serverCapsForVersion(state.serverVersion)
    return if (caps.memberPublish) isLoggedIn(state) else state.isAdmin
}

/**
 * 是否能编辑 / 删除某条说说：
 * - 6.0.0+：管理员，或作者本人（echo.user_id == 当前用户 id）
 * - 旧版：仅管理员（保持原行为）
 */
fun canManageEcho(state: Ech0State, echo: Echo): Boolean {
    val caps = serverCapsForVersion(state.serverVersion)
    if (!caps.memberPublish) return state.isAdmin
    if (state.isAdmin) return true
    return isLoggedIn(state) && state.userId.isNotBlank() && echo.user_id == state.userId
}

fun roleLabel(state: Ech0State, isAdmin: Boolean = state.isAdmin): String {
    val caps = serverCapsForVersion(state.serverVersion)
    return when {
        isAdmin -> "管理员"
        caps.memberPublish -> "成员"
        else -> "普通用户"
    }
}

// ---------- 点赞 / Reactions 纯逻辑 ----------

fun likeReactionOf(reactions: List<ReactionCount>): ReactionCount? =
    reactions.firstOrNull { it.key == LikeReactionKey }

fun likeBaseCount(caps: ServerCaps, favCount: Int, reactions: List<ReactionCount>): Int =
    if (caps.usesReactions) likeReactionOf(reactions)?.count ?: 0 else favCount

fun isServerLiked(caps: ServerCaps, reactions: List<ReactionCount>): Boolean =
    caps.usesReactions && likeReactionOf(reactions)?.reacted == true

/** reactions 接口返回聚合列表：缺少 like 项时说明计数为 0 且当前操作者未赞 */
fun likeStateFromReactions(reactions: List<ReactionCount>): Pair<Int, Boolean> {
    val like = likeReactionOf(reactions) ?: return 0 to false
    return like.count.coerceAtLeast(0) to like.reacted
}
