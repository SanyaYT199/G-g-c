package com.ggc

import android.graphics.Bitmap
import android.graphics.Rect
import android.media.Image

class ScreenFrameProcessor {

    fun process(image: Image): Bitmap? {
        return try {
            val plane = image.planes.firstOrNull()
                ?: return null

            val buffer = plane.buffer
            val pixelStride = plane.pixelStride
            val rowStride = plane.rowStride

            val width = image.width
            val height = image.height

            val rowPadding = rowStride -
                pixelStride * width

            val paddedWidth = width +
                rowPadding / pixelStride

            val fullBitmap = Bitmap.createBitmap(
                paddedWidth,
                height,
                Bitmap.Config.ARGB_8888
            )

            buffer.rewind()
            fullBitmap.copyPixelsFromBuffer(buffer)

            val result = Bitmap.createBitmap(
                fullBitmap,
                0,
                0,
                width,
                height
            )

            fullBitmap.recycle()
            result

        } catch (_: Exception) {
            null
        }
    }
}
