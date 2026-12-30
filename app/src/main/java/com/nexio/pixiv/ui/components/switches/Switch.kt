// Based on NexioUI 0.1.13 (Apache-2.0). Pexiov Smooth uses a local switch with pixel-aligned settling.
// 开关交互与手感移植自 COUI Kit 的 Switch（third_party/coui-kit, Apache-2.0）。

package com.nexio.pixiv.ui.components.switches

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.haooz.nexioui.internal.drawBlurredPathShadow
import com.haooz.nexioui.theme.NexioTheme
import com.haooz.softglass.shape.ContinuousCapsule
import kotlinx.coroutines.CoroutineScope
import kotlin.time.Clock

/**
 * Codesign 开关：52×32dp 轨道、关态16dp／开态24dp thumb（TokiMusic 0.2.2）。
 * 原 COUI 跟手拖拽、甩动吸附及 thumb 拉伸状态机保留。
 *
 * 宿主持有 checked；onCheckedChange 为 null 时仅展示状态、由整行持有点击与语义。
 * 颜色取自 [SwitchDefaults.colors]，与主题强调色一致。
 */
@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    colors: SwitchColors = SwitchDefaults.colors(),
    enabled: Boolean = true,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val hapticFeedback = LocalHapticFeedback.current
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val rtl = androidx.compose.ui.platform.LocalLayoutDirection.current == LayoutDirection.Rtl

    val widthPx = with(density) { SwitchDefaults.width.toPx() }
    // An animated thumb uses a fixed centre travel based on the largest diameter.
    val thumbPx = with(density) { SwitchDefaults.thumbSize.toPx() }
    val uncheckedThumbPx = with(density) { SwitchDefaults.uncheckedThumbSize.toPx() }
    val paddingPx = with(density) { SwitchDefaults.thumbPadding.toPx() }
    val travel = (widthPx - paddingPx * 2f - thumbPx).coerceAtLeast(1f)

    val state = remember(travel, rtl, scope) { CouiSwitchMotion(checked, travel, rtl, scope) }
    val currentChecked by rememberUpdatedState(checked)
    val callback by rememberUpdatedState(onCheckedChange)
    val source = remember { MutableInteractionSource() }
    var touchPressed by remember { mutableStateOf(false) }
    var pendingChecked by remember { mutableStateOf(checked) }

    SideEffect {
        pendingChecked = checked
        state.onCommit = { target ->
            if (target != currentChecked) callback?.invoke(target)
        }
        state.update(checked, enabled)
        if (!enabled) touchPressed = false
    }
    DisposableEffect(state) {
        onDispose {
            touchPressed = false
            state.dispose()
        }
    }
    LaunchedEffect(state.settled, checked) {
        withFrameNanos { }
        state.reconcile(currentChecked)
    }

    val focused by source.collectIsFocusedAsState()
    val focusProgress = rememberSwitchFeedback(enabled && focused, scope)

    val interactionInput = if (onCheckedChange != null) {
        Modifier.pointerInput(enabled, state, touchSlop) {
            if (!enabled) return@pointerInput
            val velocityTracker = VelocityTracker()
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                velocityTracker.resetTracking()
                velocityTracker.addPosition(Clock.System.now().toEpochMilliseconds(), down.position)
                val accepted = state.begin(down.position.x, down.position.y)
                var dragging = false
                var complete = false
                touchPressed = true
                try {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        val distance = (change.position - down.position).getDistance()
                        if (accepted && !dragging && distance > touchSlop) dragging = true
                        if (dragging) {
                            change.consume()
                            if (change.pressed) {
                                velocityTracker.addPosition(Clock.System.now().toEpochMilliseconds(), change.position)
                                state.drag(change.position.x, change.position.y)
                            }
                        }
                        if (!change.pressed) {
                            if (dragging) {
                                val velocity = velocityTracker.calculateVelocity()
                                state.attach(velocity.x, velocity.y)
                            } else {
                                // 点击不 snap 归位，避免连点瞬移；toggle 运行中由 update 反向重定向
                                if (accepted) state.cancelDrag()
                                val target = !pendingChecked
                                pendingChecked = target
                                hapticFeedback.performHapticFeedback(
                                    if (target) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff,
                                )
                                callback?.invoke(target)
                            }
                            // 释放点归本控件：不消费的话，外层 clickable / toggleable 会在同一帧
                            // 再触发一次，开关被翻两次，表现为「点了没反应」。
                            change.consume()
                            complete = true
                            break
                        }
                        if (!dragging) {
                            val finalEvent = awaitPointerEvent(PointerEventPass.Final)
                            if (finalEvent.changes.any { it.id == down.id && it.isConsumed }) break
                        }
                    }
                } finally {
                    touchPressed = false
                    if (!complete && accepted) state.cancel()
                }
            }
        }
    } else Modifier

    val semanticsInput = Modifier.semantics {
        role = Role.Switch
        toggleableState = ToggleableState(checked)
        if (!enabled) disabled()
        if (onCheckedChange != null && enabled) {
            onClick {
                hapticFeedback.performHapticFeedback(
                    if (!checked) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff,
                )
                onCheckedChange(!checked)
                true
            }
        }
    }

    val shape = ContinuousCapsule
    val thumbShadow = remember { ThumbShadowPath() }
    Box(
        modifier
            .then(semanticsInput)
            .then(interactionInput)
            .hoverable(interactionSource = source, enabled = enabled)
            .focusable(interactionSource = source, enabled = enabled)
            .semantics { if (state.stretch > 1f) stateDescription = "切换中" }
            .wrapContentSize(Alignment.Center)
            .requiredSize(SwitchDefaults.width, SwitchDefaults.height)
            .drawWithCache {
                val outlinePath = (shape.createOutline(size, layoutDirection, this) as? Outline.Generic)?.path
                val stroke = Stroke(3.dp.toPx().toInt() * 2f)
                onDrawBehind {
                    if (enabled) outlinePath?.let { path ->
                        clipPath(path, ClipOp.Difference) {
                            drawPath(
                                path,
                                colors.focusOutline.copy(alpha = colors.focusOutline.alpha * focusProgress()),
                                style = stroke,
                            )
                        }
                    }
                }
            }
            .clip(shape)
            .drawBehind {
                val track = if (enabled) {
                    lerp(colors.uncheckedTrackColor, colors.checkedTrackColor, state.fraction)
                } else if (checked) colors.disabledCheckedTrackColor else colors.disabledUncheckedTrackColor
                drawRect(track)
                // Match stable Music: the off track has an outline and the on track
                // blends to the accent. Keep the border entirely inside the capsule.
                val stroke = SwitchDefaults.trackBorder.toPx()
                val inset = stroke / 2f
                val outline = if (enabled) lerp(colors.uncheckedBorderColor, colors.checkedTrackColor, state.fraction)
                    else colors.uncheckedBorderColor.copy(alpha = 0.38f)
                drawRoundRect(color = outline, topLeft = Offset(inset, inset),
                    size = Size(size.width - stroke, size.height - stroke),
                    cornerRadius = CornerRadius((size.height - stroke) / 2f), style = Stroke(stroke))
            },
    ) {
        Canvas(Modifier.requiredSize(SwitchDefaults.width, SwitchDefaults.height)) {
            val thumbColor = if (enabled) {
                lerp(colors.uncheckedThumbColor, colors.checkedThumbColor, state.fraction)
            } else if (checked) colors.disabledCheckedThumbColor else colors.disabledUncheckedThumbColor
            val diameter = switchThumbDiameter(uncheckedThumbPx, thumbPx, state.fraction)
            val stretched = diameter * state.stretch
            val center = paddingPx + thumbPx / 2f + state.translation
            val x = center - stretched / 2f
            val y = (size.height - diameter) / 2f
            val radius = CornerRadius(diameter / 2f)
            if (enabled) {
                translate(x, y + ThumbShadowOffsetPx) {
                    drawBlurredPathShadow(
                        thumbShadow.path(Size(stretched, diameter)),
                        ThumbShadowColor,
                        ThumbShadowBlurPx,
                    )
                }
            }
            drawRoundRect(
                color = thumbColor,
                topLeft = Offset(x, y),
                size = Size(stretched, diameter),
                cornerRadius = radius,
            )
        }
    }
}

