package com.nexio.pixiv.ui.navigation

import com.nexio.pixiv.data.HomeTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CanvasHomeNavigationTest {
    @Test fun preservesAllExistingStartPagePreferencesAndPresentationOrder() {
        val ids = listOf("recommend", "ranking", "feed", "favorites", "profile")
        assertEquals(ids, CanvasHomeNavigation.destinations.map { it.id })
        assertEquals(HomeTab.entries.toSet(), CanvasHomeNavigation.destinations.toSet())
        ids.forEachIndexed { index, id ->
            val stored = HomeTab.fromId(id)
            assertEquals(index, CanvasHomeNavigation.indexOf(stored))
            assertEquals(stored, CanvasHomeNavigation.destinationAt(index))
        }
        assertEquals(HomeTab.RECOMMEND, HomeTab.fromId("removed-destination"))
    }

    @Test fun pagerBoundaryNeverMapsToAnInvalidRoute() {
        assertEquals(HomeTab.RECOMMEND, CanvasHomeNavigation.destinationAt(-1))
        assertEquals(HomeTab.PROFILE, CanvasHomeNavigation.destinationAt(Int.MAX_VALUE))
    }

    @Test fun windowClassificationHandlesRotationAndSplitScreen() {
        val portrait = CanvasNavigationSurface.PORTRAIT_DOCK
        val landscape = CanvasNavigationSurface.LANDSCAPE_DOCK
        val rail = CanvasNavigationSurface.SIDE_RAIL
        assertEquals(portrait, CanvasNavigationSurface.fromWindow(0f, 0f))
        assertEquals(portrait, CanvasNavigationSurface.fromWindow(900f, 0f))
        assertEquals(portrait, CanvasNavigationSurface.fromWindow(411f, 891f))
        assertEquals(landscape, CanvasNavigationSurface.fromWindow(891f, 411f))
        assertEquals(rail, CanvasNavigationSurface.fromWindow(600f, 1000f))
        assertEquals(rail, CanvasNavigationSurface.fromWindow(1000f, 600f))
        assertEquals(landscape, CanvasNavigationSurface.fromWindow(1000f, 599f))
        assertTrue(portrait.hasBottomDock)
        assertTrue(landscape.hasBottomDock)
        assertFalse(rail.hasBottomDock)
    }

    @Test fun headerProfileIsNotPartOfTheSharedDock() {
        assertEquals(listOf(HomeTab.RECOMMEND, HomeTab.RANKING, HomeTab.FEED, HomeTab.FAVORITES),
            CanvasHomeNavigation.dockDestinations)
        assertEquals(-1, CanvasHomeNavigation.dockIndexOf(HomeTab.PROFILE))
        CanvasHomeNavigation.dockDestinations.forEachIndexed { index, tab ->
            assertEquals(index, CanvasHomeNavigation.dockIndexOf(tab))
            assertEquals(CanvasHomeNavigation.indexOf(tab), CanvasHomeNavigation.dockSelectionToPage(index))
        }
        assertEquals(2, CanvasHomeNavigation.profileReturnPage(2))
        assertEquals(0, CanvasHomeNavigation.profileReturnPage(CanvasHomeNavigation.indexOf(HomeTab.PROFILE)))
        assertEquals(0, CanvasHomeNavigation.profileReturnPage(-1))
    }

    @Test fun profileHidesMainNavigationAndRapidTapRejectsStaleSettlement() {
        assertFalse(CanvasHomeNavigation.hasMainNavigation(HomeTab.PROFILE))
        CanvasHomeNavigation.dockDestinations.forEach { assertTrue(CanvasHomeNavigation.hasMainNavigation(it)) }
        assertFalse(CanvasHomeNavigation.acceptsSettledPage(3, 1))
        assertFalse(CanvasHomeNavigation.acceptsSettledPage(3, 2))
        assertTrue(CanvasHomeNavigation.acceptsSettledPage(3, 3))
        assertTrue(CanvasHomeNavigation.acceptsSettledPage(null, 1))
        assertFalse(CanvasHomeNavigation.acceptsSettledPage(null, -1))
    }

    @Test fun searchPlacementIsConsistentAcrossAllDestinations() {
        CanvasHomeNavigation.destinations.forEach { tab ->
            CanvasNavigationSurface.entries.forEach { surface ->
                val expected = if (tab == HomeTab.PROFILE) CanvasSearchPlacement.NONE else CanvasSearchPlacement.DOCK
                assertEquals(expected, CanvasHomeNavigation.searchPlacement(surface, tab))
            }
        }
    }
}
