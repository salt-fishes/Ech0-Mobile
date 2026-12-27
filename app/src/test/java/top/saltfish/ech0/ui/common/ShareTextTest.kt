package top.saltfish.ech0.ui.common

import org.junit.Assert.assertEquals
import org.junit.Test

class ShareTextTest {

    @Test
    fun `blank content shares only source url`() {
        assertEquals("来自 https://example.com/echo/1", shareTextOf("   ", "https://example.com/echo/1"))
    }

    @Test
    fun `content is appended before source url`() {
        assertEquals(
            "hello\n\n来自 https://example.com/echo/1",
            shareTextOf("hello", "https://example.com/echo/1")
        )
    }

    @Test
    fun `content is truncated to 120 chars`() {
        val long = "a".repeat(200)
        assertEquals(
            "a".repeat(120) + "\n\n来自 https://example.com/echo/1",
            shareTextOf(long, "https://example.com/echo/1")
        )
    }
}
