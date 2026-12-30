package com.nexio.pixiv.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.haooz.nexioui.icon.NexioIcons
import com.haooz.nexioui.icon.extended.*
import com.haooz.nexioui.theme.NexioTheme

/** Existing Nexio line-art assets used consistently across the settings hierarchy. */
internal enum class SettingsGlyph { ChevronBackward, Community, ContactsCircle, Download, Favorites, Hide, Image, Link, ListView, Lock, Notes, Photos, Play, Promotions, Refresh, Reset, Share, Sort, Theme, Translate, Tune, Update }

private val SettingsGlyph.vector: ImageVector
    get() = when (this) {
        SettingsGlyph.ChevronBackward -> NexioIcons.ChevronBackward
        SettingsGlyph.Community -> NexioIcons.Community
        SettingsGlyph.ContactsCircle -> NexioIcons.ContactsCircle
        SettingsGlyph.Download -> NexioIcons.Download
        SettingsGlyph.Favorites -> NexioIcons.Favorites
        SettingsGlyph.Hide -> NexioIcons.Hide
        SettingsGlyph.Image -> NexioIcons.Image
        SettingsGlyph.Link -> NexioIcons.Link
        SettingsGlyph.ListView -> NexioIcons.ListView
        SettingsGlyph.Lock -> NexioIcons.Lock
        SettingsGlyph.Notes -> NexioIcons.Notes
        SettingsGlyph.Photos -> NexioIcons.Photos
        SettingsGlyph.Play -> NexioIcons.Play
        SettingsGlyph.Promotions -> NexioIcons.Promotions
        SettingsGlyph.Refresh -> NexioIcons.Refresh
        SettingsGlyph.Reset -> NexioIcons.Reset
        SettingsGlyph.Share -> NexioIcons.Share
        SettingsGlyph.Sort -> NexioIcons.Sort
        SettingsGlyph.Theme -> NexioIcons.Theme
        SettingsGlyph.Translate -> NexioIcons.Translate
        SettingsGlyph.Tune -> NexioIcons.Tune
        SettingsGlyph.Update -> NexioIcons.Update
    }

/** Native BasicComponent supplies 8dp start spacing; 4dp here completes 12dp.
 * The 24dp icon is decorative because the adjacent setting title owns semantics.
 */
@Composable
internal fun SettingsLeadingIcon(glyph: SettingsGlyph) = SettingsLeadingIcon(glyph.vector)

@Composable
internal fun SettingsLeadingIcon(icon: ImageVector) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        modifier = Modifier.padding(end = 4.dp).size(24.dp),
        tint = NexioTheme.colorScheme.onSurface,
    )
}
