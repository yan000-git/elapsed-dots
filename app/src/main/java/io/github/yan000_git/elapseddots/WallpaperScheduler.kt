// SPDX-License-Identifier: GPL-3.0-only
package io.github.yan000_git.elapseddots

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/** All WorkManager calls in one place. Call from a background thread when possible. */
object WallpaperScheduler {

    private const val DAILY_WORK_NAME = "elapsed_dots_daily"
    private const val NOW_WORK_NAME = "elapsed_dots_now"
    private const val UPDATE_HOUR = 0
    private const val UPDATE_MINUTE = 5          // 00:05, right after midnight
    private const val MIN_DELAY_MS = 60_000L
    private const val REPEAT_HOURS = 24L

    const val KEY_REPLAN = "replan"

    /** Turns the daily update on or off according to the settings. */
    fun sync(context: Context, settings: AppSettings) {
        if (settings.autoUpdate) scheduleDaily(context) else cancel(context)
    }

    /** Makes sure the daily job exists, without touching it if it is already scheduled. */
    fun ensureDaily(context: Context) = enqueueDaily(context, ExistingPeriodicWorkPolicy.KEEP)

    /** (Re)creates the daily job so that its first run is the next 00:05. */
    fun scheduleDaily(context: Context) =
        enqueueDaily(context, ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE)

    private fun enqueueDaily(context: Context, policy: ExistingPeriodicWorkPolicy) {
        val now = LocalDateTime.now()
        val nextRun = now.toLocalDate().plusDays(1).atTime(UPDATE_HOUR, UPDATE_MINUTE)
        val delayMs = Duration.between(now, nextRun).toMillis().coerceAtLeast(MIN_DELAY_MS)

        val request = PeriodicWorkRequestBuilder<DailyWallpaperWorker>(REPEAT_HOURS, TimeUnit.HOURS)
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context.applicationContext)
            .enqueueUniquePeriodicWork(DAILY_WORK_NAME, policy, request)
    }

    /**
     * One-off update now (date or time zone changed, phone rebooted, app opened on a new day).
     * With [replan] = true the worker also re-creates the daily job.
     */
    fun runNow(context: Context, replan: Boolean = true) {
        val request = OneTimeWorkRequestBuilder<DailyWallpaperWorker>()
            .setInputData(workDataOf(KEY_REPLAN to replan))
            .build()
        WorkManager.getInstance(context.applicationContext)
            .enqueueUniqueWork(NOW_WORK_NAME, ExistingWorkPolicy.REPLACE, request)
    }

    fun cancelDaily(context: Context) {
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(DAILY_WORK_NAME)
    }

    fun cancel(context: Context) {
        val workManager = WorkManager.getInstance(context.applicationContext)
        workManager.cancelUniqueWork(DAILY_WORK_NAME)
        workManager.cancelUniqueWork(NOW_WORK_NAME)
    }
}
