package com.gunlukgelisim.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gunlukgelisim.app.data.DateUtils
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun WorkHoursDialog(
    title: String,
    initialHours: Float,
    goalHours: Float,
    onDismiss: () -> Unit,
    onConfirm: (Float) -> Unit
) {
    val clampedInitialHours = initialHours.coerceIn(0f, 24f)
    var sliderValue by remember(initialHours) {
        mutableFloatStateOf(clampedInitialHours.coerceIn(0f, 16f))
    }
    var textValue by remember(initialHours) {
        mutableStateOf(
            if (clampedInitialHours > 0f) DateUtils.formatHoursTr(clampedInitialHours) else ""
        )
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            WorkHoursFormBody(
                sliderValue = sliderValue,
                textValue = textValue,
                errorText = errorText,
                goalHours = goalHours,
                onSliderChange = { stepped ->
                    sliderValue = stepped
                    textValue = DateUtils.formatHoursTr(stepped)
                    errorText = null
                },
                onPresetSelect = { preset ->
                    sliderValue = preset
                    textValue = DateUtils.formatHoursTr(preset)
                    errorText = null
                },
                onTextChange = { input ->
                    textValue = input
                    if (input.isBlank()) {
                        sliderValue = 0f
                        errorText = null
                    } else {
                        val parsed = DateUtils.parseHoursInput(input)
                        if (parsed != null && parsed <= 16f) {
                            sliderValue = parsed
                            errorText = null
                        } else if (parsed != null && parsed <= 24f) {
                            sliderValue = 16f
                            errorText = null
                        } else {
                            errorText = "0 ile 24 arasında bir saat girin (ör. 7,5)"
                        }
                    }
                }
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalHours = if (textValue.isBlank()) {
                        sliderValue
                    } else {
                        DateUtils.parseHoursInput(textValue)
                    }
                    if (finalHours == null) {
                        errorText = "Geçerli bir saat değeri girin"
                    } else {
                        onConfirm(finalHours)
                    }
                }
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}

@Composable
internal fun WorkHoursDialogContent(
    title: String,
    initialHours: Float,
    goalHours: Float,
    onDismiss: () -> Unit,
    onConfirm: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val clampedInitialHours = initialHours.coerceIn(0f, 24f)
    var sliderValue by remember(initialHours) {
        mutableFloatStateOf(clampedInitialHours.coerceIn(0f, 16f))
    }
    var textValue by remember(initialHours) {
        mutableStateOf(
            if (clampedInitialHours > 0f) DateUtils.formatHoursTr(clampedInitialHours) else ""
        )
    }
    var errorText by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AlertDialogDefaults.shape,
        color = AlertDialogDefaults.containerColor,
        tonalElevation = AlertDialogDefaults.TonalElevation
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = AlertDialogDefaults.titleContentColor
            )

            WorkHoursFormBody(
                sliderValue = sliderValue,
                textValue = textValue,
                errorText = errorText,
                goalHours = goalHours,
                onSliderChange = { stepped ->
                    sliderValue = stepped
                    textValue = DateUtils.formatHoursTr(stepped)
                    errorText = null
                },
                onPresetSelect = { preset ->
                    sliderValue = preset
                    textValue = DateUtils.formatHoursTr(preset)
                    errorText = null
                },
                onTextChange = { input ->
                    textValue = input
                    if (input.isBlank()) {
                        sliderValue = 0f
                        errorText = null
                    } else {
                        val parsed = DateUtils.parseHoursInput(input)
                        if (parsed != null && parsed <= 16f) {
                            sliderValue = parsed
                            errorText = null
                        } else if (parsed != null && parsed <= 24f) {
                            sliderValue = 16f
                            errorText = null
                        } else {
                            errorText = "0 ile 24 arasında bir saat girin (ör. 7,5)"
                        }
                    }
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("İptal")
                }
                Button(
                    onClick = {
                        val finalHours = if (textValue.isBlank()) {
                            sliderValue
                        } else {
                            DateUtils.parseHoursInput(textValue)
                        }
                        if (finalHours == null) {
                            errorText = "Geçerli bir saat değeri girin"
                        } else {
                            onConfirm(finalHours)
                        }
                    }
                ) {
                    Text("Kaydet")
                }
            }
        }
    }
}

@Composable
private fun WorkHoursFormBody(
    sliderValue: Float,
    textValue: String,
    errorText: String?,
    goalHours: Float,
    onSliderChange: (Float) -> Unit,
    onPresetSelect: (Float) -> Unit,
    onTextChange: (String) -> Unit
) {
    val displayHours = if (textValue.isBlank()) {
        sliderValue
    } else {
        DateUtils.parseHoursInput(textValue) ?: sliderValue
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "${DateUtils.formatHoursTr(displayHours)} saat",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Hedef: ${DateUtils.formatHoursTr(goalHours)} sa",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // 0..16 saat, 0,5 saatlik adımlar (32 aralık -> 31 ara adım)
        Slider(
            value = sliderValue,
            onValueChange = { raw ->
                val stepped = (raw * 2f).roundToInt() / 2f
                onSliderChange(stepped)
            },
            valueRange = 0f..16f,
            steps = 31,
            colors = SliderDefaults.colors(
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(4f, 6f, 8f, 10f).forEach { preset ->
                FilterChip(
                    selected = abs(displayHours - preset) < 0.05f,
                    onClick = { onPresetSelect(preset) },
                    label = { Text("${preset.toInt()} sa") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        OutlinedTextField(
            value = textValue,
            onValueChange = onTextChange,
            label = { Text("Çalışma süresi (saat)") },
            placeholder = { Text("Örn: 7,5") },
            singleLine = true,
            isError = errorText != null,
            supportingText = errorText?.let { msg -> { Text(msg) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
