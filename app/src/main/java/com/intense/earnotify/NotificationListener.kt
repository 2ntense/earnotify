package com.intense.earnotify

import android.app.Notification
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.SoundPool
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import com.example.myapplication.R

class NotificationListener : NotificationListenerService() {
    private lateinit var soundPool: SoundPool
    private var soundId: Int = 0
    private var loaded = false

    override fun onCreate() {
        super.onCreate()

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(1)
            .setAudioAttributes(audioAttributes)
            .build()

        soundId = soundPool.load(this, R.raw.notification_sound, 1)
        soundPool.setOnLoadCompleteListener { _, _, status ->
            loaded = (status == 0)
        }
    }

    private fun isBluetoothConnected(): Boolean {
        val audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        val devices = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        return devices.any {
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                    it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
        }
    }

    private fun isTargetNotification(sbn: StatusBarNotification): Boolean {
        if (sbn.packageName != "com.discord") {
            return false
        }
        val notificationBodyText = sbn.notification.extras.getString(Notification.EXTRA_TEXT)
        return notificationBodyText?.startsWith("H2S") ?: false
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (!isTargetNotification(sbn)) {
            return
        }

        try {
            if (isBluetoothConnected() && loaded) {
                soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
            }
        } catch (e: Exception) {
            Log.e("NotifListener", "Error playing sound", e)
        }
    }

    override fun onDestroy() {
        soundPool.release()
        super.onDestroy()
    }
}