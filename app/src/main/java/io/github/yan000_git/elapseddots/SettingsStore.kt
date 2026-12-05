// SPDX-License-Identifier: GPL-3.0-only
package io.github.yan000_git.elapseddots

import android.content.Context

/** Persists [AppSettings] in SharedPreferences (small, fast, no extra libraries). */
class SettingsStore(context: Context) {

    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): AppSettings {
        val d = AppSettings()
        return AppSettings(
            startEpochDay = prefs.getLong(KEY_START_DAY, d.startEpochDay)
                .coerceIn(MIN_START_EPOCH_DAY, MAX_START_EPOCH_DAY),
            presetIndex = prefs.getInt(KEY_PRESET, d.presetIndex).coerceIn(0, ColorPresets.lastIndex),
            customEnabled = prefs.getBoolean(KEY_CUSTOM_ENABLED, d.customEnabled),
            customBackground = prefs.getInt(KEY_CUSTOM_BG, d.customBackground),
            customActive = prefs.getInt(KEY_CUSTOM_ACTIVE, d.customActive),
            customInactive = prefs.getInt(KEY_CUSTOM_INACTIVE, d.customInactive),
            autoUpdate = prefs.getBoolean(KEY_AUTO_UPDATE, d.autoUpdate),
            topOffsetPercent = prefs.getFloat(KEY_TOP_OFFSET, d.topOffsetPercent)
                .coerceIn(MIN_TOP_OFFSET_PERCENT, MAX_TOP_OFFSET_PERCENT),
            horizontalOffsetPercent = prefs.getFloat(KEY_HORIZONTAL_OFFSET, d.horizontalOffsetPercent)
                .coerceIn(-MAX_HORIZONTAL_OFFSET_PERCENT, MAX_HORIZONTAL_OFFSET_PERCENT),
            columns = prefs.getInt(KEY_COLUMNS, d.columns).coerceIn(MIN_COLUMNS, MAX_COLUMNS),
            daysShowPassed = prefs.getBoolean(KEY_DAYS_PASSED, d.daysShowPassed),
            percentShowPassed = prefs.getBoolean(KEY_PERCENT_PASSED, d.percentShowPassed),
            wordPassed = prefs.getBoolean(KEY_WORD_PASSED, d.wordPassed),
            autoSize = prefs.getBoolean(KEY_AUTO_SIZE, d.autoSize),
            manualWidth = prefs.getInt(KEY_MANUAL_WIDTH, d.manualWidth).coerceIn(MIN_SIZE_PX, MAX_SIZE_PX),
            manualHeight = prefs.getInt(KEY_MANUAL_HEIGHT, d.manualHeight).coerceIn(MIN_SIZE_PX, MAX_SIZE_PX)
        )
    }

    fun save(s: AppSettings) {
        prefs.edit()
            .putLong(KEY_START_DAY, s.startEpochDay)
            .putInt(KEY_PRESET, s.presetIndex)
            .putBoolean(KEY_CUSTOM_ENABLED, s.customEnabled)
            .putInt(KEY_CUSTOM_BG, s.customBackground)
            .putInt(KEY_CUSTOM_ACTIVE, s.customActive)
            .putInt(KEY_CUSTOM_INACTIVE, s.customInactive)
            .putBoolean(KEY_AUTO_UPDATE, s.autoUpdate)
            .putFloat(KEY_TOP_OFFSET, s.topOffsetPercent)
            .putFloat(KEY_HORIZONTAL_OFFSET, s.horizontalOffsetPercent)
            .putInt(KEY_COLUMNS, s.columns)
            .putBoolean(KEY_DAYS_PASSED, s.daysShowPassed)
            .putBoolean(KEY_PERCENT_PASSED, s.percentShowPassed)
            .putBoolean(KEY_WORD_PASSED, s.wordPassed)
            .putBoolean(KEY_AUTO_SIZE, s.autoSize)
            .putInt(KEY_MANUAL_WIDTH, s.manualWidth)
            .putInt(KEY_MANUAL_HEIGHT, s.manualHeight)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    /** The day (epoch day) the wallpaper was last set successfully, or [NEVER_APPLIED]. */
    var lastAppliedDay: Long
        get() = prefs.getLong(KEY_LAST_APPLIED_DAY, NEVER_APPLIED)
        set(value) {
            prefs.edit().putLong(KEY_LAST_APPLIED_DAY, value).apply()
        }

    companion object {
        const val NEVER_APPLIED = -1L

        private const val PREFS_NAME = "elapsed_dots_prefs"
        private const val KEY_START_DAY = "start_epoch_day"
        private const val KEY_PRESET = "preset_index"
        private const val KEY_CUSTOM_ENABLED = "custom_enabled"
        private const val KEY_CUSTOM_BG = "custom_bg"
        private const val KEY_CUSTOM_ACTIVE = "custom_active"
        private const val KEY_CUSTOM_INACTIVE = "custom_inactive"
        private const val KEY_AUTO_UPDATE = "auto_update"
        private const val KEY_TOP_OFFSET = "top_offset"
        private const val KEY_HORIZONTAL_OFFSET = "horizontal_offset"
        private const val KEY_COLUMNS = "columns"
        private const val KEY_DAYS_PASSED = "days_passed"
        private const val KEY_PERCENT_PASSED = "percent_passed"
        private const val KEY_WORD_PASSED = "word_passed"
        private const val KEY_AUTO_SIZE = "auto_size"
        private const val KEY_MANUAL_WIDTH = "manual_width"
        private const val KEY_MANUAL_HEIGHT = "manual_height"
        private const val KEY_LAST_APPLIED_DAY = "last_applied_day"
    }
}
