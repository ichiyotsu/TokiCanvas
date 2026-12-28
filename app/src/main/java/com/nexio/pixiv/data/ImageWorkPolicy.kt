package com.nexio.pixiv.data

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit

/** Try each candidate at most once, preserving order, and never fall through after cancellation. */
internal suspend fun <T : Any> firstSuccessfulImageCandidate(
    candidates: List<String>,
    attempt: suspend (String) -> T?,
): T? {
    for (candidate in candidates.distinct()) {
        currentCoroutineContext().ensureActive()
        val result = attempt(candidate)
        currentCoroutineContext().ensureActive()
        if (result != null) return result
    }
    return null
}

/** Optional image work starts only once the visible image is ready. Bounded across all cards,
 * coalesced by key (fixed lock stripes, no growing map), and never caches a failed result. */
internal class VisibleImageAuxiliaryWork<K : Any, V : Any>(
    parallelism: Int,
    private val peek: (K) -> V?,
    private val cache: (K, V) -> Unit,
) {
    private val slots = Semaphore(parallelism)
    private val locks = Array(32) { Mutex() }

    suspend fun get(visibleReady: Boolean, key: K, load: suspend () -> V?): V? {
        peek(key)?.let { return it }
        if (!visibleReady) return null
        val lock = locks[(key.hashCode() and Int.MAX_VALUE) % locks.size]
        return lock.withLock {
            peek(key)?.let { return@withLock it }
            slots.withPermit {
                currentCoroutineContext().ensureActive()
                val value = load()
                currentCoroutineContext().ensureActive()
                value?.also { cache(key, it) }
            }
        }
    }
}
