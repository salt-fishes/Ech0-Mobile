package top.saltfish.ech0.ui.hub

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class HubKeyTest {

    @Test
    fun `same echo id from different instances gets different keys`() {
        assertNotEquals(
            hubKey("https://a.example.com", "1"),
            hubKey("https://b.example.com", "1")
        )
    }

    @Test
    fun `trailing slash in source url is normalized`() {
        assertEquals(
            hubKey("https://a.example.com", "1"),
            hubKey("https://a.example.com/", "1")
        )
    }

    @Test
    fun `hub post key uses source url and echo id`() {
        val post = HubPost(
            echo = top.saltfish.ech0.data.Echo(id = "42"),
            source = "追风小站",
            sourceUrl = "https://wind.example.com/"
        )
        assertEquals("https://wind.example.com|42", hubPostKey(post))
    }
}
