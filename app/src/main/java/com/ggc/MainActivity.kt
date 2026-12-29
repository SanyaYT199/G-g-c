package com.ggc

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var status: TextView
    private var running = false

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
            text = "Статус: выключен"
            textSize = 18f
            setTextColor(Color.rgb(255, 100, 100))
            gravity = Gravity.CENTER
        }

        val button = Button(this).apply {
            text = "ЗАПУСТИТЬ ГОШУ"
            setOnClickListener {
                running = !running

                if (running) {
                    text = "ОСТАНОВИТЬ ГОШУ"
                    status.text = "Статус: приложение запущено"
                    status.setTextColor(Color.GREEN)
                } else {
                    text = "ЗАПУСТИТЬ ГОШУ"
                    status.text = "Статус: выключен"
                    status.setTextColor(Color.RED)
                }
            }
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(status)

        root.addView(
            button,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                60
            ).apply {
                topMargin = 32
            }
        )

        setContentView(root)
    }
}
