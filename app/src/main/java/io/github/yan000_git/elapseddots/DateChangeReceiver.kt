// SPDX-License-Identifier: GPL-3.0-only
package io.github.yan000_git.elapseddots

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Reacts to a date change, a time zone change and a reboot. It does no file reading and no
 * drawing: it only queues a short WorkManager job, everything else runs in the background.
 */
class DateChangeReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_BOOT_COMPLETED -> WallpaperScheduler.runNow(context)
        }
    }
}
