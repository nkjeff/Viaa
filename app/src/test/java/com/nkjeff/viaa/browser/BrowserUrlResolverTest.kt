package com.nkjeff.viaa.browser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BrowserUrlResolverTest {
    @Test
    fun blankInputReturnsNull() {
        assertNull(BrowserUrlResolver.resolve("   "))
    }

    @Test
    fun domainGetsHttpsScheme() {
        assertEquals("https://example.com", BrowserUrlResolver.resolve("example.com"))
    }

    @Test
    fun explicitHttpSchemeIsPreserved() {
        assertEquals("http://example.com/path", BrowserUrlResolver.resolve("http://example.com/path"))
    }

    @Test
    fun plainTextBecomesSearchQuery() {
        assertEquals(
            "https://duckduckgo.com/?q=hello+world",
            BrowserUrlResolver.resolve("hello world"),
        )
    }

    @Test
    fun localhostIsAccepted() {
        assertEquals("https://localhost:8080", BrowserUrlResolver.resolve("localhost:8080"))
    }
}
