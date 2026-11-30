package com.gunlukgelisim.app.ui.routine

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.gunlukgelisim.app.data.Category
import com.gunlukgelisim.app.data.DateUtils
import com.gunlukgelisim.app.data.RoutineItem
import com.gunlukgelisim.app.data.RoutineType
import com.gunlukgelisim.app.ui.components.animateListItem
import com.gunlukgelisim.app.ui.components.listEntranceItem
import com.gunlukgelisim.app.ui.components.rememberListEntrance
import com.gunlukgelisim.app.ui.components.rememberReduceMotion
import kotlinx.coroutines.launch

@Composable
fun RoutineScreen(
    viewModel: RoutineViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RoutineContent(
        state = uiState,
        onSaveRoutine = viewModel::saveRoutine,
        onToggleEnabled = viewModel::toggleEnabled,
        onUpdateTime = viewModel::updateTime,
        onDeleteRoutine = viewModel::deleteRoutine,
        onRestoreRoutine = viewModel::restoreRoutine,
        onResetToDefaults = viewModel::resetToDefaults,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RoutineContent(
    state: RoutineUiState,
    onSaveRoutine: (RoutineItem) -> Unit,
    onToggleEnabled: (RoutineItem, Boolean) -> Unit,
    onUpdateTime: (RoutineItem, Int, Int) -> Unit,
    onDeleteRoutine: (RoutineItem) -> Unit,
    onResetToDefaults: () -> Unit,
    modifier: Modifier = Modifier,
    onRestoreRoutine: (RoutineItem) -> Unit = onSaveRoutine
) {
    var showCreateSheet by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<RoutineItem?>(null) }
    var timePickerTarget by remember { mutableStateOf<RoutineItem?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val reduceMotion = rememberReduceMotion()
    val entrance = rememberListEntrance(reduceMotion)

    val deleteWithUndo: (RoutineItem) -> Unit = { target ->
        onDeleteRoutine(target)
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "Görev silindi",
                actionLabel = "Geri al",
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) {
                onRestoreRoutine(target)
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateSheet = true },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Görev ekle") }
            )
        }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        if (state.groupedRoutines.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Henüz rutin görevi yok",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Kendi günlük düzenini oluşturabilir ya da varsayılan rutini geri yükleyebilirsin.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onResetToDefaults) {
                            Text("Varsayılanları yükle")
                        }
                        Button(onClick = { showCreateSheet = true }) {
                            Text("Yeni görev")
                        }
                    }
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 16.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            var entranceIdx = 0

            item(key = "routine_header") {
                val idx = entranceIdx++
                Column(
                    modifier = Modifier
                        .animateListItem(this, reduceMotion)
                        .listEntranceItem(entrance, idx),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Rutin planı",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${state.totalCount} görev · Düzenlemek için dokun, silmek için sola kaydır",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            state.groupedRoutines.forEach { (category, routines) ->
                val headerIdx = entranceIdx++
                item(key = "cat_${category.name}") {
                    CategorySectionHeader(
                        category = category,
                        count = routines.size,
                        modifier = Modifier
                            .animateListItem(this, reduceMotion)
                            .listEntranceItem(entrance, headerIdx)
                    )
                }

                val baseIdx = entranceIdx
                entranceIdx += routines.size
                items(
                    items = routines,
                    key = { it.id }
                ) { item ->
                    val itemOffset = routines.indexOf(item).coerceAtLeast(0)
                    val currentItem by rememberUpdatedState(item)
                    val currentDeleteWithUndo by rememberUpdatedState(deleteWithUndo)
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { value ->
                            if (value == SwipeToDismissBoxValue.EndToStart) {
                                currentDeleteWithUndo(currentItem)
                                true
                            } else {
                                false
                            }
                        }
                    )

                    SwipeToDismissBox(
                        state = dismissState,
                        modifier = Modifier
                            .animateListItem(this, reduceMotion)
                            .listEntranceItem(entrance, baseIdx + itemOffset),
                        enableDismissFromStartToEnd = false,
                        enableDismissFromEndToStart = true,
                        backgroundContent = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(MaterialTheme.colorScheme.errorContainer)
                                    .padding(horizontal = 20.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Sil",
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    ) {
                        RoutineManageCard(
                            item = item,
                            onCardClick = { editingItem = item },
                            onTimeClick = { timePickerTarget = item },
                            onToggleEnabled = { enabled -> onToggleEnabled(item, enabled) }
                        )
                    }
                }
            }

            item(key = "routine_bottom") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showCreateSheet) {
        EditItemSheet(
            initialItem = null,
            onDismiss = { showCreateSheet = false },
            onSave = { newItem ->
                onSaveRoutine(newItem)
                showCreateSheet = false
            }
        )
    }

    editingItem?.let { current ->
        EditItemSheet(
            initialItem = current,
            onDismiss = { editingItem = null },
            onSave = { updated ->
                onSaveRoutine(updated)
                editingItem = null
            },
            onRequestDelete = { item ->
                editingItem = null
                deleteWithUndo(item)
            }
        )
    }

    timePickerTarget?.let { target ->
        RoutineTimePickerDialog(
            initialHour = target.hour,
            initialMinute = target.minute,
            onDismiss = { timePickerTarget = null },
            onConfirm = { h, m ->
                onUpdateTime(target, h, m)
                timePickerTarget = null
            }
        )
    }
}

@Composable
private fun CategorySectionHeader(
    category: Category,
    count: Int,
    modifier: Modifier = Modifier
) {
    val catColor = category.themedColor()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(catColor.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = null,
                tint = catColor,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = category.statsDisplayName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "($count)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RoutineManageCard(
    item: RoutineItem,
    onCardClick: () -> Unit,
    onTimeClick: () -> Unit,
    onToggleEnabled: (Boolean) -> Unit
) {
    val itemColor = item.displayThemedColor()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (item.enabled) {
                MaterialTheme.colorScheme.surfaceContainerLow
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.55f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (item.category == Category.KENDI) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(itemColor.copy(alpha = if (item.enabled) 0.16f else 0.09f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.displayIcon(),
                        contentDescription = null,
                        tint = itemColor.copy(alpha = if (item.enabled) 1f else 0.55f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (item.enabled) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onTimeClick,
                        shape = RoundedCornerShape(8.dp),
                        color = itemColor.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = "Saati değiştir",
                                tint = itemColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = item.formattedTime(),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = itemColor
                            )
                        }
                    }

                    Text(
                        text = DateUtils.formatDaysMaskSummary(item.daysMask),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (item.type == RoutineType.WORK_LOG) {
                    Text(
                        text = "Çalışma saati girişi",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Switch(
                checked = item.enabled,
                onCheckedChange = onToggleEnabled
            )
        }
    }
}
