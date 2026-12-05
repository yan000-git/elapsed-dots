// SPDX-License-Identifier: GPL-3.0-only
package io.github.yan000_git.elapseddots

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.sqrt

/** Draws the dot-grid wallpaper. Used both for the live preview and for the real wallpaper. */
object WallpaperGenerator {

    /** Upper bound for the wallpaper size, protects against out-of-memory errors (≈ 3464 × 3464). */
    private const val MAX_PIXELS = 12_000_000L

    // ---- Layout, as fractions of the wallpaper width/height ----
    private const val GRID_WIDTH_FRACTION = 0.68f        // grid width / wallpaper width
    private const val DOT_RADIUS_FRACTION = 0.27f        // dot radius / distance between dot centers
    private const val BOTTOM_MARGIN_FRACTION = 0.06f     // free space under the caption / height
    private const val EDGE_MARGIN_FRACTION = 0.04f       // minimal gap to the screen edge / width
    private const val CAPTION_SIZE_FRACTION = 0.03f      // caption text size / width
    private const val CAPTION_GAP_FACTOR = 1.8f          // grid-to-caption gap, in caption text heights
    private const val MIN_PITCH_PX = 2f                  // never let the grid collapse completely

    // ---- Fake lock screen clock, shown only in the in-app preview ----
    private const val CLOCK_DATE_SIZE_FRACTION = 0.045f
    private const val CLOCK_DATE_BASELINE_FRACTION = 0.085f
    private const val CLOCK_TIME_SIZE_FRACTION = 0.24f
    private const val CLOCK_TIME_BASELINE_FRACTION = 0.185f
    private const val CLOCK_ALPHA = 230
    private const val CLOCK_TIME_TEXT = "9:41"

    // Created once instead of on every frame.
    private val fontMedium: Typeface by lazy { Typeface.create("sans-serif-medium", Typeface.NORMAL) }
    private val fontRegular: Typeface by lazy { Typeface.create("sans-serif", Typeface.NORMAL) }
    private val fontLight: Typeface by lazy { Typeface.create("sans-serif-light", Typeface.NORMAL) }
    private val clockDateFormatter: DateTimeFormatter by lazy {
        DateTimeFormatter.ofPattern("EEE MMM d", Locale.ENGLISH)
    }

    /** Draws the wallpaper into a new Bitmap. The caller must call bitmap.recycle(). */
    fun render(
        width: Int,
        height: Int,
        settings: AppSettings,
        info: PeriodInfo,
        showClockGuide: Boolean = false
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.setHasAlpha(false)
        draw(Canvas(bitmap), width.toFloat(), height.toFloat(), settings, info, showClockGuide)
        return bitmap
    }

    /**
     * Draws onto any Canvas. The in-app preview draws straight to the screen (no Bitmap in
     * memory); the real wallpaper goes through [render].
     */
    fun draw(
        canvas: Canvas,
        w: Float,
        h: Float,
        settings: AppSettings,
        info: PeriodInfo,
        showClockGuide: Boolean = false
    ) {
        val palette = settings.palette
        canvas.drawColor(palette.background)

        val cols = settings.columns.coerceIn(MIN_COLUMNS, MAX_COLUMNS)
        val rows = (info.totalDays + cols - 1) / cols

        val top = h * settings.topOffsetPercent / 100f
        val bottomMargin = h * BOTTOM_MARGIN_FRACTION
        val captionSize = w * CAPTION_SIZE_FRACTION
        val captionGap = captionSize * CAPTION_GAP_FACTOR

        // Distance between dot centers: limited by the width and by the free height.
        val pitchByWidth = w * GRID_WIDTH_FRACTION / cols
        val availableHeight = h - top - bottomMargin - captionGap - captionSize
        val pitch = minOf(pitchByWidth, availableHeight / rows).coerceAtLeast(MIN_PITCH_PX)
        val gridWidth = pitch * cols
        val radius = pitch * DOT_RADIUS_FRACTION

        // Horizontal position: 0 = centered, -100 = left edge, +100 = right edge.
        val centeredLeft = (w - gridWidth) / 2f
        val maxShift = (centeredLeft - w * EDGE_MARGIN_FRACTION).coerceAtLeast(0f)
        val left = centeredLeft + maxShift * (settings.horizontalOffsetPercent / 100f)

        drawDots(canvas, settings, info, cols, left, top, pitch, radius)

        val captionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.text
            textSize = captionSize
            textAlign = Paint.Align.CENTER
            typeface = fontMedium
        }
        canvas.drawText(
            info.label(settings),
            left + gridWidth / 2f,
            top + rows * pitch + captionGap,
            captionPaint
        )

