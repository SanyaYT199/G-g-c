package com.ggc

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import android.graphics.Color
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat

class MainActivity : Activity() {

    private lateinit var status: TextView

    private val capturePermission =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK && result.data != null) {
                val serviceIntent = Intent(
                    this,
                    ScreenCaptureService::class.java
                ).apply {
                    putExtra(
                        ScreenCaptureService.EXTRA_RESULT_CODE,
                        result.resultCode
                    )
                    putExtra(
                        ScreenCaptureService.EXTRA_RESULT_DATA,
                        result.data
                    )
                }

                ContextCompat.startForegroundService(
                    this,
                    serviceIntent
                )

                status.text = "Запрос захвата отправлен"
            } else {
                status.text = "Разрешение на захват не получено"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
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

        status = TextView(this).apply {
            text = "Ожидание запуска"
            textSize = 17f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        val startButton = Button(this).apply {
            text = "РАЗРЕШИТЬ ЗАХВАТ ЭКРАНА"

            setOnClickListener {
                val manager = getSystemService(
                    MEDIA_PROJECTION_SERVICE
                ) as MediaProjectionManager

                capturePermission.launch(
                    manager.createScreenCaptureIntent()
                )
            }
        }

        val stopButton = Button(this).apply {
            text = "ОСТАНОВИТЬ ЗАХВАТ"

            setOnClickListener {
                stopService(
                    Intent(
                        this@MainActivity,
                        ScreenCaptureService::class.java
                    )
                )

                status.text = "Захват остановлен"
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(startButton)
        layout.addView(stopButton)

        setContentView(layout)
    }
}
