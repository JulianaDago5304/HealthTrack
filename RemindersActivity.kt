package com.healthtrack.app

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import androidx.core.content.ContextCompat

class RemindersActivity : AppCompatActivity() {

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reminders)

        val container = findViewById<LinearLayout>(R.id.reminderContainer)
        Type.all.forEach { type ->
            val row = layoutInflater.inflate(R.layout.item_reminder, container, false)
            val name = row.findViewById<TextView>(R.id.reminderName)
            val timeButton = row.findViewById<Button>(R.id.timeButton)
            val toggle = row.findViewById<SwitchCompat>(R.id.reminderSwitch)

            name.text = Type.label(type)
            timeButton.text = formatTime(Reminders.hour(this, type), Reminders.minute(this, type))
            toggle.isChecked = Reminders.isEnabled(this, type)

            timeButton.setOnClickListener {
                TimePickerDialog(
                    this,
                    { _, h, m ->
                        Reminders.setTime(this, type, h, m)
                        timeButton.text = formatTime(h, m)
                        Reminders.schedule(this, type)
                    },
                    Reminders.hour(this, type),
                    Reminders.minute(this, type),
                    true
                ).show()
            }

            toggle.setOnCheckedChangeListener { _, on ->
                Reminders.setEnabled(this, type, on)
                Reminders.schedule(this, type)
                if (on && Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED
                ) {
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            container.addView(row)
        }

        findViewById<Button>(R.id.backButton).setOnClickListener { finish() }
    }

    private fun formatTime(h: Int, m: Int) = String.format("%02d:%02d", h, m)
}
