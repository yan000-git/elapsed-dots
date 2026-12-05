// SPDX-License-Identifier: GPL-3.0-only
package io.github.yan000_git.elapseddots

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Day counting. The period runs from the start date to the same date one year later
 * (365 days, or 366 if it contains 29 February). The current day counts as elapsed.
 */
data class PeriodInfo(val totalDays: Int, val passedDays: Int) {

    val daysLeft: Int get() = totalDays - passedDays

    /** Rounded down, so 100% is shown only when the whole period is over. */
    val passedPercent: Int get() = passedDays * 100 / totalDays
    val leftPercent: Int get() = 100 - passedPercent

    /**
     * Caption under the grid, e.g. "277d left • 76%". Three independent options:
     * the number (days left or elapsed), the word (left or passed) and the percent.
     */
    fun label(settings: AppSettings): String {
        val days = if (settings.daysShowPassed) passedDays else daysLeft
        val percent = if (settings.percentShowPassed) passedPercent else leftPercent
        val word = if (settings.wordPassed) WORD_PASSED else WORD_LEFT
        return "${days}d $word • ${percent}%"
    }

    companion object {
        private const val WORD_LEFT = "left"
        private const val WORD_PASSED = "passed"

        fun calculate(start: LocalDate, today: LocalDate = LocalDate.now()): PeriodInfo {
            val total = ChronoUnit.DAYS.between(start, start.plusYears(1)).toInt()
            val passed = (ChronoUnit.DAYS.between(start, today) + 1).toInt().coerceIn(0, total)
            return PeriodInfo(total, passed)
        }
    }
}
