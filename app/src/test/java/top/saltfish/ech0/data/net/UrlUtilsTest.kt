package top.saltfish.ech0.data.net

import org.junit.Assert.assertEquals
import org.junit.Test

class UrlUtilsTest {

    @Test
    fun `hostOf extracts host and ignores invalid urls`() {
        assertEquals("echo.example.com", hostOf("https://echo.example.com/base"))
        assertEquals("127.0.0.1", hostOf("http://127.0.0.1:8899/echo/1"))
        assertEquals("", hostOf("not a url"))
        assertEquals("", hostOf(""))
    }

    @Test
    fun `displayUrl strips scheme and trailing slash`() {
        assertEquals("echo.example.com", displayUrl("https://echo.example.com/"))
        assertEquals("example.com/base", displayUrl("http://example.com/base/"))
        assertEquals("", displayUrl(""))
    }

    @Test
    fun `resolveUrlWithBase joins relative and protocol relative paths`() {
        assertEquals(
            "https://example.com/api/files/a.jpg",
            resolveUrlWithBase("https://example.com/", "/api/files/a.jpg")
        )
        assertEquals(
            "https://cdn.example.com/a.jpg",
            resolveUrlWithBase("https://example.com", "//cdn.example.com/a.jpg")
        )
        assertEquals("", resolveUrlWithBase("https://example.com", null))
        assertEquals("https://example.com", resolveUrlWithBase("https://example.com", "https://example.com"))
    }
}
