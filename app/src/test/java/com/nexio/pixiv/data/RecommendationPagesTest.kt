package com.nexio.pixiv.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecommendationPagesTest {
    private val endpoint = "https://app-api.pixiv.net/v1/illust/recommended"

    @Test
    fun repeatedAndCyclicUrlsNeverReloadPreviousPages() {
        val pages = RecommendationPages(endpoint)
        val first = "$endpoint?offset=30"
        val second = "$endpoint?offset=60"
        assertEquals(first, pages.accept(first))
        assertEquals(second, pages.accept(second))
        assertNull(pages.accept(first))
        assertNull(pages.accept(second))
        pages.reset()
        assertEquals(first, pages.accept(first))
    }

    @Test
    fun blankOrForeignEndpointNeverBecomesCursor() {
        val pages = RecommendationPages(endpoint)
        assertNull(pages.accept(null))
        assertNull(pages.accept(""))
        assertNull(pages.accept("$endpoint-unrelated?offset=30"))
        assertNull(pages.accept("https://example.org/v1/illust/recommended?offset=30"))
        assertNull(pages.accept("https://app-api.pixiv.net/v1/manga/recommended?offset=30"))
    }

    @Test
    fun malformedPayloadIsNotAnEmptySuccessfulPage() {
        validateRecommendationResponse("""{"illusts":[],"next_url":null}""", "illusts")
        validateRecommendationResponse("""{"novels":[]}""", "novels")
        for (body in listOf("", "[]", "{}", """{"error":"expired"}""", """{"illusts":null}""")) {
            assertTrue(runCatching { validateRecommendationResponse(body, "illusts") }.isFailure)
        }
    }
}
