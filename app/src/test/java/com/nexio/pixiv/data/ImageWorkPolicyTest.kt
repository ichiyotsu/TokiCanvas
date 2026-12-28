package com.nexio.pixiv.data

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ImageWorkPolicyTest {
    @Test fun successfulCandidateStopsAndDuplicateUrlsAreSkipped() = runBlocking {
        val attempts = mutableListOf<String>()
        val result = firstSuccessfulImageCandidate(listOf("a", "a", "b", "c")) {
            attempts += it
            if (it == "b") "image" else null
        }
        assertEquals("image", result)
        assertEquals(listOf("a", "b"), attempts)
    }

    @Test fun cancellationDoesNotTryNextImage() = runBlocking {
        val attempts = mutableListOf<String>()
        val started = CompletableDeferred<Unit>()
        val request = launch {
            firstSuccessfulImageCandidate(listOf("a", "b")) {
                attempts += it
                started.complete(Unit)
                delay(Long.MAX_VALUE)
                "image"
            }
        }
        started.await()
        request.cancelAndJoin()
        assertEquals(listOf("a"), attempts)
    }

    @Test fun paletteWaitsForCoverAndSharesRepeatedUrl() = runBlocking {
        val cache = mutableMapOf<String, String>()
        val work = VisibleImageAuxiliaryWork(2, cache::get) { k, v -> cache[k] = v }
        var calls = 0
        assertNull(work.get(false, "image") { calls++; "color" })
        assertEquals(0, calls)
        val values = List(20) {
            async { work.get(true, "image") { calls++; delay(5); "color" } }
        }.awaitAll()
        assertTrue(values.all { it == "color" })
        assertEquals(1, calls)
    }

    @Test fun paletteConcurrencyIsBoundedAndFailureRetries() = runBlocking {
        val cache = mutableMapOf<String, String>()
        val work = VisibleImageAuxiliaryWork(2, cache::get) { k, v -> cache[k] = v }
        var running = 0
        var max = 0
        List(12) { index ->
            async { work.get(true, "image$index") {
                running++
                max = maxOf(max, running)
                try { delay(5); "color" } finally { running-- }
            } }
        }.awaitAll()
        assertEquals(2, max)
        assertNull(work.get(true, "retry") { null })
        assertEquals("ok", work.get(true, "retry") { "ok" })
    }
}
