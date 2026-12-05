// SPDX-License-Identifier: GPL-3.0-only
package io.github.yan000_git.elapseddots

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.util.Locale

private const val PRESETS_PER_ROW = 3
private const val MAX_HUE = 359.9f
private const val HEX_DIGITS = 6
private val HEX_ALPHA_OPAQUE: Int = 0xFF000000.toInt()
private const val RGB_MASK = 0xFFFFFF

// Which custom color is being edited.
private const val EDIT_BACKGROUND = 0
private const val EDIT_DOTS = 1
private const val EDIT_SHADOWS = 2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorsSheet(settings: AppSettings, onChange: (AppSettings) -> Unit, onDismiss: () -> Unit) {
    var editing by remember { mutableStateOf<Int?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(stringResource(R.string.colors_title), style = MaterialTheme.typography.titleLarge)

            ColorPresets.withIndex().chunked(PRESETS_PER_ROW).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { (index, preset) ->
                        PresetCard(
                            name = stringResource(preset.nameRes),
                            background = preset.background,
                            active = preset.active,
                            inactive = preset.inactive,
                            selected = !settings.customEnabled && index == settings.presetIndex,
                            onClick = {
                                // The chosen preset also becomes the starting point for custom colors.
                                onChange(
                                    settings.copy(
                                        presetIndex = index,
                                        customEnabled = false,
                                        customBackground = preset.background,
                                        customActive = preset.active,
                                        customInactive = preset.inactive
                                    )
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(PRESETS_PER_ROW - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }

            PresetCard(
                name = stringResource(R.string.colors_custom),
                background = settings.customBackground,
                active = settings.customActive,
                inactive = settings.customInactive,
                selected = settings.customEnabled,
                onClick = { onChange(settings.copy(customEnabled = true)) },
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ColorPickButton(
                    stringResource(R.string.color_background),
                    settings.customBackground,
                    Modifier.weight(1f)
                ) { editing = EDIT_BACKGROUND }
                ColorPickButton(
                    stringResource(R.string.color_dots),
                    settings.customActive,
                    Modifier.weight(1f)
                ) { editing = EDIT_DOTS }
                ColorPickButton(
                    stringResource(R.string.color_shadows),
                    settings.customInactive,
                    Modifier.weight(1f)
                ) { editing = EDIT_SHADOWS }
            }
        }
    }

    editing?.let { which ->
        val title = stringResource(
            when (which) {
                EDIT_BACKGROUND -> R.string.picker_title_background
                EDIT_DOTS -> R.string.picker_title_dots
                else -> R.string.picker_title_shadows
            }
        )
        val initial = when (which) {
            EDIT_BACKGROUND -> settings.customBackground
            EDIT_DOTS -> settings.customActive
            else -> settings.customInactive
        }
        ColorPickerDialog(
            title = title,
            initial = initial,
            onColorChange = { c ->
                onChange(
                    when (which) {
                        EDIT_BACKGROUND -> settings.copy(customEnabled = true, customBackground = c)
                        EDIT_DOTS -> settings.copy(customEnabled = true, customActive = c)
                        else -> settings.copy(customEnabled = true, customInactive = c)
                    }
                )
            },
            onDismiss = { editing = null }
        )
    }
}

@Composable
private fun PresetCard(
    name: String,
    background: Int,
    active: Int,
    inactive: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val borderColor =
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clip(shape)
                .background(Color(background))
                .border(if (selected) 3.dp else 1.dp, borderColor, shape),
            contentAlignment = Alignment.Center
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { Dot(active) }
                repeat(3) { Dot(inactive) }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(name, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun Dot(color: Int) {
    Box(
        Modifier
            .size(10.dp)
            .clip(CircleShape)
            .background(Color(color))
    )
}

@Composable
private fun ColorPickButton(label: String, color: Int, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(shape)
                .background(Color(color))
                .border(1.dp, MaterialTheme.colorScheme.outline, shape)
        )
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

/** "RRGGBB" for a color. Locale.ROOT keeps the digits and letters the same in every language. */
private fun toHex(color: Int): String = String.format(Locale.ROOT, "%06X", color and RGB_MASK)

/** Simple color picker: hue / saturation / brightness sliders plus a HEX field. */
@Composable
private fun ColorPickerDialog(
    title: String,
    initial: Int,
    onColorChange: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val start = remember { FloatArray(3).also { android.graphics.Color.colorToHSV(initial, it) } }
    var hue by remember { mutableFloatStateOf(start[0]) }
    var saturation by remember { mutableFloatStateOf(start[1]) }
    var value by remember { mutableFloatStateOf(start[2]) }
    var hex by remember { mutableStateOf(toHex(initial)) }

    val current = android.graphics.Color.HSVToColor(
        floatArrayOf(hue.coerceIn(0f, MAX_HUE), saturation, value)
    )

    fun push() {
        val c = android.graphics.Color.HSVToColor(
            floatArrayOf(hue.coerceIn(0f, MAX_HUE), saturation, value)
        )
        hex = toHex(c)
        onColorChange(c)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(current))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                )
                Text(stringResource(R.string.picker_hue), style = MaterialTheme.typography.labelMedium)
                Slider(value = hue, onValueChange = { hue = it; push() }, valueRange = 0f..359f)
                Text(stringResource(R.string.picker_saturation), style = MaterialTheme.typography.labelMedium)
                Slider(value = saturation, onValueChange = { saturation = it; push() }, valueRange = 0f..1f)
                Text(stringResource(R.string.picker_brightness), style = MaterialTheme.typography.labelMedium)
                Slider(value = value, onValueChange = { value = it; push() }, valueRange = 0f..1f)
                OutlinedTextField(
                    value = hex,
                    onValueChange = { text ->
                        val clean = text.uppercase(Locale.ROOT)
                            .filter { it in "0123456789ABCDEF" }
                            .take(HEX_DIGITS)
                        hex = clean
                        if (clean.length == HEX_DIGITS) {
                            val c = HEX_ALPHA_OPAQUE or clean.toInt(16)
                            val hsv = FloatArray(3)
                            android.graphics.Color.colorToHSV(c, hsv)
                            hue = hsv[0]
                            saturation = hsv[1]
                            value = hsv[2]
                            onColorChange(c)
                        }
                    },
                    prefix = { Text("#") },
                    label = { Text(stringResource(R.string.picker_hex)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.dialog_done)) }
        }
    )
}
