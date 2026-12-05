package bg.evolution.callrecorder.audio

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import bg.evolution.callrecorder.core.Logx

/**
 * Android doesn't let any ordinary app record the other person in an internet call: only the
 * microphone can be recorded. With the loudspeaker on, the microphone hears them too. This
 * turns the loudspeaker on while such a call is recorded (unless headphones or Bluetooth are in
 * use) and gives the routing back when recording stops. Not every phone lets an app do this.
 */
object SpeakerRoute {
    private val main = Handler(Looper.getMainLooper())
    @Volatile private var engaged = false

    /** True if the loudspeaker is playing the call right now. */
    fun isSpeakerOn(context: Context): Boolean {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            am.communicationDevice?.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
        } else {
            @Suppress("DEPRECATION")
            am.isSpeakerphoneOn
        }
    }

    /** Headphones or a Bluetooth headset: then the call stays where the user wants it. */
    private fun headsetConnected(am: AudioManager): Boolean =
        am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any {
            it.type in setOf(
                AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
                AudioDeviceInfo.TYPE_BLUETOOTH_SCO, AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
                AudioDeviceInfo.TYPE_USB_HEADSET, AudioDeviceInfo.TYPE_BLE_HEADSET,
            )
        }

    fun engage(context: Context) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (headsetConnected(am)) return
        engaged = true
        // The calling app often picks the earpiece again once the call connects: insist a few times.
        listOf(0L, 1_500L, 4_000L).forEach { delay ->
            main.postDelayed({ if (engaged) apply(am) }, delay)
        }
    }

    private fun apply(am: AudioManager) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (am.communicationDevice?.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER) return
                am.availableCommunicationDevices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
                    ?.let { am.setCommunicationDevice(it) }
            } else {
                @Suppress("DEPRECATION")
                am.isSpeakerphoneOn = true
            }
        }.onFailure { Logx.w("Cannot turn the loudspeaker on", it) }
    }

    fun release(context: Context) {
        if (!engaged) return
        engaged = false
        main.removeCallbacksAndMessages(null)
        val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) am.clearCommunicationDevice()
            else @Suppress("DEPRECATION") { am.isSpeakerphoneOn = false }
        }
    }
}
