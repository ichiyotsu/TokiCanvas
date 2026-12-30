package com.nexio.pixiv.ui.components.switches

import org.junit.Assert.assertEquals
import org.junit.Test

class CodesignSwitchGeometryTest {
    @Test fun trackMatchesStableMusicGeometry() {
        assertEquals(52f, SwitchDefaults.width.value, 0f)
        assertEquals(32f, SwitchDefaults.height.value, 0f)
        assertEquals(24f, SwitchDefaults.thumbSize.value, 0f)
        assertEquals(16f, SwitchDefaults.uncheckedThumbSize.value, 0f)
        assertEquals(4f, SwitchDefaults.thumbPadding.value, 0f)
        assertEquals(2f, SwitchDefaults.trackBorder.value, 0f)
        assertEquals(20f, SwitchDefaults.width.value - 2 * SwitchDefaults.thumbPadding.value -
            SwitchDefaults.thumbSize.value, 0f)
    }

    @Test fun diameterInterpolatesAndClampsWithoutChangingCentreTravel() {
        assertEquals(16f, switchThumbDiameter(16f, 24f, 0f), 0f)
        assertEquals(20f, switchThumbDiameter(16f, 24f, 0.5f), 0f)
        assertEquals(24f, switchThumbDiameter(16f, 24f, 1f), 0f)
        assertEquals(16f, switchThumbDiameter(16f, 24f, -1f), 0f)
        assertEquals(24f, switchThumbDiameter(16f, 24f, 2f), 0f)
    }
}
