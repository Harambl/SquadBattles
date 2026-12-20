package com.example.lab1.ui.preparation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.lab1.ui.states.SortType

@Composable
fun SettingsDialog(
    currentFilter: ChallengeFilter,
    currentSort: SortType,
    searchQuery: String,
    onDismiss: () -> Unit,
    onFilterSelected: (ChallengeFilter) -> Unit,
    onSortSelected: (SortType) -> Unit,
    onSearchQueryChanged: (String) -> Unit
) {
    var expandedFilter by remember { mutableStateOf(true) }
    var expandedSort by remember { mutableStateOf(false) }
    var expandedSearch by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("⚙️ Настройки", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ExpandableSection(
                    title = "Фильтр отрядов",
                    expanded = expandedFilter,
                    onToggle = { expandedFilter = !expandedFilter }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        FilterOption("Все отряды", "Локальные и сетевые", currentFilter == ChallengeFilter.ALL) {
                            onFilterSelected(ChallengeFilter.ALL)
                        }
                        FilterOption("Только локальные", "Сетевая вкладка заблокирована", currentFilter == ChallengeFilter.LOCAL) {
                            onFilterSelected(ChallengeFilter.LOCAL)
                        }
                        FilterOption("Только обычные", "Локальная вкладка заблокирована", currentFilter == ChallengeFilter.REGULAR) {
                            onFilterSelected(ChallengeFilter.REGULAR)
                        }
                        FilterOption("Только боссы", "Локальная вкладка заблокирована", currentFilter == ChallengeFilter.BOSS) {
                            onFilterSelected(ChallengeFilter.BOSS)
                        }
                    }
                }

                ExpandableSection(
                    title = "Сортировка",
                    expanded = expandedSort,
                    onToggle = { expandedSort = !expandedSort }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SortOption("По имени (А-Я)", SortType.BY_NAME_ASC, currentSort) { onSortSelected(it) }
                        SortOption("По имени (Я-А)", SortType.BY_NAME_DESC, currentSort) { onSortSelected(it) }
                        SortOption("По дате (новые)", SortType.BY_DATE_NEWEST, currentSort) { onSortSelected(it) }
                        SortOption("По дате (старые)", SortType.BY_DATE_OLDEST, currentSort) { onSortSelected(it) }
                    }
                }

                ExpandableSection(
                    title = "Поиск",
                    expanded = expandedSearch,
                    onToggle = { expandedSearch = !expandedSearch }
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChanged,
                        label = { Text("Название отряда...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    if (searchQuery.isNotEmpty()) {
                        TextButton(onClick = { onSearchQueryChanged("") }) {
                            Text("Очистить поиск")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Закрыть") }
        }
    )
}

@Composable
private fun ExpandableSection(
    title: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggle() }
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            Text(if (expanded) "▼" else "▶", style = MaterialTheme.typography.bodySmall)
        }
        if (expanded) {
            Spacer(Modifier.width(8.dp))
            content()
        }
    }
}

@Composable
private fun FilterOption(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.width(8.dp))
        Column {
            Text(title, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SortOption(
    title: String,
    sortType: SortType,
    selected: SortType,
    onClick: (SortType) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(sortType) }
            .padding(4.dp)
    ) {
        RadioButton(selected = sortType == selected, onClick = { onClick(sortType) })
        Spacer(Modifier.width(8.dp))
        Text(title, fontWeight = if (sortType == selected) FontWeight.Bold else FontWeight.Normal)
    }
}