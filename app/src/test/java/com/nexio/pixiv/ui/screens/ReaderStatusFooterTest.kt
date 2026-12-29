package com.nexio.pixiv.ui.screens

import android.os.BatteryManager
import com.nexio.pixiv.data.ReaderStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReaderStatusFooterTest {
    @Test fun batteryReportsActualPercentAndCharging() {
        assertEquals(ReadingBattery(75, true), readingBattery(3, 4, BatteryManager.BATTERY_STATUS_CHARGING))
        assertEquals(ReadingBattery(100, false), readingBattery(150, 100, BatteryManager.BATTERY_STATUS_DISCHARGING))
        assertNull(readingBattery(-1, 100, BatteryManager.BATTERY_STATUS_UNKNOWN))
        assertNull(readingBattery(10, 0, BatteryManager.BATTERY_STATUS_UNKNOWN))
    }
    @Test fun fiveSpacingOptionsPreserveOriginalPreferences() {
        assertEquals(5, ReaderStyle.LINE_SPACINGS.size)
        assertEquals(5, ReaderStyle.PARAGRAPH_SPACINGS.size)
        assertEquals(1.9f, ReaderStyle().lineSpacing)
        assertEquals(12, ReaderStyle().paragraphSpacing)
    }
}
