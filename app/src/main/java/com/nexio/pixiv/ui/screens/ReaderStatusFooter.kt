package com.nexio.pixiv.ui.screens

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.haooz.nexioui.text.NexioText
import com.nexio.pixiv.data.I18n.t
import java.util.Date
import kotlin.math.roundToInt

internal data class ReadingBattery(val percent: Int, val charging: Boolean)

internal fun readingBattery(level: Int, scale: Int, status: Int): ReadingBattery? {
    if (level < 0 || scale <= 0) return null
    return ReadingBattery((level.toFloat() / scale * 100f).roundToInt().coerceIn(0, 100),
        status == BatteryManager.BATTERY_STATUS_CHARGING)
}

/** Local device status only. A single receiver is attached while the unobstructed
 * reading footer is visible and removed when the reader or the footer closes. */
@Composable
internal fun ReaderStatusFooter(
    progress: String,
    ink: Color,
    background: Color,
    horizontalPadding: Dp,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    fun currentTime() = DateFormat.getTimeFormat(context).format(Date())
    fun battery(intent: Intent?) = intent?.let {
        readingBattery(it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1),
            it.getIntExtra(BatteryManager.EXTRA_SCALE, -1),
            it.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN))
    }
    var time by remember(context) { mutableStateOf(currentTime()) }
    var value by remember(context) { mutableStateOf<ReadingBattery?>(null) }
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                if (intent.action == Intent.ACTION_BATTERY_CHANGED) value = battery(intent)
                else time = currentTime()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        value = battery(ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED))
        onDispose { context.unregisterReceiver(receiver) }
    }
    Row(
        modifier = modifier.fillMaxWidth().background(background).navigationBarsPadding()
            .padding(horizontal = horizontalPadding, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NexioText(progress, fontSize = 12.sp, lineHeight = 16.sp, color = ink,
            modifier = Modifier.weight(1f), maxLines = 1)
        NexioText(time, fontSize = 12.sp, lineHeight = 16.sp, color = ink, maxLines = 1)
        value?.let { state ->
            val label = state.percent.toString() + "%" + if (state.charging) " · " + t("充电中") else ""
            NexioText(label, fontSize = 12.sp, lineHeight = 16.sp, color = ink, maxLines = 1)
        }
    }
}
