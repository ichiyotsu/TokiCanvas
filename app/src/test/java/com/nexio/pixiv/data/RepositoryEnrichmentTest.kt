package com.nexio.pixiv.data

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RepositoryEnrichmentTest {
    @Test fun deduplicatesKeysAndBoundsConcurrentBatches() = runBlocking {
        val work = RepositoryEnrichment(4)
        var running = 0
        var peak = 0
        var calls = 0
        val batches = List(3) { index ->
            async {
                work.mapUnique(List(40) { index * 10 + it % 10 }) {
                    calls++
                    running++
                    peak = maxOf(peak, running)
                    try {
                        delay(5)
                        it * 2
                    } finally {
                        running--
                    }
                }
            }
        }.awaitAll()
        assertEquals(30, calls) // 120 entries, only 30 distinct requests
        assertEquals(4, peak)
        assertEquals(10, batches[0].size)
        assertEquals(18, batches[0][9])
    }

    @Test fun coalescesConcurrentTagCoverLoadsAndRetriesFailure() = runBlocking {
        val key = "repository-enrichment-regression-coalesce"
        var calls = 0
        val covers = List(20) {
            async {
                TagCoverCache.getOrLoad(key) {
                    calls++
                    delay(5)
                    "cover"
                }
            }
        }.awaitAll()
        assertEquals(List(20) { "cover" }, covers)
        assertEquals(1, calls)
        val retryKey = "repository-enrichment-regression-retry"
        assertNull(TagCoverCache.getOrLoad(retryKey) { null })
        assertEquals("recovered", TagCoverCache.getOrLoad(retryKey) { "recovered" })
    }

    @Test fun tagCoverCacheEvictsOldestRatherThanClearingEveryEntry() {
        val now = System.currentTimeMillis()
        repeat(200) { index -> TagCoverCache.put("cache-eviction-$index", "url-$index", now) }
        assertEquals("url-0", TagCoverCache.peek("cache-eviction-0", now))
        TagCoverCache.put("cache-eviction-overflow", "new", now)
        assertEquals("url-0", TagCoverCache.peek("cache-eviction-0", now))
        assertNull(TagCoverCache.peek("cache-eviction-1", now))
        assertEquals("url-199", TagCoverCache.peek("cache-eviction-199", now))
        assertNull(TagCoverCache.peek("cache-eviction-overflow", now + 600001L))
    }
}
