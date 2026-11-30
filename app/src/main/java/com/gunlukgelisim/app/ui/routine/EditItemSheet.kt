package com.gunlukgelisim.app.ui.routine

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gunlukgelisim.app.data.Category
import com.gunlukgelisim.app.data.CustomTaskStyle
import com.gunlukgelisim.app.data.DateUtils
import com.gunlukgelisim.app.data.RoutineItem
import com.gunlukgelisim.app.data.RoutineType
import com.gunlukgelisim.app.ui.theme.LocalIsDarkTheme
import java.time.DayOfWeek
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditItemSheet(
    initialItem: RoutineItem?,
    onDismiss: () -> Unit,
    onSave: (RoutineItem) -> Unit,
    onRequestDelete: ((RoutineItem) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        EditItemSheetContent(
            initialItem = initialItem,
            onSave = onSave,
            onRequestDelete = onRequestDelete
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun EditItemSheetContent(
    initialItem: RoutineItem?,
    onSave: (RoutineItem) -> Unit,
    onRequestDelete: ((RoutineItem) -> Unit)? = null,
    modifier: Modifier = Modifier,
    initialCategory: Category? = null
) {
    val isEditing = initialItem != null
    val isDark = LocalIsDarkTheme.current

    val itemKey = initialItem?.id ?: -1
    var title by rememberSaveable(itemKey) { mutableStateOf(initialItem?.title.orEmpty()) }
    var category by rememberSaveable(itemKey, initialCategory) {
        mutableStateOf(initialItem?.category ?: initialCategory ?: Category.GELISIM)
    }
    var customIcon by rememberSaveable(itemKey) {
        mutableStateOf(initialItem?.customIcon ?: CustomTaskStyle.DEFAULT_ICON_KEY)
    }
    var customColor by rememberSaveable(itemKey) {
        mutableStateOf(initialItem?.customColor ?: CustomTaskStyle.DEFAULT_COLOR_KEY)
    }
    var hour by rememberSaveable(itemKey) { mutableIntStateOf(initialItem?.hour ?: 9) }
    var minute by rememberSaveable(itemKey) { mutableIntStateOf(initialItem?.minute ?: 0) }
    var daysMask by rememberSaveable(itemKey) { mutableIntStateOf(initialItem?.daysMask ?: RoutineItem.ALL_DAYS_MASK) }
    var note by rememberSaveable(itemKey) { mutableStateOf(initialItem?.note.orEmpty()) }
    var type by rememberSaveable(itemKey) { mutableStateOf(initialItem?.type ?: RoutineType.NORMAL) }
    var titleError by remember { mutableStateOf(false) }
    var daysError by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val standardCategories = remember {
        Category.entries.filter { it != Category.KENDI }
    }
    val selectedCustomColor = CustomTaskStyle.colorFor(customColor, isDark)
    val selectedCustomIcon = CustomTaskStyle.iconFor(customIcon)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (isEditing) "Görevi düzenle" else "Yeni rutin görevi",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = title,
            onValueChange = {
                title = it
                titleError = false
            },
            label = { Text("Görev başlığı") },
            placeholder = { Text("Örn: Günde 2 litre su iç") },
            singleLine = true,
            isError = titleError,
            supportingText = if (titleError) {
                { Text("Lütfen bir görev başlığı girin") }
            } else {
                null
            },
            modifier = Modifier.fillMaxWidth()
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Kategori",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // En üstte "Kendi görevin" seçeneği
            val isCustomSelected = category == Category.KENDI
            val customAccent = if (isCustomSelected) selectedCustomColor else Category.KENDI.themedColor()
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { category = Category.KENDI },
                shape = RoundedCornerShape(14.dp),
                color = if (isCustomSelected) {
                    customAccent.copy(alpha = 0.14f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                border = BorderStroke(
                    width = if (isCustomSelected) 1.5.dp else 1.dp,
                    color = if (isCustomSelected) {
                        customAccent
                    } else {
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    }
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(customAccent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isCustomSelected) selectedCustomIcon else Category.KENDI.icon,
                            contentDescription = null,
                            tint = customAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = "Kendi görevin",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isCustomSelected) customAccent else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "İkon ve rengini kendin seç",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isCustomSelected) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(customAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Seçili",
                                tint = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                standardCategories.forEach { itemCategory ->
                    val selected = category == itemCategory
                    val catColor = itemCategory.themedColor()
                    FilterChip(
                        selected = selected,
                        onClick = { category = itemCategory },
                        label = { Text(itemCategory.displayName) },
                        leadingIcon = {
                            Icon(
                                imageVector = itemCategory.icon,
                                contentDescription = null,
                                tint = if (selected) catColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = catColor.copy(alpha = 0.16f),
                            selectedLabelColor = catColor
                        )
                    )
                }
            }
        }

        // Kendi görevim seçiliyse ikon ve renk seçici
        if (category == Category.KENDI) {
            CustomIconPickerSection(
                selectedKey = customIcon,
                accentColor = selectedCustomColor,
                onSelect = { customIcon = it }
            )

            CustomColorPickerSection(
                selectedKey = customColor,
                isDark = isDark,
                onSelect = { customColor = it }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Hatırlatma saati",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedCard(
                onClick = { showTimePicker = true },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = String.format(Locale.US, "%02d:%02d", hour, minute),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Değiştir",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Tekrar günleri",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        daysMask = RoutineItem.ALL_DAYS_MASK
                        daysError = false
                    }) {
                        Text("Her gün")
                    }
                    TextButton(onClick = {
                        daysMask = RoutineItem.WEEKDAYS_MASK
                        daysError = false
                    }) {
                        Text("Hafta içi")
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DayOfWeek.entries.forEach { day ->
                    val bit = RoutineItem.bitFor(day)
                    val selected = (daysMask and bit) != 0
                    FilterChip(
                        selected = selected,
                        onClick = {
                            daysMask = if (selected) daysMask and bit.inv() else daysMask or bit
                            daysError = false
                        },
                        label = { Text(DateUtils.turkishShortDayName(day)) }
                    )
                }
            }

            if (daysError) {
                Text(
                    text = "En az bir gün seçmelisiniz",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Görev tipi",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val types = listOf(
                RoutineType.NORMAL to "Standart görev",
                RoutineType.WORK_LOG to "Saat girişi"
            )
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                types.forEachIndexed { index, (routineType, label) ->
                    SegmentedButton(
                        selected = type == routineType,
                        onClick = { type = routineType },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = types.size)
                    ) {
                        Text(label)
                    }
                }
            }
        }

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Not (isteğe bağlı)") },
            placeholder = { Text("Kendine küçük bir hatırlatma ekle") },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (initialItem != null && onRequestDelete != null) {
                OutlinedButton(
                    onClick = { onRequestDelete(initialItem) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text("Sil")
                }
            }

            Button(
                onClick = {
                    val trimmedTitle = title.trim()
                    if (trimmedTitle.isEmpty()) {
                        titleError = true
                        return@Button
                    }
                    if (daysMask == 0) {
                        daysError = true
                        return@Button
                    }
                    val result = RoutineItem(
                        id = initialItem?.id ?: 0,
                        title = trimmedTitle,
                        category = category,
                        hour = hour,
                        minute = minute,
                        enabled = initialItem?.enabled ?: true,
                        daysMask = daysMask,
                        note = note.trim(),
                        type = type,
                        customIcon = if (category == Category.KENDI) customIcon else null,
                        customColor = if (category == Category.KENDI) customColor else null
                    )
                    onSave(result)
                },
                modifier = Modifier.weight(1.4f)
            ) {
                Text(if (isEditing) "Güncelle" else "Kaydet")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showTimePicker) {
        RoutineTimePickerDialog(
            initialHour = hour,
            initialMinute = minute,
            onDismiss = { showTimePicker = false },
            onConfirm = { pickedHour, pickedMinute ->
                hour = pickedHour
                minute = pickedMinute
                showTimePicker = false
            }
        )
    }
}

@Composable
private fun CustomIconPickerSection(
    selectedKey: String,
    accentColor: Color,
    onSelect: (String) -> Unit
) {
    val rows = remember { CustomTaskStyle.icons.chunked(6) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "İkon seç",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { rowIcons ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowIcons.forEach { option ->
                        val selected = option.key == selectedKey
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .semantics { contentDescription = option.label }
                                .clickable(role = Role.RadioButton) { onSelect(option.key) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) {
                                accentColor.copy(alpha = 0.18f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) {
                                    accentColor
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                }
                            )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = option.icon,
                                    contentDescription = null,
                                    tint = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomColorPickerSection(
    selectedKey: String,
    isDark: Boolean,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Renk seç",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CustomTaskStyle.colors.forEach { option ->
                val selected = option.key == selectedKey
                val swatchColor = option.colorFor(isDark)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .then(
                            if (selected) {
                                Modifier.border(
                                    width = 2.dp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    shape = CircleShape
                                )
                            } else {
                                Modifier
                            }
                        )
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .semantics { contentDescription = option.label }
                        .clickable(role = Role.RadioButton) { onSelect(option.key) },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Seçili",
                            tint = if (isDark) Color(0xFF111214) else Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    val timeState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Saat seçin") },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                TimePicker(state = timeState)
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(timeState.hour, timeState.minute) }) {
                Text("Tamam")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}
