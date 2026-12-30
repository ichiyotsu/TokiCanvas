package com.nexio.pixiv.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.haooz.nexioui.overlaydialog.NexioPopupHost
import com.haooz.nexioui.scaffold.Scaffold

/** The entire navigation/morph/dock tree belongs in the root Scaffold content.
 * Its popup slot paints *after* that tree, not inside a page under the morph dock.
 * Nexio keeps original dismissal, predictive back and nested-dialog handling. */
internal val LocalCodesignAppModalHost = staticCompositionLocalOf { false }

/** Count mounted modal bodies, including their dismissal animation. */
@Stable
internal class CodesignModalPresence {
    private var tokens by mutableStateOf(setOf<Any>())
    val hasVisibleModal: Boolean get() = tokens.isNotEmpty()
    fun enter(token: Any) { tokens = tokens + token }
    fun leave(token: Any) { tokens = tokens - token }
}

internal val LocalCodesignModalPresence = staticCompositionLocalOf<CodesignModalPresence?> { null }

/** Register inside the modal body to follow its actual animated visibility. */
@Composable
internal fun TrackCodesignModalPresence(
    presence: CodesignModalPresence? = LocalCodesignModalPresence.current,
) {
    val token = remember { Any() }
    DisposableEffect(presence, token) {
        presence?.enter(token)
        onDispose { presence?.leave(token) }
    }
}

/** Drawing alpha does not affect hit testing. */
internal fun Modifier.blockDockInteraction(blocked: Boolean): Modifier =
    if (!blocked) this else this
        .clearAndSetSemantics { }
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
                }
            }
        }

internal fun homeDockShouldYield(editing: Boolean, rankPanel: Boolean, modal: Boolean): Boolean =
    editing || rankPanel || modal

internal fun codesignDialogAtRoot(appHost: Boolean, requestedRoot: Boolean): Boolean =
    appHost || requestedRoot

@Composable
internal fun CodesignAppModalHost(content: @Composable BoxScope.() -> Unit) {
    val modalPresence = remember { CodesignModalPresence() }
    CompositionLocalProvider(
        LocalCodesignAppModalHost provides true,
        LocalCodesignModalPresence provides modalPresence,
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            popupHost = { NexioPopupHost() },
        ) { _ ->
            Box(Modifier.fillMaxSize(), content = content)
        }
    }
}