object SwitchDefaults {
    // Material3 Switch track size used by TokiMusic stable 0.2.2 TokiSwitch.
    val width: Dp = 52.dp
    val height: Dp = 32.dp
    val thumbSize: Dp = 24.dp
    val uncheckedThumbSize: Dp = 16.dp
    val thumbPadding: Dp = 4.dp
    val trackBorder: Dp = 2.dp
    val shape = ContinuousCapsule

    internal const val transformVelocityPx = 1000f
    internal const val transformDistancePx = 4f
    internal const val toggleResponse = .4f
    internal const val toggleBounce = 0f
    internal const val dragResponse = .3f
    internal const val dragBounce = 0f
    internal const val attachResponse = .4f
    internal const val attachBounce = 0f

    /** Match TokiMusic 0.2.2: primary/onPrimary when on, neutral surface/outline when off. */
    @Composable
    fun colors(): SwitchColors {
        val dark = NexioTheme.colorScheme.background.luminance() < .5f
        val accent = NexioTheme.colorScheme.primary
        return SwitchColors(
            checkedThumbColor = NexioTheme.colorScheme.onPrimary,
            uncheckedThumbColor = NexioTheme.colorScheme.onSurfaceVariant,
            disabledCheckedThumbColor = if (dark) Color(0x29FFFFFF) else Color(0x8AFFFFFF),
            disabledUncheckedThumbColor = if (dark) Color(0x29FFFFFF) else Color(0x8AFFFFFF),
            checkedTrackColor = accent,
            uncheckedTrackColor = NexioTheme.colorScheme.surfaceContainerHighest,
            uncheckedBorderColor = NexioTheme.colorScheme.outline,
            disabledCheckedTrackColor = if (dark) Color(0xFF414148) else Color(0xFFD8D8DC),
            disabledUncheckedTrackColor = if (dark) Color(0x80505050) else Color(0x80E5E5E5),
            focusOutline = accent.copy(alpha = .4f),
        )
    }
}

