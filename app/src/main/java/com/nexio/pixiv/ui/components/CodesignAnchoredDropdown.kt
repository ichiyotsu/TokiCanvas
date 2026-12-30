package com.nexio.pixiv.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.haooz.nexioui.dropdown.DropdownEntry
import com.haooz.nexioui.dropdown.DropdownItem
import com.haooz.nexioui.dropdown.DropdownMaskMode
import com.haooz.nexioui.dropdown.DropdownPanelDragSelectState
import com.haooz.nexioui.dropdown.OverlayDropdownPopup
import com.haooz.softglass.backdrop.GlassBackdrop

/** The shared anchored floating menu. Pexiov v1.7.0.1 SearchComponents.kt
 * uses NexioUI's MorphDropdownMenu (200dp, 25dp continuous corners).
 * Here we use its same-library OverlayDropdownPopup renderer so the anchor
 * uses window coordinates and safe insets and can flip above a bottom/IME
 * search field. This also preserves predictive back, nested menus, haptics,
 * and touch handling. Do not wrap it in a fullscreen anchor.
 *
 * Call directly inside the Box containing the trigger: the popup measures
 * the immediate parent bounds. Its backdrop must be the real content layer.
 */
@Composable
fun CodesignAnchoredDropdown(
    entries: List<DropdownEntry>,
    show: Boolean,
    onDismiss: () -> Unit,
    backdrop: GlassBackdrop,
    anchorSize: IntSize? = null,
    maxHeight: Dp? = null,
    onDismissFinished: () -> Unit = {},
    collapseOnSelection: Boolean = true,
) {
    val density = LocalDensity.current
    val safeDrawing = WindowInsets.safeDrawing
    val windowHeight = LocalWindowInfo.current.containerSize.height
    val safeHeightPx = codesignDropdownHeightCapPx(
        windowHeight = windowHeight,
        insetTop = safeDrawing.getTop(density),
        insetBottom = safeDrawing.getBottom(density),
        clearance = with(density) { 24.dp.roundToPx() },
    )
    val safeHeight = with(density) { safeHeightPx.toDp() }
    val cappedHeight = maxHeight?.let { minOf(it, safeHeight) } ?: safeHeight
    // Fade mode is transient feedback while sliding; the selected option
    // never has a permanently painted full-row highlight.
    val dragSelect = remember { DropdownPanelDragSelectState(maskMode = DropdownMaskMode.Fade) }
    OverlayDropdownPopup(
        entries = entries,
        show = show,
        onDismiss = onDismiss,
        onDismissFinished = onDismissFinished,
        maxHeight = cappedHeight,
        dropdownColors = codesignDropdownColors(),
        renderInRootScaffold = true,
        collapseOnSelection = collapseOnSelection,
        liquidGlassBackdrop = backdrop,
        collapseSize = anchorSize,
        dragSelectState = dragSelect,
    )
}

/** A simple single-choice menu, matching the illustration/novel/user menu. */
@Composable
fun CodesignChoiceDropdown(
    options: List<String>,
    selectedIndex: Int,
    show: Boolean,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit,
    backdrop: GlassBackdrop,
    anchorSize: IntSize? = null,
    onDismissFinished: () -> Unit = {},
) {
    CodesignAnchoredDropdown(
        entries = listOf(codesignChoiceEntry(options, selectedIndex, onSelect)),
        show = show,
        onDismiss = onDismiss,
        backdrop = backdrop,
        anchorSize = anchorSize,
        onDismissFinished = onDismissFinished,
    )
}

internal fun codesignChoiceEntry(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
): DropdownEntry = DropdownEntry(items = options.mapIndexed { index, label ->
    DropdownItem(text = label, selected = index == selectedIndex, onClick = { onSelect(index) })
})

/** Cap tall menus before the native popup lays them out against safeDrawing. */
internal fun codesignDropdownHeightCapPx(
    windowHeight: Int,
    insetTop: Int,
    insetBottom: Int,
    clearance: Int,
): Int = (windowHeight - insetTop - insetBottom - clearance).coerceAtLeast(1)
