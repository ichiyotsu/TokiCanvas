package com.nexio.pixiv.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationAccessTest {
    @Test fun android12DoesNotRequestMissingRuntimePermission() {
        for (sdk in listOf(31, 32)) {
            assertTrue(notificationAccessForSdk(sdk, appEnabled = true, runtimeGranted = false))
            assertFalse(notificationAccessForSdk(sdk, appEnabled = false, runtimeGranted = true))
            assertFalse(shouldRequestNotificationPermission(sdk, currentlyGranted = false))
        }
    }

    @Test fun android13Through17RespectBothPermissionAndAppToggle() {
        for (sdk in 33..37) {
            assertTrue(notificationAccessForSdk(sdk, appEnabled = true, runtimeGranted = true))
            assertFalse(notificationAccessForSdk(sdk, appEnabled = true, runtimeGranted = false))
            assertFalse(notificationAccessForSdk(sdk, appEnabled = false, runtimeGranted = true))
            assertTrue(shouldRequestNotificationPermission(sdk, currentlyGranted = false))
            assertFalse(shouldRequestNotificationPermission(sdk, currentlyGranted = true))
        }
    }
}