@Immutable
data class SwitchColors(
    val checkedThumbColor: Color,
    val uncheckedThumbColor: Color,
    val disabledCheckedThumbColor: Color,
    val disabledUncheckedThumbColor: Color,
    val checkedTrackColor: Color,
    val uncheckedTrackColor: Color,
    val disabledCheckedTrackColor: Color,
    val disabledUncheckedTrackColor: Color,
    val focusOutline: Color = Color.Transparent,
    val uncheckedBorderColor: Color = Color.Transparent,
)

internal fun switchThumbDiameter(unchecked: Float, checked: Float, fraction: Float): Float =
    unchecked + (checked - unchecked) * fraction.coerceIn(0f, 1f)

private val ThumbShadowColor = Color(0x19000000)
private const val ThumbShadowBlurPx = 8f
private const val ThumbShadowOffsetPx = 4f

/** 静止时复用同一条 Path，只有 thumb 尺寸变化才重建。 */
private class ThumbShadowPath {
    private var previous = Size.Zero
    private var cached = Path()

    fun path(size: Size): Path {
        if (size != previous) {
            previous = size
            cached = Path().apply {
                addRoundRect(RoundRect(0f, 0f, size.width, size.height, CornerRadius(size.height / 2f)))
            }
        }
        return cached
    }
}

@Composable
private fun rememberSwitchFeedback(active: Boolean, scope: CoroutineScope): () -> Float {
    val effect = remember(scope) { SwitchFeedbackProgress(scope) }
    SideEffect { effect.setActive(active) }
    DisposableEffect(effect) { onDispose { effect.dispose() } }
    return { effect.value }
}

/** 对齐 COUI CouiStateProgress：response .3 临界阻尼，短按保底 70% 再退场。 */
private class SwitchFeedbackProgress(scope: CoroutineScope) {
    private val spring = CouiSpring(0f, scope)
    private var active = false
    private var pendingRelease = false
    val value: Float get() = spring.value / ProgressMax

    fun setActive(next: Boolean) {
        if (active == next) return
        active = next
        if (!next && spring.isRunning && spring.value <= MinimumPress) {
            pendingRelease = true
        } else {
            pendingRelease = false
            animate(if (next) ProgressMax else 0f)
        }
    }

    private fun animate(target: Float) {
        spring.animateTo(target, response = 0.3f, onEnd = {
            if (pendingRelease) {
                pendingRelease = false
                animate(0f)
            }
        })
    }

    fun dispose() {
        pendingRelease = false
        spring.cancelComplete()
    }

    private companion object {
        const val ProgressMax = 10_000f
        const val MinimumPress = 7_000f
    }
}
