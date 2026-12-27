package com.nexio.pixiv.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nexio.pixiv.data.AuthManager
import com.nexio.pixiv.data.ErrorText
import com.nexio.pixiv.data.Illust
import com.nexio.pixiv.data.Novel
import com.nexio.pixiv.data.PixivRepository
import com.nexio.pixiv.data.PixivisionApi
import com.nexio.pixiv.data.PixivisionItem
import com.nexio.pixiv.data.RecommendationPages
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

/**
 * 推荐页数据持有者，照官方 App 主页分三栏：插画 / 漫画 / 小说。
 *
 * 放在 ViewModel 里跨页面切换存活：切 tab（推荐页离开组合被销毁）或从二级页回来时，
 * 列表直接复用已加载结果，不再重新请求、不再重铺骨架；只有登录态变化或用户主动下拉刷新才重新拉。
 * 上滑触底时按响应里的 next_url 续接下页并去重追加；刷新会清掉游标从首屏重来。
 */
class RecommendViewModel(
    private val repository: PixivRepository = PixivRepository(),
) : ViewModel() {

    /** 当前分类：0 = 插画，1 = 漫画，2 = 小说。 */
    var tab by mutableStateOf(0)
        private set

    // ── 插画 ───────────────────────────────────────────────
    var items by mutableStateOf<List<Illust>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set
    var refreshing by mutableStateOf(false)
        private set
    var loadingMore by mutableStateOf(false)
        private set
    var endReached by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var loaded by mutableStateOf(false)
        private set

    // ── 漫画 ───────────────────────────────────────────────
    var mangaItems by mutableStateOf<List<Illust>>(emptyList())
        private set
    var mangaLoading by mutableStateOf(false)
        private set
    var mangaRefreshing by mutableStateOf(false)
        private set
    var mangaLoadingMore by mutableStateOf(false)
        private set
    var mangaEndReached by mutableStateOf(false)
        private set
    var mangaError by mutableStateOf<String?>(null)
        private set
    var mangaLoaded by mutableStateOf(false)
        private set

    // ── 小说 ───────────────────────────────────────────────
    var novels by mutableStateOf<List<Novel>>(emptyList())
        private set
    var novelsLoading by mutableStateOf(false)
        private set
    var novelsRefreshing by mutableStateOf(false)
        private set
    var novelsLoadingMore by mutableStateOf(false)
        private set
    var novelsEndReached by mutableStateOf(false)
        private set
    var novelsError by mutableStateOf<String?>(null)
        private set
    var novelsLoaded by mutableStateOf(false)
        private set

    /** 推荐页顶部的 pixivision 特辑卡片（抓首页 HTML，取前若干条）。 */
    var pixivision by mutableStateOf<List<PixivisionItem>>(emptyList())
        private set

    private val illustPages = RecommendationPages("https://app-api.pixiv.net/v1/illust/recommended")
    private val mangaPages = RecommendationPages("https://app-api.pixiv.net/v1/manga/recommended")
    private val novelPages = RecommendationPages("https://app-api.pixiv.net/v1/novel/recommended")
    private var articleJob: Job? = null

    private var nextUrl: String? = null
    private var mangaNextUrl: String? = null
    private var novelsNextUrl: String? = null
    private var job: Job? = null
    private var moreJob: Job? = null
    private var mangaJob: Job? = null
    private var mangaMoreJob: Job? = null
    private var novelsJob: Job? = null
    private var novelsMoreJob: Job? = null

    private fun currentAccount(): Long = if (AuthManager.isLoggedIn) AuthManager.userId else 0L
    private var account = currentAccount()

    init {
        // 页面离开组合后仍监听账号更换，旧账号列表不能留到下一次进入。
        viewModelScope.launch {
            snapshotFlow { currentAccount() }.collect { owner ->
                if (owner != account) {
                    account = owner
                    clear()
                    if (owner > 0L) selectTab(tab)
                }
            }
        }
    }

    /** 切换分类：第一次切到该分类才拉首屏。 */
    fun selectTab(index: Int) {
        tab = index.coerceIn(0, 2)
        when (tab) {
            0 -> ensureLoaded()
            1 -> ensureMangaLoaded()
            else -> ensureNovelsLoaded()
        }
    }

    /** 首屏加载：已加载过就直接复用，切 tab / 从二级页回来不再重复请求。 */
    fun ensureLoaded() {
        if (!AuthManager.isLoggedIn || loaded || loading || refreshing) return
        load()
    }

    fun ensureMangaLoaded() {
        if (!AuthManager.isLoggedIn || mangaLoaded || mangaLoading || mangaRefreshing) return
        loadManga()
    }

    fun ensureNovelsLoaded() {
        if (!AuthManager.isLoggedIn || novelsLoaded || novelsLoading || novelsRefreshing) return
        loadNovels()
    }

    /** 用户主动下拉刷新：只刷新当前分类。 */
    fun refresh() {
        if (!AuthManager.isLoggedIn) return
        when (tab) {
            0 -> if (!loading && !refreshing) load(isRefresh = true)
            1 -> if (!mangaLoading && !mangaRefreshing) loadManga(isRefresh = true)
            else -> if (!novelsLoading && !novelsRefreshing) loadNovels(isRefresh = true)
        }
    }

    fun load(isRefresh: Boolean = false) {
        if (!AuthManager.isLoggedIn) return
        val requestAccount = currentAccount()
        job?.cancel()
        moreJob?.cancel()
        error = null
        loadingMore = false
        refreshing = isRefresh
        loading = !isRefresh
        // 特辑卡片单独拉：它挂了不影响推荐列表
        articleJob?.cancel()
        articleJob = viewModelScope.launch {
            val articles = PixivisionApi.list(10)
            ensureActive()
            if (requestAccount != currentAccount()) return@launch
            // A transient article failure should not erase cached successful cards.
            if (articles.isNotEmpty()) pixivision = articles
        }
        job = viewModelScope.launch {
            val result = runCatching { repository.recommended() }
            ensureActive()
            if (requestAccount != currentAccount()) return@launch
            result.onSuccess { batch ->
                    items = batch.items.filter { it.id > 0 }.distinctBy { it.id }
                        .mapIndexed { index, work -> work.copy(rank = index + 1) }
                    illustPages.reset()
                    nextUrl = illustPages.accept(batch.nextUrl)
                    endReached = nextUrl == null
                    loaded = true
                }
                .onFailure { if (items.isEmpty()) error = ErrorText.of(it) }
            loading = false
            refreshing = false
        }
    }

    fun loadManga(isRefresh: Boolean = false) {
        if (!AuthManager.isLoggedIn) return
        val requestAccount = currentAccount()
        mangaJob?.cancel()
        mangaMoreJob?.cancel()
        mangaError = null
        mangaLoadingMore = false
        mangaRefreshing = isRefresh
        mangaLoading = !isRefresh
        mangaJob = viewModelScope.launch {
            val result = runCatching { repository.recommendedManga() }
            ensureActive()
            if (requestAccount != currentAccount()) return@launch
            result.onSuccess { batch ->
                    mangaItems = batch.items.filter { it.id > 0 }.distinctBy { it.id }
                        .mapIndexed { index, work -> work.copy(rank = index + 1) }
                    mangaPages.reset()
                    mangaNextUrl = mangaPages.accept(batch.nextUrl)
                    mangaEndReached = mangaNextUrl == null
                    mangaLoaded = true
                }
                .onFailure { if (mangaItems.isEmpty()) mangaError = ErrorText.of(it) }
            mangaLoading = false
            mangaRefreshing = false
        }
    }

    fun loadNovels(isRefresh: Boolean = false) {
        if (!AuthManager.isLoggedIn) return
        val requestAccount = currentAccount()
        novelsJob?.cancel()
        novelsMoreJob?.cancel()
        novelsError = null
        novelsLoadingMore = false
        novelsRefreshing = isRefresh
        novelsLoading = !isRefresh
        novelsJob = viewModelScope.launch {
            val result = runCatching { repository.recommendedNovels() }
            ensureActive()
            if (requestAccount != currentAccount()) return@launch
            result.onSuccess { batch ->
                    novels = batch.items.filter { it.id > 0 }.distinctBy { it.id }
                    novelPages.reset()
                    novelsNextUrl = novelPages.accept(batch.nextUrl)
                    novelsEndReached = novelsNextUrl == null
                    novelsLoaded = true
                }
                .onFailure { if (novels.isEmpty()) novelsError = ErrorText.of(it) }
            novelsLoading = false
            novelsRefreshing = false
        }
    }

    /** 触底续接：按当前分类带上一批的 next_url 拉下一页，按 id 去重追加。 */
    fun loadMore() {
        if (!AuthManager.isLoggedIn) return
        when (tab) {
            0 -> loadMoreIllusts()
            1 -> loadMoreManga()
            else -> loadMoreNovels()
        }
    }

    private fun loadMoreIllusts() {
        val requestAccount = currentAccount()
        val cursor = nextUrl
        if (loading || refreshing || loadingMore) return
        if (endReached || cursor.isNullOrBlank()) return
        loadingMore = true
        moreJob = viewModelScope.launch {
            val result = runCatching { repository.recommended(cursor) }
            ensureActive()
            if (requestAccount != currentAccount()) return@launch
            result.onSuccess { batch ->
                    val seen = items.mapTo(HashSet()) { it.id }
                    val base = items.size
                    // 序号跨页续编，不按每页从 1 重排（倒影带上的 #名次 才不会重复）
                    val appended = batch.items.filter { it.id > 0 && seen.add(it.id) }
                        .mapIndexed { index, illust -> illust.copy(rank = base + index + 1) }
                    items = items + appended
                    nextUrl = illustPages.accept(batch.nextUrl)
                    endReached = nextUrl == null
                }
            loadingMore = false
        }
    }

    private fun loadMoreManga() {
        val requestAccount = currentAccount()
        val cursor = mangaNextUrl
        if (mangaLoading || mangaRefreshing || mangaLoadingMore) return
        if (mangaEndReached || cursor.isNullOrBlank()) return
        mangaLoadingMore = true
        mangaMoreJob = viewModelScope.launch {
            val result = runCatching { repository.recommendedManga(cursor) }
            ensureActive()
            if (requestAccount != currentAccount()) return@launch
            result.onSuccess { batch ->
                    val seen = mangaItems.mapTo(HashSet()) { it.id }
                    val base = mangaItems.size
                    val appended = batch.items.filter { it.id > 0 && seen.add(it.id) }
                        .mapIndexed { index, illust -> illust.copy(rank = base + index + 1) }
                    mangaItems = mangaItems + appended
                    mangaNextUrl = mangaPages.accept(batch.nextUrl)
                    mangaEndReached = mangaNextUrl == null
                }
            mangaLoadingMore = false
        }
    }

    private fun loadMoreNovels() {
        val requestAccount = currentAccount()
        val cursor = novelsNextUrl
        if (novelsLoading || novelsRefreshing || novelsLoadingMore) return
        if (novelsEndReached || cursor.isNullOrBlank()) return
        novelsLoadingMore = true
        novelsMoreJob = viewModelScope.launch {
            val result = runCatching { repository.recommendedNovels(cursor) }
            ensureActive()
            if (requestAccount != currentAccount()) return@launch
            result.onSuccess { batch ->
                    val seen = novels.mapTo(HashSet()) { it.id }
                    novels = novels + batch.items.filter { it.id > 0 && seen.add(it.id) }
                    novelsNextUrl = novelPages.accept(batch.nextUrl)
                    novelsEndReached = novelsNextUrl == null
                }
            novelsLoadingMore = false
        }
    }

    /** 登出：清掉账号推荐，重新登录后重新拉一次。 */
    fun clear() {
        job?.cancel()
        moreJob?.cancel()
        mangaJob?.cancel()
        mangaMoreJob?.cancel()
        novelsJob?.cancel()
        novelsMoreJob?.cancel()
        articleJob?.cancel()
        pixivision = emptyList()
        illustPages.reset()
        mangaPages.reset()
        novelPages.reset()
        items = emptyList()
        mangaItems = emptyList()
        novels = emptyList()
        nextUrl = null
        mangaNextUrl = null
        novelsNextUrl = null
        error = null
        mangaError = null
        novelsError = null
        loaded = false
        mangaLoaded = false
        novelsLoaded = false
        loading = false
        refreshing = false
        loadingMore = false
        mangaLoading = false
        mangaRefreshing = false
        mangaLoadingMore = false
        novelsLoading = false
        novelsRefreshing = false
        novelsLoadingMore = false
        endReached = false
        mangaEndReached = false
        novelsEndReached = false
    }
}
