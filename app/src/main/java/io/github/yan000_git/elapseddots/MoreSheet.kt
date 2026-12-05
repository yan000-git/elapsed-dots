// SPDX-License-Identifier: GPL-3.0-only
package io.github.yan000_git.elapseddots

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Slider values this close to the center snap to exactly 0. */
private const val CENTER_SNAP_PERCENT = 2
private const val MAX_SIZE_DIGITS = 4

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreSheet(
    settings: AppSettings,
    onChange: (AppSettings) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val autoSizeText = remember {
        val (w, h) = WallpaperGenerator.targetSize(context, AppSettings(autoSize = true))
        "$w × $h"
    }
    var widthText by remember(settings.manualWidth) { mutableStateOf(settings.manualWidth.toString()) }
    var heightText by remember(settings.manualHeight) { mutableStateOf(settings.manualHeight.toString()) }

    val info = PeriodInfo.calculate(settings.startDate)
    val fullRows = info.totalDays / settings.columns
    val rest = info.totalDays % settings.columns
    val layoutText =
        if (rest == 0) "${settings.columns} × $fullRows" else "${settings.columns} × $fullRows + $rest"
    val square = sqrt(info.totalDays.toDouble()).toInt().coerceIn(MIN_COLUMNS, MAX_COLUMNS)

    val offset = settings.horizontalOffsetPercent.roundToInt()
    val offsetLabel = when {
        offset == 0 -> stringResource(R.string.horizontal_offset_center)
        offset < 0 -> stringResource(R.string.horizontal_offset_left, -offset)
        else -> stringResource(R.string.horizontal_offset_right, offset)
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(stringResource(R.string.more_title), style = MaterialTheme.typography.titleLarge)

            SwitchRow(
                title = stringResource(R.string.auto_update_title),
                subtitle = stringResource(R.string.auto_update_hint),
                checked = settings.autoUpdate,
                onCheckedChange = { onChange(settings.copy(autoUpdate = it)) }
            )

            // Top offset
            Column {
                Text(
                    stringResource(R.string.top_offset_title, settings.topOffsetPercent.roundToInt()),
                    style = MaterialTheme.typography.titleMedium
                )
                Hint(stringResource(R.string.top_offset_hint))
                Slider(
                    value = settings.topOffsetPercent,
                    onValueChange = { onChange(settings.copy(topOffsetPercent = it)) },
                    valueRange = MIN_TOP_OFFSET_PERCENT..MAX_TOP_OFFSET_PERCENT
                )
            }

            // Horizontal position: left (-100) .. center (0) .. right (+100)
            Column {
                Text(
                    stringResource(R.string.horizontal_offset_title, offsetLabel),
                    style = MaterialTheme.typography.titleMedium
                )
                Hint(stringResource(R.string.horizontal_offset_hint))
                Slider(
                    value = settings.horizontalOffsetPercent,
                    onValueChange = { raw ->
                        val v = raw.roundToInt()
                        val snapped = if (abs(v) <= CENTER_SNAP_PERCENT) 0f else v.toFloat()
                        onChange(settings.copy(horizontalOffsetPercent = snapped))
                    },
                    valueRange = -MAX_HORIZONTAL_OFFSET_PERCENT..MAX_HORIZONTAL_OFFSET_PERCENT
                )
            }

            // Dots per row
            Column {
                Text(
                    stringResource(R.string.columns_title, settings.columns),
                    style = MaterialTheme.typography.titleMedium
                )
                Hint(stringResource(R.string.columns_layout, layoutText))
                Slider(
                    value = settings.columns.toFloat(),
                    onValueChange = { onChange(settings.copy(columns = it.roundToInt())) },
                    valueRange = MIN_COLUMNS.toFloat()..MAX_COLUMNS.toFloat(),
                    steps = MAX_COLUMNS - MIN_COLUMNS - 1
                )
                TextButton(onClick = { onChange(settings.copy(columns = square)) }) {
                    Text(stringResource(R.string.columns_square, square))
                }
            }

            // Caption
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.caption_title), style = MaterialTheme.typography.titleMedium)
                Text(info.label(settings), style = MaterialTheme.typography.headlineSmall)
                SwitchRow(
                    title = stringResource(R.string.caption_days_title),
                    subtitle = stringResource(R.string.caption_days_hint, info.daysLeft, info.passedDays),
                    checked = settings.daysShowPassed,
                    onCheckedChange = { onChange(settings.copy(daysShowPassed = it)) }
                )
                SwitchRow(
                    title = stringResource(R.string.caption_percent_title),
                    subtitle = stringResource(
                        R.string.caption_percent_hint, info.leftPercent, info.passedPercent
                    ),
                    checked = settings.percentShowPassed,
                    onCheckedChange = { onChange(settings.copy(percentShowPassed = it)) }
                )
                SwitchRow(
                    title = stringResource(R.string.caption_word_title),
                    subtitle = stringResource(R.string.caption_word_hint),
                    checked = settings.wordPassed,
                    onCheckedChange = { onChange(settings.copy(wordPassed = it)) }
                )
            }

            // Wallpaper size
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.size_title), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = settings.autoSize,
                        onClick = { onChange(settings.copy(autoSize = true)) },
                        label = { Text(stringResource(R.string.size_auto)) }
                    )
                    FilterChip(
                        selected = !settings.autoSize,
                        onClick = { onChange(settings.copy(autoSize = false)) },
                        label = { Text(stringResource(R.string.size_manual)) }
                    )
                }
                if (settings.autoSize) {
                    Hint(stringResource(R.string.size_auto_hint, autoSizeText))
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SizeField(
                            label = stringResource(R.string.size_width),
                            text = widthText,
                            onTextChange = { raw ->
                                val digits = raw.filter { it.isDigit() }.take(MAX_SIZE_DIGITS)
                                widthText = digits
                                digits.toIntOrNull()?.takeIf { it in MIN_SIZE_PX..MAX_SIZE_PX }
                                    ?.let { onChange(settings.copy(manualWidth = it)) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        SizeField(
                            label = stringResource(R.string.size_height),
                            text = heightText,
                            onTextChange = { raw ->
                                val digits = raw.filter { it.isDigit() }.take(MAX_SIZE_DIGITS)
                                heightText = digits
                                digits.toIntOrNull()?.takeIf { it in MIN_SIZE_PX..MAX_SIZE_PX }
                                    ?.let { onChange(settings.copy(manualHeight = it)) }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Hint(stringResource(R.string.size_manual_hint, MIN_SIZE_PX, MAX_SIZE_PX))
                }
            }

            OutlinedButton(onClick = onReset, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.reset_settings))
            }
        }
    }
}

@Composable
private fun Hint(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun SizeField(
    label: String,
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = text,
        onValueChange = onTextChange,
        label = { Text(label) },
        singleLine = true,
        isError = text.toIntOrNull()?.let { it !in MIN_SIZE_PX..MAX_SIZE_PX } ?: true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier
    )
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Hint(subtitle)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
