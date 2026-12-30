package com.nexio.pixiv.ui.navigation

import com.nexio.pixiv.data.HomeTab

/** Product-owned route order and navigation policy; persistence keeps the existing stable IDs. */
internal object CanvasHomeNavigation {
    val destinations: List<HomeTab> = listOf(
        HomeTab.RECOMMEND,
        HomeTab.RANKING,
        HomeTab.FEED,
        HomeTab.PROFILE,
    )

    /** Likes keeps its stable preference ID, but is a secondary page beneath Mine. */
    val startupDestinations: List<HomeTab> = destinations + HomeTab.FAVORITES
    val dockDestinations: List<HomeTab> = destinations
    fun startsInLikes(tab: HomeTab): Boolean = tab == HomeTab.FAVORITES
    fun dockIndexOf(tab: HomeTab): Int = dockDestinations.indexOf(tab)
    fun dockSelectionToPage(index: Int): Int = indexOf(dockDestinations[index])
    val indices: IntRange get() = destinations.indices

    fun indexOf(tab: HomeTab): Int = destinations.indexOf(if (startsInLikes(tab)) HomeTab.PROFILE else tab).also { check(it >= 0) }

    fun destinationAt(index: Int): HomeTab = destinations[index.coerceIn(indices)]

    /** All four pager destinations have main chrome; Likes is a child route. */
    fun hasMainNavigation(tab: HomeTab): Boolean = tab in destinations

    /** Ignore stale pager settlements while a newer explicit tap is still animating. */
    fun acceptsSettledPage(requested: Int?, settled: Int): Boolean =
        settled in indices && (requested == null || requested == settled)

    @Suppress("UNUSED_PARAMETER")
    fun searchPlacement(surface: CanvasNavigationSurface, tab: HomeTab): CanvasSearchPlacement =
        if (hasMainNavigation(tab)) CanvasSearchPlacement.DOCK else CanvasSearchPlacement.NONE

}

internal enum class CanvasNavigationSurface {
    PORTRAIT_DOCK,
    LANDSCAPE_DOCK,
    SIDE_RAIL,
    ;

    val hasBottomDock: Boolean get() = this != SIDE_RAIL

    companion object {
        /** Active app-window size rather than physical screen or device model. */
        fun fromWindow(widthDp: Float, heightDp: Float): CanvasNavigationSurface = when {
            minOf(widthDp, heightDp) >= 600f -> SIDE_RAIL
            widthDp > 0f && heightDp > 0f && widthDp > heightDp -> LANDSCAPE_DOCK
            else -> PORTRAIT_DOCK
        }
    }
}

internal enum class CanvasSearchPlacement { HEADER, DOCK, NONE }
