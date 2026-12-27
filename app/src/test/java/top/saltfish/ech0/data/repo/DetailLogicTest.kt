package top.saltfish.ech0.data.repo

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DetailLogicTest {

    @Test
    fun `local target keys`() {
        val target = EchoDetailTarget.Local("e01")
        assertEquals("local:e01", target.cacheKey)
        assertEquals("local:e01", target.draftKey)
        assertEquals("local:e01", target.focusKey)
    }

    @Test
    fun `remote target keys normalize base url`() {
        val target = EchoDetailTarget.Remote("https://remote.example.com/", "e02")
        assertEquals("https://remote.example.com", target.base)
        assertEquals("remote:https://remote.example.com:e02", target.cacheKey)
        assertEquals("remote:https://remote.example.com/:e02", target.draftKey)
        assertEquals("remote:https://remote.example.com:e02", target.focusKey)
        assertEquals("https://remote.example.com/echo/e02", target.pageUrl)
    }

    @Test
    fun `retryable comment errors cover token and speed errors`() {
        assertTrue(isRetryableCommentTokenError("提交过快，请稍后再试"))
        assertTrue(isRetryableCommentTokenError("表单已失效"))
        assertTrue(isRetryableCommentTokenError("token expired"))
        assertFalse(isRetryableCommentTokenError("网络连接失败"))
    }
}
