package com.nexio.pixiv.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.haooz.nexioui.theme.NexioTheme
import com.haooz.softglass.backdrop.GlassBackdrop
import com.nexio.pixiv.data.AuthManager
import com.nexio.pixiv.ui.components.CodesignToolbarIcon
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

/** Existing 56dp Codesign action capsule; the profile remains an account affordance, not a fifth dock tab. */
@Composable
internal fun HomeProfileAction(backdrop: GlassBackdrop, onClick: () -> Unit) {
    CodesignToolbarIcon(onClick = onClick, backdrop = backdrop, contentDescription = t("我的")) {
        Box(contentAlignment = Alignment.Center) {
            Icon(NexioIcons.ContactsCircle, contentDescription = null,
                modifier = Modifier.size(24.dp), tint = NexioTheme.colorScheme.onSurface)
            if (AuthManager.isLoggedIn && AuthManager.userAvatar.isNotBlank()) {
                AsyncImage(model = AuthManager.userAvatar, contentDescription = null,
                    modifier = Modifier.size(38.dp).clip(CircleShape), contentScale = ContentScale.Crop)
            }
        }
    }
}
