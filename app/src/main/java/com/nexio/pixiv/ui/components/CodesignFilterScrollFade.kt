package com.nexio.pixiv.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

internal const val FilterRevealDelayMillis = 160L
internal data class FilterScrollSample(val scrolling: Boolean, val index: Int, val offset: Int)
internal fun FilterScrollSample.movedFrom(previous: FilterScrollSample): Boolean =
    scrolling && (index != previous.index || offset != previous.offset)

@Composable
internal fun rememberCodesignFilterVisible(state: LazyListState, resetKey: Any? = Unit): Boolean =
    rememberCodesignFilterVisible(state, resetKey) { state.firstVisibleItemIndex to state.firstVisibleItemScrollOffset }

@Composable
internal fun rememberCodesignFilterVisible(state: LazyStaggeredGridState, resetKey: Any? = Unit): Boolean =
    rememberCodesignFilterVisible(state, resetKey) { state.firstVisibleItemIndex to state.firstVisibleItemScrollOffset }

/** Observe only the active vertical content, never the filter's own horizontal gesture.
 * Position changes while scrolling distinguish actual movement from an edge pull.
 * Keep layout size fixed so content and refresh indicator remain in place.
 */
@Composable
private fun rememberCodesignFilterVisible(
    state: ScrollableState,
    resetKey: Any?,
    position: () -> Pair<Int, Int>,
): Boolean {
    val latestPosition by rememberUpdatedState(position)
    var visible by remember(state, resetKey) { mutableStateOf(true) }
    LaunchedEffect(state, resetKey) {
        var previous: FilterScrollSample? = null
        snapshotFlow {
            val (index, offset) = latestPosition()
            FilterScrollSample(state.isScrollInProgress, index, offset)
        }.collectLatest { sample ->
            val moved = previous?.let(sample::movedFrom) ?: false
            previous = sample
            if (moved) visible = false
            if (!sample.scrolling && !visible) {
                delay(FilterRevealDelayMillis)
                visible = true
            }
        }
    }
    return visible
}

@Composable
internal fun Modifier.codesignFilterFade(visible: Boolean): Modifier {
    val animate = android.animation.ValueAnimator.areAnimatorsEnabled()
    val opacity = animateFloatAsState(
        if (visible) 1f else 0f,
        animationSpec = if (animate) tween(if (visible) 220 else 120) else snap(),
        label = "floatingFilterFade",
    )
    return graphicsLayer { alpha = opacity.value }
        .then(if (visible) Modifier else Modifier.clearAndSetSemantics {})
}
