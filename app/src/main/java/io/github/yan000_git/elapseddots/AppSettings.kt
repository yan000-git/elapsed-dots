// SPDX-License-Identifier: GPL-3.0-only
package io.github.yan000_git.elapseddots

import androidx.annotation.StringRes
import androidx.core.graphics.ColorUtils
import java.time.LocalDate

// ---- Limits and defaults shared by the UI, the settings store and the generator ----
const val MIN_SIZE_PX = 100
const val MAX_SIZE_PX = 5000
const val DEFAULT_WIDTH_PX = 1080
const val DEFAULT_HEIGHT_PX = 2400
const val MIN_COLUMNS = 7
const val MAX_COLUMNS = 30
const val DEFAULT_COLUMNS = 15
const val MIN_TOP_OFFSET_PERCENT = 10f
const val MAX_TOP_OFFSET_PERCENT = 45f
const val DEFAULT_TOP_OFFSET_PERCENT = 26f
const val MAX_HORIZONTAL_OFFSET_PERCENT = 100f

/** Years offered by the date picker. Saved dates are clamped to the same range. */
val START_YEAR_RANGE: IntRange = 2000..2100
val MIN_START_EPOCH_DAY: Long = LocalDate.of(START_YEAR_RANGE.first, 1, 1).toEpochDay()
val MAX_START_EPOCH_DAY: Long = LocalDate.of(START_YEAR_RANGE.last, 12, 31).toEpochDay()

/** Caption color of a custom palette: this share of the background is mixed into the dot color. */
private const val CAPTION_BLEND_RATIO = 0.5f

/** A ready-made color scheme: background, elapsed dots, upcoming dots ("shadows"), caption. */
data class ColorPreset(
    @param:StringRes val nameRes: Int,
    val background: Int,
    val active: Int,
    val inactive: Int,
    val text: Int
)

/** The colors the wallpaper is actually drawn with (from a preset or custom). */
data class Palette(
    val background: Int,
    val active: Int,
    val inactive: Int,
    val text: Int
)

val ColorPresets: List<ColorPreset> = listOf(
    ColorPreset(R.string.preset_classic, 0xFF000000.toInt(), 0xFFFFFFFF.toInt(), 0xFF2C2C2E.toInt(), 0xFF8E8E93.toInt()),
    ColorPreset(R.string.preset_paper, 0xFFF5F5F7.toInt(), 0xFF1C1C1E.toInt(), 0xFFD1D1D6.toInt(), 0xFF6E6E73.toInt()),
    ColorPreset(R.string.preset_ocean, 0xFF08121F.toInt(), 0xFF4FC3F7.toInt(), 0xFF1B2B44.toInt(), 0xFF7FA3BF.toInt()),
    ColorPreset(R.string.preset_sunset, 0xFF140B07.toInt(), 0xFFFF8A50.toInt(), 0xFF3A2418.toInt(), 0xFFB88B73.toInt()),
    ColorPreset(R.string.preset_mint, 0xFF07130E.toInt(), 0xFF6EE7B7.toInt(), 0xFF173026.toInt(), 0xFF7DB59E.toInt()),
    ColorPreset(R.string.preset_lavender, 0xFF100D1C.toInt(), 0xFFC4B5FD.toInt(), 0xFF2A2440.toInt(), 0xFF9A90C2.toInt())
)

data class AppSettings(
    val startEpochDay: Long = LocalDate.of(LocalDate.now().year, 1, 1).toEpochDay(),
    val presetIndex: Int = 0,
    /** true: custom colors are used; false: the selected preset. */
    val customEnabled: Boolean = false,
    val customBackground: Int = 0xFF000000.toInt(),
    val customActive: Int = 0xFFFFFFFF.toInt(),
    val customInactive: Int = 0xFF2C2C2E.toInt(),
    val autoUpdate: Boolean = true,
    /** Distance from the top to the grid, in percent of the wallpaper height. */
    val topOffsetPercent: Float = DEFAULT_TOP_OFFSET_PERCENT,
    /** Grid position: 0 = centered, -100 = leftmost, +100 = rightmost. */
    val horizontalOffsetPercent: Float = 0f,
    val columns: Int = DEFAULT_COLUMNS,
    /** Caption: false = days left, true = days elapsed. */
    val daysShowPassed: Boolean = false,
    /** Caption: false = percent left, true = percent elapsed. */
    val percentShowPassed: Boolean = false,
    /** Caption: false = the word "left", true = the word "passed". */
    val wordPassed: Boolean = false,
    val autoSize: Boolean = true,
    val manualWidth: Int = DEFAULT_WIDTH_PX,
    val manualHeight: Int = DEFAULT_HEIGHT_PX
) {
    val startDate: LocalDate get() = LocalDate.ofEpochDay(startEpochDay)

    val palette: Palette
        get() {
            if (!customEnabled) {
                val p = ColorPresets[presetIndex.coerceIn(0, ColorPresets.lastIndex)]
                return Palette(p.background, p.active, p.inactive, p.text)
            }
            val caption = ColorUtils.blendARGB(customActive, customBackground, CAPTION_BLEND_RATIO)
            return Palette(customBackground, customActive, customInactive, caption)
        }
}
