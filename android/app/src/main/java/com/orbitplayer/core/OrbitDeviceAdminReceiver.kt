package com.orbitplayer.core

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent
import com.orbitplayer.ui.MainActivity

/**
 * Device admin / Device Owner receiver. Lets the app be promoted to Device Owner (kiosk tier 3)
 * either with adb on a TV:
 *   adb shell dpm set-device-owner com.orbitplayer/com.orbitplayer.core.OrbitDeviceAdminReceiver
 * or, with no adb and no cable, by scanning the enrollment QR from the panel on a factory-reset
 * phone/tablet (tap the first setup screen 6 times to open the scanner).
 */
class OrbitDeviceAdminReceiver : DeviceAdminReceiver() {
    /**
     * Fired at the end of QR / NFC provisioning, once this app is already Device Owner. Open Orbit so
     * the device lands in the app instead of an empty screen; from there it registers with the panel
     * and the kiosk/launcher config is applied as usual.
     */
    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        runCatching {
            context.startActivity(
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }
}