        if (showClockGuide) drawClockGuide(canvas, w, h, palette.active)
    }

    /** Two batched draw calls (elapsed / upcoming dots) instead of one call per dot. */
    private fun drawDots(
        canvas: Canvas,
        settings: AppSettings,
        info: PeriodInfo,
        cols: Int,
        left: Float,
        top: Float,
        pitch: Float,
        radius: Float
    ) {
        val palette = settings.palette
        val passed = info.passedDays.coerceIn(0, info.totalDays)
        val activePoints = FloatArray(passed * 2)
        val inactivePoints = FloatArray((info.totalDays - passed) * 2)

        for (i in 0 until info.totalDays) {
            val x = left + pitch * ((i % cols) + 0.5f)
            val y = top + pitch * ((i / cols) + 0.5f)
            if (i < passed) {
                activePoints[i * 2] = x
                activePoints[i * 2 + 1] = y
            } else {
                val j = i - passed
                inactivePoints[j * 2] = x
                inactivePoints[j * 2 + 1] = y
            }
        }

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND      // a round-capped point is a circle
            strokeWidth = radius * 2f
        }
        if (inactivePoints.isNotEmpty()) {
            dotPaint.color = palette.inactive
            canvas.drawPoints(inactivePoints, dotPaint)
        }
        if (activePoints.isNotEmpty()) {
            dotPaint.color = palette.active
            canvas.drawPoints(activePoints, dotPaint)
        }
    }

    /** Preview only: imitates the lock screen clock so the top offset can be tuned by eye. */
    private fun drawClockGuide(canvas: Canvas, w: Float, h: Float, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            alpha = CLOCK_ALPHA
            textAlign = Paint.Align.CENTER
        }
        paint.typeface = fontRegular
        paint.textSize = w * CLOCK_DATE_SIZE_FRACTION
        canvas.drawText(
            LocalDate.now().format(clockDateFormatter),
            w / 2f,
            h * CLOCK_DATE_BASELINE_FRACTION,
            paint
        )
        paint.typeface = fontLight
        paint.textSize = w * CLOCK_TIME_SIZE_FRACTION
        canvas.drawText(CLOCK_TIME_TEXT, w / 2f, h * CLOCK_TIME_BASELINE_FRACTION, paint)
    }

    /** Wallpaper size in pixels: the real screen resolution, or the manual values. */
    @Suppress("DEPRECATION")
    fun targetSize(context: Context, settings: AppSettings): Pair<Int, Int> {
        if (!settings.autoSize) return capPixels(settings.manualWidth, settings.manualHeight)

        val wm = context.applicationContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val (w, h) = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = wm.maximumWindowMetrics.bounds
            bounds.width() to bounds.height()
        } else {
            val metrics = DisplayMetrics()
            wm.defaultDisplay.getRealMetrics(metrics)
            metrics.widthPixels to metrics.heightPixels
        }
        return capPixels(minOf(w, h), maxOf(w, h))
    }

    /** Scales an oversized size down proportionally to [MAX_PIXELS]. */
    private fun capPixels(w: Int, h: Int): Pair<Int, Int> {
        val pixels = w.toLong() * h
        if (pixels <= MAX_PIXELS) return w to h
        val k = sqrt(MAX_PIXELS.toDouble() / pixels)
        return (w * k).toInt().coerceAtLeast(MIN_SIZE_PX) to (h * k).toInt().coerceAtLeast(MIN_SIZE_PX)
    }
}
