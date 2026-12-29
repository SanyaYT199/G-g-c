
package com.ggc

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.content.Intent
import android.provider.Settings
import android.media.projection.MediaProjectionManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import android.graphics.Color
import android.graphics.Bitmap
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import java.util.concurrent.atomic.AtomicBoolean

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var recognizedText: TextView
    private lateinit var vision: GameVision

    private val handler = Handler(Looper.getMainLooper())
    private val frameBusy = AtomicBoolean(false)

    @Volatile
    private var lastFrameTime = 0L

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

                status.text = "Захват экрана запущен"
            } else {
                status.text = "Разрешение не получено"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        vision = GameVision()

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
            setBackgroundColor(Color.rgb(18, 20, 28))
        }

        val title = TextView(this).apply {
            text = "G-G-C"
            textSize = 34f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "Гоша ожидает запуска"
            textSize = 17f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        recognizedText = TextView(this).apply {
            text = "Распознанный текст появится здесь"
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val accessibilityButton = Button(this).apply {
            text = "ВКЛЮЧИТЬ УПРАВЛЕНИЕ"

            setOnClickListener {
                startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                )
            }
        }

        val startButton = Button(this).apply {
            text = "ЗАПУСТИТЬ ЗАХВАТ ЭКРАНА"

            setOnClickListener {
                ScreenCaptureService.onFrameReceived =
                    { bitmap -> processFrame(bitmap) }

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
                ScreenCaptureService.onFrameReceived = null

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
        layout.addView(accessibilityButton)
        layout.addView(startButton)
        layout.addView(stopButton)
        layout.addView(recognizedText)

        setContentView(layout)
    }

    private fun processFrame(bitmap: Bitmap) {
        val now = SystemClock.elapsedRealtime()

        if (now - lastFrameTime < 1200 ||
            !frameBusy.compareAndSet(false, true)
        ) {
            bitmap.recycle()
            return
        }

        lastFrameTime = now

        vision.analyze(
            bitmap,
            onResult = { result ->
                handler.post {
                    if (!isFinishing && !isDestroyed) {
                        status.text = "Гоша видит экран"

                        recognizedText.text =
                            if (result.recognizedText.isBlank()) {
                                "Текст на экране не обнаружен"
                            } else {
                                result.recognizedText
                            }
                    }

                    bitmap.recycle()
                    frameBusy.set(false)
                }
            },
            onError = {
                handler.post {
                    status.text = "Ошибка распознавания"
                    bitmap.recycle()
                    frameBusy.set(false)
                }
            }
        )
    }

    override fun onDestroy() {
        ScreenCaptureService.onFrameReceived = null

        stopService(
            Intent(this, ScreenCaptureService::class.java)
        )

        vision.close()
        super.onDestroy()
    }
}
