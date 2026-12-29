package com.ggc

import android.app.Activity
import android.os.Bundle
import android.content.ComponentName
import android.content.Intent
import android.provider.Settings
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var status: TextView

    private fun isServiceEnabled(): Boolean {
        val enabled = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val component = ComponentName(
            this,
            GGCAccessibilityService::class.java
        ).flattenToString()

        return enabled.split(":").any {
            it.equals(component, ignoreCase = true)
        }
    }

    private fun updateStatus() {
        if (isServiceEnabled()) {
            status.text = "Управление экраном: подключено"
            status.setTextColor(Color.GREEN)
        } else {
            status.text = "Управление экраном: выключено"
            status.setTextColor(Color.RED)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.rgb(18, 20, 28))
        }

        val title = TextView(this).apply {
            text = "G-G-C"
            textSize = 34f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "Gosha Game Controller"
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            textSize = 17f
            gravity = Gravity.CENTER
        }

        val button = Button(this).apply {
            text = "НАСТРОИТЬ УПРАВЛЕНИЕ"
            setOnClickListener {
                startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                )
            }
        }

        root.addView(title)
        root.addView(subtitle)

        root.addView(
            status,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                70
            )
        )

        root.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                60
            )
        )

        setContentView(root)
        updateStatus()
    }

    override fun onResume() {
        super.onResume()

        if (::status.isInitialized) {
            updateStatus()
        }
    }
}
