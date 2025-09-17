package com.intense.earnotify

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.provider.Settings.Secure
import android.widget.Button
import android.widget.TextView
import androidx.activity.ComponentActivity
import com.example.myapplication.R

class MainActivity : ComponentActivity() {

    private lateinit var textStatus: TextView
    private lateinit var buttonSettings: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        textStatus = findViewById(R.id.textStatus)
        buttonSettings = findViewById(R.id.buttonSettings)

        updateStatusText()

        buttonSettings.setOnClickListener {
            startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
    }

    override fun onResume() {
        super.onResume()
        updateStatusText()
    }

    private fun updateStatusText() {
        val enabled = isNotificationListenerEnabled(this, NotificationListener::class.java)
        val statusText = if (enabled) "Enabled" else "Disabled"
        textStatus.text = "Listener status: $statusText"
    }

    private fun isNotificationListenerEnabled(context: Context, serviceClass: Class<*>): Boolean {
        val pkgName = context.packageName
        val flat = Secure.getString(context.contentResolver, "enabled_notification_listeners")
        if (!flat.isNullOrEmpty()) {
            val names = flat.split(":")
            for (name in names) {
                val componentName = ComponentName.unflattenFromString(name)
                if (componentName != null && componentName.packageName == pkgName &&
                    componentName.className == serviceClass.name) {
                    return true
                }
            }
        }
        return false
    }
}