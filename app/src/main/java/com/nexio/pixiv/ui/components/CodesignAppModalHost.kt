package com.nexio.pixiv.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.haooz.nexioui.overlaydialog.NexioPopupHost
import com.haooz.nexioui.scaffold.Scaffold

/** The entire navigation/morph/dock tree belongs in the root Scaffold content.
 * Its popup slot paints *after* that tree, not inside a page under the morph dock.
 * Nexio keeps original dismissal, predictive back and nested-dialog handling. */
internal val LocalCodesignAppModalHost = staticCompositionLocalOf { false }

internal fun codesignDialogAtRoot(appHost: Boolean, requestedRoot: Boolean): Boolean =
    appHost || requestedRoot

@Composable
internal fun CodesignAppModalHost(content: @Composable BoxScope.() -> Unit) {
    CompositionLocalProvider(LocalCodesignAppModalHost provides true) {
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
