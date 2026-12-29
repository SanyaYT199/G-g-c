package com.ggc

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager

class ScreenCaptureManager(
    private val context: Context
) {

    private val manager =
        context.getSystemService(
            Context.MEDIA_PROJECTION_SERVICE
        ) as MediaProjectionManager

    fun createPermissionIntent(): Intent {
        return manager.createScreenCaptureIntent()
    }

    fun createProjection(
        resultCode: Int,
        data: Intent
    ): MediaProjection {
        return manager.getMediaProjection(
            resultCode,
            data
        )
    }
}
