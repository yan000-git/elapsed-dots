// SPDX-License-Identifier: GPL-3.0-only
package io.github.yan000_git.elapseddots

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import java.time.LocalDate

/** Generates one up-to-date image, sets it as the lock screen wallpaper and frees the memory. */
object WallpaperApplier {

    private const val TAG = "WallpaperApplier"

    /**
     * Returns true on success. @Synchronized: two updates at once never hold two large
     * bitmaps in memory.
     */
    @Synchronized
    fun apply(context: Context, settings: AppSettings): Boolean {
        val app = context.applicationContext
        val manager = WallpaperManager.getInstance(app)
        if (!manager.isWallpaperSupported || !manager.isSetWallpaperAllowed) {
            Log.w(TAG, "Setting the wallpaper is not supported or not allowed on this device")
            return false
        }

        val (width, height) = WallpaperGenerator.targetSize(app, settings)
        val info = PeriodInfo.calculate(settings.startDate)
        var bitmap: Bitmap? = null
        return try {
            bitmap = WallpaperGenerator.render(width, height, settings, info)
            // allowBackup = false: a generated image does not need to be in the system backup.
            manager.setBitmap(bitmap, null, false, WallpaperManager.FLAG_LOCK)
            SettingsStore(app).lastAppliedDay = LocalDate.now().toEpochDay()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Failed to set the lock screen wallpaper", e)
            false
        } catch (e: OutOfMemoryError) {
            Log.e(TAG, "Not enough memory for a ${width}x$height wallpaper", e)
            false
        } finally {
            bitmap?.recycle()
        }
    }
}
