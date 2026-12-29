package com.nexio.pixiv.data

/**
 * 热门标签封面的进程内缓存（10 分钟）。
 *
 * `ajax/search/tags/{tag}` 每个标签一次小请求，翻来覆去进搜索页没必要重拉；
 * 仅缓存成功结果：网络失败和空封面仍可重试，并合并并发的同键请求。
 */
internal object TagCoverCache {

    private const val TTL_MS = 10 * 60 * 1000L
    private data class Entry(val url: String, val at: Long)

    private val map = LinkedHashMap<String, Entry>(16, 0.75f, true)
    private val work = VisibleImageAuxiliaryWork<String, String>(
        parallelism = 4,
        peek = { peek(it, System.currentTimeMillis()) },
        cache = { key, url -> put(key, url, System.currentTimeMillis()) },
    )

    suspend fun getOrLoad(key: String, load: suspend () -> String?): String? =
        work.get(true, key, load)

    @Synchronized
    fun peek(tag: String, now: Long): String? {
        val e = map[tag] ?: return null
        if (now - e.at <= TTL_MS) return e.url
        map.remove(tag)
        return null
    }

    @Synchronized
    fun put(tag: String, url: String, now: Long) {
        if (url.isEmpty()) return
        map[tag] = Entry(url, now)
        if (map.size > 200) map.remove(map.entries.iterator().next().key)
    }
}
