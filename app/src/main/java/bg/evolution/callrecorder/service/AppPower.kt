package bg.evolution.callrecorder.service

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.service.notification.NotificationListenerService
import bg.evolution.callrecorder.core.Logx
import bg.evolution.callrecorder.detect.CallNotificationListener
import bg.evolution.callrecorder.detect.PhoneStateReceiver
import bg.evolution.callrecorder.detect.RecorderAccessibilityService

/**
 * The app's main switch. Off means nothing of the app runs in the background: call state
 * broadcasts no longer start it, the notification listener is disconnected, the accessibility
 * service stops receiving events, and a running recording is stopped (and saved).
 * Permissions stay granted, so switching on works again at once, without any setup.
 */
object AppPower {
    fun apply(context: Context, on: Boolean) {
        val app = context.applicationContext
        setEnabled(app, PhoneStateReceiver::class.java, on)
        val listener = ComponentName(app, CallNotificationListener::class.java)
        val listenerChanged = setEnabled(app, CallNotificationListener::class.java, on)
        if (on && listenerChanged) {
            // Ask Android to connect the listener again straight away.
            runCatching { NotificationListenerService.requestRebind(listener) }
        }
        RecorderAccessibilityService.setActive(on)
        if (!on) runCatching { bg.evolution.callrecorder.AppGraph.get(app).controller.stop() }
        Logx.i("App switched ${if (on) "on" else "off"}")
    }

    /** Returns true if the state had to be changed. */
    private fun setEnabled(context: Context, cls: Class<*>, on: Boolean): Boolean {
        val component = ComponentName(context, cls)
        val pm = context.packageManager
        val wanted = if (on) PackageManager.COMPONENT_ENABLED_STATE_DEFAULT else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        val current = runCatching { pm.getComponentEnabledSetting(component) }.getOrNull() ?: return false
        // "Default" and "enabled" both mean on for these components.
        val isOn = current != PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        if (isOn == on) return false
        return runCatching {
            pm.setComponentEnabledSetting(component, wanted, PackageManager.DONT_KILL_APP)
            true
        }.getOrElse {
            Logx.w("Cannot switch ${cls.simpleName}", it)
            false
        }
    }
}
