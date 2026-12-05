// SPDX-License-Identifier: GPL-3.0-only
package io.github.yan000_git.elapseddots

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Settings are written to disk this long after the last change, not on every slider tick. */
private const val SAVE_DEBOUNCE_MS = 400L
private const val MILLIS_IN_DAY = 86_400_000L
private val PREVIEW_CORNER = 28.dp
private const val PREVIEW_BORDER_ALPHA = 0.4f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val context = LocalContext.current
    val store = remember { SettingsStore(context) }
    val initialSettings = remember { store.load() }
    var settings by remember { mutableStateOf(initialSettings) }
    var showDate by remember { mutableStateOf(false) }
    var showColors by remember { mutableStateOf(false) }
    var showMore by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val rangeFormat = remember { DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH) }

    // Debounced saving of the settings.
    LaunchedEffect(settings) {
        if (settings !== initialSettings) {
            delay(SAVE_DEBOUNCE_MS)
            store.save(settings)
        }
    }
    // Nothing is lost when the screen closes before the debounce has elapsed.
    val latestSettings by rememberUpdatedState(settings)
    DisposableEffect(Unit) {
        onDispose { if (latestSettings !== initialSettings) store.save(latestSettings) }
    }

    // After the first frame, off the main thread: make sure the daily job exists and catch up
    // if the app was not able to update the wallpaper (for example after a force stop).
    LaunchedEffect(Unit) {
        withContext(Dispatchers.Default) {
            if (initialSettings.autoUpdate) {
                WallpaperScheduler.ensureDaily(context)
                val last = store.lastAppliedDay
                if (last != SettingsStore.NEVER_APPLIED && last != LocalDate.now().toEpochDay()) {
                    WallpaperScheduler.runNow(context, replan = false)
                }
            }
        }
    }

    fun update(new: AppSettings) {
        val autoChanged = new.autoUpdate != settings.autoUpdate
        settings = new
        if (autoChanged) scope.launch(Dispatchers.Default) { WallpaperScheduler.sync(context, new) }
    }

    val info = PeriodInfo.calculate(settings.startDate)
    val targetSize = remember(settings.autoSize, settings.manualWidth, settings.manualHeight) {
        WallpaperGenerator.targetSize(context, settings)
    }
    val endDate = settings.startDate.plusYears(1).minusDays(1)

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            WallpaperPreview(
                settings = settings,
                info = info,
                targetW = targetSize.first,
                targetH = targetSize.second,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(24.dp)
            )
            Text(
                text = stringResource(
                    R.string.period_range,
                    settings.startDate.format(rangeFormat),
                    endDate.format(rangeFormat),
                    info.totalDays
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            BottomBar(
                palette = settings.palette,
                busy = busy,
                onDate = { showDate = true },
                onColors = { showColors = true },
                onMore = { showMore = true },
                onApply = {
                    if (!busy) {
                        busy = true
                        val snapshot = settings
                        scope.launch {
                            val ok = withContext(Dispatchers.Default) {
                                store.save(snapshot)
                                WallpaperApplier.apply(context, snapshot).also { applied ->
                                    if (applied) WallpaperScheduler.sync(context, snapshot)
                                }
                            }
                            busy = false
                            snackbar.showSnackbar(
                                context.getString(
                                    if (ok) R.string.msg_wallpaper_set else R.string.msg_wallpaper_failed
                                )
                            )
                        }
                    }
                }
            )
        }
    }

    if (showDate) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = settings.startEpochDay * MILLIS_IN_DAY,
            yearRange = START_YEAR_RANGE
        )
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { ms ->
                        update(settings.copy(startEpochDay = Math.floorDiv(ms, MILLIS_IN_DAY)))
                    }
                    showDate = false
                }) { Text(stringResource(R.string.dialog_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { showDate = false }) {
                    Text(stringResource(R.string.dialog_cancel))
                }
            }
        ) {
            DatePicker(state = state)
        }
    }

    if (showColors) {
        ColorsSheet(
            settings = settings,
            onChange = { update(it) },
            onDismiss = { showColors = false }
        )
    }

    if (showMore) {
        MoreSheet(
            settings = settings,
            onChange = { update(it) },
            onReset = {
                store.clear()
                val defaults = AppSettings()
                settings = defaults
                scope.launch(Dispatchers.Default) { WallpaperScheduler.sync(context, defaults) }
            },
            onDismiss = { showMore = false }
        )
    }
}

/** Live preview: drawn by the same function as the real wallpaper, straight onto the screen. */
@Composable
private fun WallpaperPreview(
    settings: AppSettings,
    info: PeriodInfo,
    targetW: Int,
    targetH: Int,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier, contentAlignment = Alignment.Center) {
        val ratio = targetW.toFloat() / targetH.toFloat()
        val boxW = minOf(maxWidth, maxHeight * ratio)
        val boxH = boxW / ratio
        val shape = RoundedCornerShape(PREVIEW_CORNER)

        Canvas(
            modifier = Modifier
                .size(boxW, boxH)
                .clip(shape)
                .border(1.dp, Color.Gray.copy(alpha = PREVIEW_BORDER_ALPHA), shape)
        ) {
            drawIntoCanvas { c ->
                WallpaperGenerator.draw(
                    c.nativeCanvas, size.width, size.height, settings, info, showClockGuide = true
                )
            }
        }
    }
}

@Composable
private fun BottomBar(
    palette: Palette,
    busy: Boolean,
    onDate: () -> Unit,
    onColors: () -> Unit,
    onMore: () -> Unit,
    onApply: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        tonalElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            BarItem(stringResource(R.string.bar_date), onDate) {
                Icon(painterResource(R.drawable.ic_calendar), contentDescription = null)
            }
            BarItem(stringResource(R.string.bar_colors), onColors) {
                ColorSwatch(palette)
            }
            BarItem(stringResource(R.string.bar_more), onMore) {
                Icon(painterResource(R.drawable.ic_more), contentDescription = null)
            }
            BarItem(stringResource(R.string.bar_set), onApply, enabled = !busy) {
                Icon(
                    painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun RowScope.BarItem(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    icon: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(20.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(28.dp), contentAlignment = Alignment.Center) { icon() }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

/** Small round swatch showing the current color scheme. */
@Composable
private fun ColorSwatch(palette: Palette) {
    val outline = MaterialTheme.colorScheme.outline
    Canvas(Modifier.size(26.dp)) {
        drawCircle(Color(palette.background))
        drawCircle(outline, style = Stroke(width = 1.5.dp.toPx()))
        val r = size.minDimension * 0.14f
        drawCircle(Color(palette.active), radius = r, center = Offset(size.width * 0.35f, size.height * 0.5f))
        drawCircle(Color(palette.inactive), radius = r, center = Offset(size.width * 0.65f, size.height * 0.5f))
    }
}
