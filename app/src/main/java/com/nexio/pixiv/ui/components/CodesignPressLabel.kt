package com.nexio.pixiv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.haooz.nexioui.text.NexioText
import com.haooz.nexioui.theme.NexioTheme

/** The existing combinedClickable owns the system long-press timeout and
 * suppresses click. This passive observer only ends the visual label and never consumes events. */
@Stable
internal class CodesignPressLabelState {
    private var tracking by mutableStateOf(false)
    var visible by mutableStateOf(false)
        private set
    fun begin() { tracking = true; visible = false }
    fun show() { if (tracking) visible = true }
    fun end() { tracking = false; visible = false }
}

@Composable
internal fun rememberCodesignPressLabel() = remember { CodesignPressLabelState() }

internal fun Modifier.trackCodesignPressLabel(state: CodesignPressLabelState, enabled: Boolean = true): Modifier =
    if (!enabled) this else pointerInput(state) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            state.begin()
            try {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    val position = change.position
                    if (!change.pressed || event.changes.count { it.pressed } != 1 ||
                        (position - down.position).getDistance() > viewConfiguration.touchSlop ||
                        position.x < 0f || position.x > size.width ||
                        position.y < 0f || position.y > size.height) break
                }
            } finally {
                state.end()
            }
        }
    }

/** Bubble is above the anchor unless the top safety margin requires below;
 * clamp to the window on both axes. Coordinates used by the Popup are in window pixels. */
internal fun codesignPressLabelPosition(
    anchor: IntRect, window: IntSize, popup: IntSize, gap: Int, margin: Int,
): IntOffset {
    val maxX = (window.width - popup.width - margin).coerceAtLeast(margin)
    val maxY = (window.height - popup.height - margin).coerceAtLeast(margin)
    val x = (anchor.left + (anchor.width - popup.width) / 2).coerceIn(margin, maxX)
    val above = anchor.top - gap - popup.height
    val y = (if (above >= margin) above else anchor.bottom + gap).coerceIn(margin, maxY)
    return IntOffset(x, y)
}

@Composable
internal fun CodesignPressLabel(label: String?, state: CodesignPressLabelState, enabled: Boolean = true) {
    if (!enabled || !state.visible || label.isNullOrBlank()) return
    val ink = NexioTheme.colorScheme.onSurface
    val surface = NexioTheme.colorScheme.surface.copy(alpha = 1f)
    val density = LocalDensity.current
    val position = remember(density) {
        val gap = with(density) { 8.dp.roundToPx() }
        val margin = with(density) { 16.dp.roundToPx() }
        object : PopupPositionProvider {
            override fun calculatePosition(
                anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize,
            ): IntOffset = codesignPressLabelPosition(anchorBounds, windowSize, popupContentSize, gap, margin)
        }
    }
    Popup(
        popupPositionProvider = position,
        properties = PopupProperties(focusable = false, dismissOnBackPress = false, dismissOnClickOutside = false),
    ) {
        Box(
            Modifier.widthIn(max = 240.dp).heightIn(min = 36.dp).clip(CircleShape)
                .background(surface).border(CanvasDesign.GlassEdge, ink.copy(alpha = 0.10f), CircleShape)
                .padding(horizontal = 12.dp, vertical = 8.dp).clearAndSetSemantics {},
            contentAlignment = Alignment.Center,
        ) {
            NexioText(label, color = ink, fontSize = 14.sp, lineHeight = 18.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}
