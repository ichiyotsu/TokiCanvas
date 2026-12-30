package com.nexio.pixiv.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.haooz.nexioui.bottombar.BottomBarItem
import com.haooz.nexioui.icon.NexioIcons
import com.haooz.nexioui.icon.extended.Community
import com.haooz.nexioui.icon.extended.ContactsCircle
import com.haooz.nexioui.icon.extended.FavoritesFill
import com.haooz.nexioui.icon.extended.Promotions
import com.haooz.nexioui.icon.extended.Sort
import com.nexio.pixiv.data.HomeTab
import com.nexio.pixiv.data.I18n
import com.nexio.pixiv.data.I18n.t
import com.nexio.pixiv.ui.navigation.CanvasHomeNavigation

/** Adapter between product destinations and the inherited renderer. */
internal fun HomeTab.navigationItem(): BottomBarItem {
    val icon = when (this) {
        HomeTab.RECOMMEND -> NexioIcons.Promotions
        HomeTab.RANKING -> NexioIcons.Sort
        HomeTab.FEED -> NexioIcons.Community
        HomeTab.FAVORITES -> NexioIcons.FavoritesFill
        HomeTab.PROFILE -> NexioIcons.ContactsCircle
    }
    return BottomBarItem(icon = icon, label = t(label))
}

/** Keep the same presentation across layouts and refresh labels when language changes. */
@Composable
internal fun rememberCanvasNavigationItems(): List<BottomBarItem> {
    val locale = I18n.locale
    return remember(locale) { CanvasHomeNavigation.dockDestinations.map { it.navigationItem() } }
}
