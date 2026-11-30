package com.gunlukgelisim.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gunlukgelisim.app.data.DateUtils
import com.gunlukgelisim.app.data.DateUtils.toStorageString
import com.gunlukgelisim.app.data.FutureNote
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

internal enum class NoteDeliveryOption(val label: String) {
    ROTATION("Arada bir hatırlat"),
    ONE_WEEK("1 hafta sonra"),
    ONE_MONTH("1 ay sonra"),
    THREE_MONTHS("3 ay sonra"),
    ONE_YEAR("1 yıl sonra"),
    CUSTOM_DATE("Tarih seç")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteComposeBottomSheet(
    initialNote: FutureNote?,
    todayDate: LocalDate = DateUtils.today(),
    onDismiss: () -> Unit,
    onSave: (FutureNote) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        NoteComposeSheetContent(
            initialNote = initialNote,
            todayDate = todayDate,
            onSave = { saved ->
                onSave(saved)
                onDismiss()
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun NoteComposeSheetContent(
    initialNote: FutureNote?,
    onSave: (FutureNote) -> Unit,
    modifier: Modifier = Modifier,
    todayDate: LocalDate = DateUtils.today(),
    initialTextDraft: String? = null,
    initialDeliveryOption: NoteDeliveryOption? = null,
    initialCustomDate: LocalDate? = null
) {
    val parsedInitialDeliverOn = remember(initialNote?.deliverOn) {
        initialNote?.deliverOn?.let { runCatching { DateUtils.parseStorageDate(it) }.getOrNull() }
    }
    val initialOption = remember(initialNote, initialDeliveryOption, parsedInitialDeliverOn, todayDate) {
        if (initialDeliveryOption != null) {
            initialDeliveryOption
        } else if (parsedInitialDeliverOn != null && parsedInitialDeliverOn.isAfter(todayDate)) {
            when (parsedInitialDeliverOn) {
                todayDate.plusWeeks(1) -> NoteDeliveryOption.ONE_WEEK
                todayDate.plusMonths(1) -> NoteDeliveryOption.ONE_MONTH
                todayDate.plusMonths(3) -> NoteDeliveryOption.THREE_MONTHS
                todayDate.plusYears(1) -> NoteDeliveryOption.ONE_YEAR
                else -> NoteDeliveryOption.CUSTOM_DATE
            }
        } else {
            NoteDeliveryOption.ROTATION
        }
    }

    val localDateSaver = remember {
        Saver<LocalDate, String>(
            save = { it.toStorageString() },
            restore = { DateUtils.parseStorageDate(it) }
        )
    }

    var text by rememberSaveable(initialNote?.id, initialTextDraft) {
        mutableStateOf((initialTextDraft ?: initialNote?.text.orEmpty()).take(FutureNote.MAX_TEXT_LENGTH))
    }
    var selectedOption by rememberSaveable(initialNote?.id, initialOption) {
        mutableStateOf(initialOption)
    }
    var customDate by rememberSaveable(
        initialNote?.id,
        initialCustomDate?.toStorageString(),
        parsedInitialDeliverOn?.toStorageString(),
        stateSaver = localDateSaver
    ) {
        mutableStateOf(
            initialCustomDate
                ?: parsedInitialDeliverOn?.takeIf { it.isAfter(todayDate) }
                ?: todayDate.plusWeeks(1)
        )
    }
    var deliveryTouched by rememberSaveable(initialNote?.id) { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val resolvedTargetDate: LocalDate? = when (selectedOption) {
        NoteDeliveryOption.ROTATION -> null
        NoteDeliveryOption.ONE_WEEK -> todayDate.plusWeeks(1)
        NoteDeliveryOption.ONE_MONTH -> todayDate.plusMonths(1)
        NoteDeliveryOption.THREE_MONTHS -> todayDate.plusMonths(3)
        NoteDeliveryOption.ONE_YEAR -> todayDate.plusYears(1)
        NoteDeliveryOption.CUSTOM_DATE -> customDate.takeIf { it.isAfter(todayDate) }
    }

    val isEditingDelivered = initialNote != null && initialNote.delivered && !deliveryTouched
    val canSave = text.trim().isNotEmpty() &&
        (selectedOption != NoteDeliveryOption.CUSTOM_DATE || resolvedTargetDate != null)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = if (initialNote == null) "Gelecekteki kendine" else "Notu düzenle",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Zor bir günde ya da seçtiğin bir tarihte karşına çıkacak bir not bırak.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        OutlinedTextField(
            value = text,
            onValueChange = { next ->
                if (next.length <= FutureNote.MAX_TEXT_LENGTH) {
                    text = next
                } else {
                    text = next.take(FutureNote.MAX_TEXT_LENGTH)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    text = "Gelecekteki kendine ne söylemek istersin?",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            supportingText = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "${text.length}/${FutureNote.MAX_TEXT_LENGTH}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (text.length >= FutureNote.MAX_TEXT_LENGTH) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            },
            minLines = 3,
            maxLines = 6,
            shape = RoundedCornerShape(16.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Teslim zamanı",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NoteDeliveryOption.entries.forEach { option ->
                    val selected = !isEditingDelivered && selectedOption == option
                    val chipLabel = if (option == NoteDeliveryOption.CUSTOM_DATE && selected && resolvedTargetDate != null) {
                        DateUtils.formatTurkishDayMonthYear(resolvedTargetDate)
                    } else {
                        option.label
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                deliveryTouched = true
                                selectedOption = option
                                if (option == NoteDeliveryOption.CUSTOM_DATE) {
                                    showDatePicker = true
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (option == NoteDeliveryOption.CUSTOM_DATE) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = null,
                                    tint = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                            } else if (option == NoteDeliveryOption.ROTATION) {
                                Icon(
                                    imageVector = Icons.Rounded.Loop,
                                    contentDescription = null,
                                    tint = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = chipLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (resolvedTargetDate != null && !isEditingDelivered) {
                            Icons.Rounded.Schedule
                        } else {
                            Icons.Rounded.Loop
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = when {
                            isEditingDelivered -> "Açılmış not olarak saklanır. İstersen yeni bir teslim zamanı seçebilirsin."
                            resolvedTargetDate == null -> "Bugün ekranında arada bir karşına çıkar."
                            else -> "${DateUtils.formatTurkishDateWithLocative(resolvedTargetDate)} açılacak. O güne kadar sürpriz kalır."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Button(
            onClick = {
                val cleaned = text.trim().take(FutureNote.MAX_TEXT_LENGTH)
                if (cleaned.isEmpty()) return@Button
                val result = if (initialNote == null) {
                    FutureNote(
                        text = cleaned,
                        createdAt = System.currentTimeMillis(),
                        deliverOn = resolvedTargetDate?.toStorageString(),
                        delivered = false,
                        favorite = false
                    )
                } else if (isEditingDelivered) {
                    initialNote.copy(text = cleaned)
                } else {
                    initialNote.copy(
                        text = cleaned,
                        deliverOn = resolvedTargetDate?.toStorageString(),
                        delivered = false
                    )
                }
                onSave(result)
            },
            enabled = canSave,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = if (initialNote == null) "Notu kaydet" else "Güncelle",
                style = MaterialTheme.typography.labelLarge
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
    }

    if (showDatePicker) {
        val tomorrowUtcMillis = remember(todayDate) {
            todayDate.plusDays(1)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        }
        val initialMillis = remember(customDate, tomorrowUtcMillis) {
            customDate.atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
                .coerceAtLeast(tomorrowUtcMillis)
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            yearRange = todayDate.year..(todayDate.year + 25),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis >= tomorrowUtcMillis

                override fun isSelectableYear(year: Int): Boolean =
                    year >= todayDate.year
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val pickedMillis = datePickerState.selectedDateMillis
                        if (pickedMillis != null && pickedMillis >= tomorrowUtcMillis) {
                            customDate = Instant.ofEpochMilli(pickedMillis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            selectedOption = NoteDeliveryOption.CUSTOM_DATE
                            deliveryTouched = true
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Seç")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Vazgeç")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
