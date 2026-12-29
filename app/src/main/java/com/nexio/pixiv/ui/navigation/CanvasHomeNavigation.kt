package com.nexio.pixiv.ui.navigation

import com.nexio.pixiv.data.HomeTab

/** Product-owned route order and navigation policy; persistence keeps the existing stable IDs. */
internal object CanvasHomeNavigation {
    val destinations: List<HomeTab> = listOf(
        HomeTab.RECOMMEND,
        HomeTab.RANKING,
        HomeTab.FEED,
        HomeTab.FAVORITES,
        HomeTab.PROFILE,
    )

    val indices: IntRange get() = destinations.indices

    fun indexOf(tab: HomeTab): Int = destinations.indexOf(tab).also { check(it >= 0) }

    fun destinationAt(index: Int): HomeTab = destinations[index.coerceIn(indices)]

    fun searchPlacement(surface: CanvasNavigationSurface, tab: HomeTab): CanvasSearchPlacement =
        when {
            surface == CanvasNavigationSurface.LANDSCAPE_DOCK -> CanvasSearchPlacement.DOCK
            tab == HomeTab.FAVORITES || tab == HomeTab.PROFILE -> CanvasSearchPlacement.NONE
            else -> CanvasSearchPlacement.HEADER
        }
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
