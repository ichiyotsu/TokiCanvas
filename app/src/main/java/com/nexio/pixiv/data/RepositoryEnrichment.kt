package com.nexio.pixiv.data

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/**
 * Bound optional network enrichment across callers, rather than spawning one
 * blocking request per visible tag/user. Primary requests do not use this gate.
 */
internal class RepositoryEnrichment(parallelism: Int) {
    private val slots = Semaphore(parallelism)

    suspend fun <T> request(load: suspend () -> T): T = slots.withPermit { load() }

    /** Deduplicate identifiers without changing the caller's original item order. */
    suspend fun <K, V> mapUnique(keys: List<K>, load: suspend (K) -> V): Map<K, V> = coroutineScope {
        keys.distinct().map { key ->
            async { key to request { load(key) } }
        }.awaitAll().toMap()
    }
}

internal val repositoryEnrichment = RepositoryEnrichment(4)
