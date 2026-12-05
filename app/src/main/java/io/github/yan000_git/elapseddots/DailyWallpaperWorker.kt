// SPDX-License-Identifier: GPL-3.0-only
package io.github.yan000_git.elapseddots

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.time.LocalDate

/** Runs in the background once a day (and on date / time zone changes and after boot). */
class DailyWallpaperWorker(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        val store = SettingsStore(applicationContext)
        val settings = store.load()

        // Auto-update is off: remove the daily job so the app is not woken up for nothing.
        if (!settings.autoUpdate) {
            WallpaperScheduler.cancelDaily(applicationContext)
            return Result.success()
        }

        if (inputData.getBoolean(WallpaperScheduler.KEY_REPLAN, false)) {
            WallpaperScheduler.scheduleDaily(applicationContext)
        }

        // Already updated today: draw nothing, save battery.
        if (store.lastAppliedDay == LocalDate.now().toEpochDay()) return Result.success()

        return when {
            WallpaperApplier.apply(applicationContext, settings) -> Result.success()
            runAttemptCount < MAX_ATTEMPTS -> Result.retry()
            else -> Result.failure()
        }
    }

    private companion object {
        const val MAX_ATTEMPTS = 3
    }
}
