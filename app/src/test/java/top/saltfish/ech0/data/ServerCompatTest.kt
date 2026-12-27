package top.saltfish.ech0.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ServerCompatTest {

    private fun state(
        serverVersion: String = "",
        isAdmin: Boolean = false,
        userId: String = "",
        token: String? = null,
        username: String = ""
    ) = Ech0State(
        serverVersion = serverVersion,
        isAdmin = isAdmin,
        userId = userId,
        accessToken = token,
        username = username
    )

    private fun echo(userId: String) = Echo(id = "e1", user_id = userId)

    @Test
    fun `parse version handles prefixes suffixes and missing parts`() {
        assertEquals(ServerVersion(6, 0, 1), parseServerVersion("v6.0.1"))
        assertEquals(ServerVersion(6, 0, 1), parseServerVersion("6.0.1-dev"))
        assertEquals(ServerVersion(6, 0, 0), parseServerVersion("6.0"))
        assertEquals(ServerVersion(5, 9, 10), parseServerVersion("5.9.10"))
        assertEquals(ServerVersion(10, 0, 0), parseServerVersion("10.0.0+build"))
        assertNull(parseServerVersion(""))
        assertNull(parseServerVersion(null))
        assertNull(parseServerVersion("dev"))
    }

    @Test
    fun `caps switch at reaction and v6 thresholds`() {
        assertEquals(ServerCaps.Legacy, serverCapsForVersion("5.9.4"))
        assertEquals(ServerCaps.Legacy, serverCapsForVersion("5.9"))
        assertEquals(ServerCaps.Legacy, serverCapsForVersion(""))
        assertEquals(ServerCaps.Legacy, serverCapsForVersion("garbage"))

        val v59 = serverCapsForVersion("5.9.5")
        assertTrue(v59.usesReactions)
        assertFalse(v59.memberPublish)
        assertFalse(v59.metingRequiresConfig)

        val v5910 = serverCapsForVersion("v5.9.10")
        assertTrue(v5910.usesReactions)
        assertFalse(v5910.memberPublish)

        val v6 = serverCapsForVersion("6.0.0")
        assertTrue(v6.usesReactions)
        assertTrue(v6.memberPublish)
        assertTrue(v6.metingRequiresConfig)

        val v601 = serverCapsForVersion("v6.0.1-dev")
        assertTrue(v601.memberPublish)
        assertTrue(v601.metingRequiresConfig)
    }

    @Test
    fun `canPublish follows legacy admin only and v6 member publishing`() {
        // 旧版：仅管理员
        assertTrue(canPublishEcho(state("5.9.4", isAdmin = true, username = "admin")))
        assertFalse(canPublishEcho(state("5.9.4", userId = "u2", token = "t", username = "member")))
        // 5.9.x：已有 reactions，但发布仍仅管理员
        assertFalse(canPublishEcho(state("5.9.10", userId = "u2", token = "t", username = "member")))
        // 6.0+：已登录成员可发布，未登录不可
        assertTrue(canPublishEcho(state("6.0.1", userId = "u2", token = "t", username = "member")))
        assertFalse(canPublishEcho(state("6.0.1")))
    }

    @Test
    fun `canManageEcho allows admin or author on v6 and admin only on legacy`() {
        val own = echo("u2")
        val other = echo("u1")

        // 旧版：仅管理员，作者本人也不行
        assertTrue(canManageEcho(state("5.9.10", isAdmin = true, username = "admin"), other))
        assertFalse(canManageEcho(state("5.9.10", userId = "u2", token = "t", username = "member"), own))

        // v6：管理员可管理任意帖子；成员仅能管理自己的帖子
        val admin = state("6.0.1", isAdmin = true, token = "t", username = "admin")
        val member = state("6.0.1", userId = "u2", token = "t", username = "member")
        assertTrue(canManageEcho(admin, other))
        assertTrue(canManageEcho(member, own))
        assertFalse(canManageEcho(member, other))
        assertFalse(canManageEcho(state("6.0.1", token = "t", username = "member"), own))
        assertFalse(canManageEcho(state("6.0.1"), own))
    }

    @Test
    fun `role label follows version and admin flag`() {
        assertEquals("管理员", roleLabel(state("6.0.1", isAdmin = true)))
        assertEquals("成员", roleLabel(state("6.0.1")))
        assertEquals("管理员", roleLabel(state("5.9.10", isAdmin = true)))
        assertEquals("普通用户", roleLabel(state("5.9.10")))
    }

    @Test
    fun `like helpers choose fav_count or like reaction by caps`() {
        val legacy = ServerCaps.Legacy
        val reactions = serverCapsForVersion("6.0.1")
        val list = listOf(
            ReactionCount(key = "heart", emoji = "❤️", count = 9, reacted = true),
            ReactionCount(key = "like", emoji = "👍", count = 7, reacted = true)
        )

        assertEquals(12, likeBaseCount(legacy, 12, list))
        assertFalse(isServerLiked(legacy, list))

        assertEquals(7, likeBaseCount(reactions, 12, list))
        assertTrue(isServerLiked(reactions, list))
        assertEquals(0, likeBaseCount(reactions, 12, emptyList()))
        assertFalse(isServerLiked(reactions, emptyList()))
    }

    @Test
    fun `reaction response maps to count and liked state`() {
        assertEquals(0 to false, likeStateFromReactions(emptyList()))
        assertEquals(
            0 to false,
            likeStateFromReactions(
                listOf(ReactionCount(key = "heart", emoji = "❤️", count = 2, reacted = true))
            )
        )
        assertEquals(
            4 to true,
            likeStateFromReactions(
                listOf(ReactionCount(key = "like", emoji = "👍", count = 4, reacted = true))
            )
        )
        assertEquals(
            3 to false,
            likeStateFromReactions(
                listOf(ReactionCount(key = "like", emoji = "👍", count = 3, reacted = false))
            )
        )
    }

    @Test
    fun `userMessage maps account disabled and rate limit`() {
        assertEquals(
            "账号已被停用，请联系管理员",
            ApiException("ACCOUNT_DISABLED", "账户已被禁用", 403).userMessage()
        )
        assertEquals(
            "操作太频繁，请稍后再试",
            ApiException("rate_limited", "too many requests", 429).userMessage()
        )
        assertEquals(
            "没有权限执行这个操作",
            ApiException("FORBIDDEN", "forbidden", 403).userMessage()
        )
    }
}
