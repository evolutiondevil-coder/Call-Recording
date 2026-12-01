package bg.evolution.callrecorder.service

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import bg.evolution.callrecorder.detect.CallNotificationListener
import bg.evolution.callrecorder.detect.PhoneStateReceiver
import bg.evolution.callrecorder.ui.setup.SetupMemory
import bg.evolution.callrecorder.ui.setup.SetupStatus
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class AppPowerTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun state(cls: Class<*>) = context.packageManager.getComponentEnabledSetting(ComponentName(context, cls))

    @Test
    fun offDisconnectsEverythingAndOnBringsItBack() {
        AppPower.apply(context, false)
        assertThat(state(PhoneStateReceiver::class.java)).isEqualTo(PackageManager.COMPONENT_ENABLED_STATE_DISABLED)
        assertThat(state(CallNotificationListener::class.java)).isEqualTo(PackageManager.COMPONENT_ENABLED_STATE_DISABLED)
        AppPower.apply(context, false) // switching off twice changes nothing
        AppPower.apply(context, true)
        assertThat(state(PhoneStateReceiver::class.java)).isEqualTo(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
        assertThat(state(CallNotificationListener::class.java)).isEqualTo(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
    }

    private fun status(accessibility: Boolean, battery: Boolean) = SetupStatus(
        microphone = true, phone = true, callLog = true, contacts = true, notifications = true,
        accessibility = accessibility, notificationAccess = true, batteryUnrestricted = battery,
    )

    @Test
    fun stepsSwitchedOffByAnUpdateAreNamed() {
        SetupMemory.remember(context, status(accessibility = true, battery = false))
        assertThat(SetupMemory.lost(context, status(accessibility = true, battery = false))).isEmpty()
        // Battery was never allowed, so only Accessibility counts as lost.
        assertThat(SetupMemory.lost(context, status(accessibility = false, battery = false)))
            .containsExactly(SetupMemory.Step.ACCESSIBILITY)
    }
}
