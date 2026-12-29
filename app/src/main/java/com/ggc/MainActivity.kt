
package com.ggc

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import java.util.concurrent.atomic.AtomicBoolean

class MainActivity : ComponentActivity() {

    private lateinit var statusText: TextView
    private lateinit var startButton: Button
    private lateinit var stopButton: Button

    private lateinit var vision: GameVision

    private val frameBusy = AtomicBoolean(false)

    private val screenCaptureLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == Activity.RESULT_OK &&
                result.data != null
            ) {
                startScreenCapture(
                    result.resultCode,
                    result.data!!
                )
            } else {
                statusText.text = "Разрешение на захват экрана отклонено"
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        vision = GameVision()

        createInterface()
    }

    private fun createInterface() {

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }

        val title = TextView(this).apply {
            text = "G-G-C"
            textSize = 30f
            gravity = Gravity.CENTER
        }

        statusText = TextView(this).apply {
            text = "Гоша готов к работе"
            textSize = 17f
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 30)
        }

        startButton = Button(this).apply {
            text = "Начать анализ экрана"
            setOnClickListener {
                requestScreenCapture()
            }
        }

        stopButton = Button(this).apply {
            text = "Остановить"
            isEnabled = false
            setOnClickListener {
                stopScreenCapture()
            }
        }

        layout.addView(title)
        layout.addView(statusText)
        layout.addView(startButton)
        layout.addView(stopButton)

        setContentView(layout)
    }

    private fun requestScreenCapture() {

        val manager = getSystemService(
            Context.MEDIA_PROJECTION_SERVICE
        ) as MediaProjectionManager

        screenCaptureLauncher.launch(
            manager.createScreenCaptureIntent()
        )
    }

    private fun startScreenCapture(
        resultCode: Int,
        data: Intent
    ) {

        val serviceIntent = Intent(
            this,
            ScreenCaptureService::class.java
        ).apply {
            putExtra(
                ScreenCaptureService.EXTRA_RESULT_CODE,
                resultCode
            )

            putExtra(
                ScreenCaptureService.EXTRA_RESULT_DATA,
                data
            )
        }

        try {
            ScreenCaptureService.onFrameReceived = { bitmap ->
                processFrame(bitmap)
            }

            ContextCompat.startForegroundService(
                this,
                serviceIntent
            )

            statusText.text = "Захват экрана активен"
            startButton.isEnabled = false
            stopButton.isEnabled = true

        } catch (error: Exception) {

            ScreenCaptureService.onFrameReceived = null

            statusText.text =
                "Ошибка запуска: ${error.message}"

        }
    }

    private fun processFrame(
        bitmap: android.graphics.Bitmap
    ) {

        if (!frameBusy.compareAndSet(false, true)) {
            bitmap.recycle()
            return
        }

        try {

            vision.analyze(
                bitmap,

                onResult = { result ->

                    if (!bitmap.isRecycled) {
                        bitmap.recycle()
                    }

                    frameBusy.set(false)

                    runOnUiThread {
                        statusText.text =
                            "Экран проанализирован\n" +
                            "Размер: ${result.screenInfo.width} x " +
                            "${result.screenInfo.height}\n" +
                            "Яркость: ${result.screenInfo.averageBrightness}\n" +
                            "Распознанный текст:\n" +
                            result.recognizedText.take(500)
                    }
                },

                onError = { error ->

                    if (!bitmap.isRecycled) {
                        bitmap.recycle()
                    }

                    frameBusy.set(false)

                    runOnUiThread {
                        statusText.text =
                            "Ошибка распознавания: ${error.message}"
                    }
                }
            )

        } catch (error: Exception) {

            if (!bitmap.isRecycled) {
                bitmap.recycle()
            }

            frameBusy.set(false)

            runOnUiThread {
                statusText.text =
                    "Ошибка анализа: ${error.message}"
            }
        }
    }

    private fun stopScreenCapture() {

        ScreenCaptureService.onFrameReceived = null

        stopService(
            Intent(this, ScreenCaptureService::class.java)
        )

        frameBusy.set(false)

        statusText.text = "Захват экрана остановлен"

        startButton.isEnabled = true
        stopButton.isEnabled = false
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
