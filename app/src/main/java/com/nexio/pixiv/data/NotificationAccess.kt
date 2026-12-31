package com.nexio.pixiv.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** POST_NOTIFICATIONS is a runtime permission only on API 33 and later.
 * Android 12 uses the system's app notifications switch instead. */
internal fun hasNotificationAccess(context: Context): Boolean =
    notificationAccessForSdk(
        sdk = Build.VERSION.SDK_INT,
        appEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled(),
        runtimeGranted = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED,
    )

internal fun notificationAccessForSdk(sdk: Int, appEnabled: Boolean, runtimeGranted: Boolean): Boolean =
    appEnabled && (sdk < 33 || runtimeGranted)

internal fun shouldRequestNotificationPermission(sdk: Int, currentlyGranted: Boolean): Boolean =
    sdk >= 33 && !currentlyGranted
