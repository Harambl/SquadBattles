package com.example.lab1.ui.preparation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SyncStatusIndicator(
    isSyncing: Boolean,
    lastUpdatedText: String,
    syncError: String?,
    isTestMode: Boolean,
    filter: ChallengeFilter,
    onSyncClick: () -> Unit,
    onToggleTestMode: () -> Unit,
    onOpenFilterDialog: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isSyncing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = lastUpdatedText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = onSyncClick, enabled = !isSyncing) {
                Text("Обновить")
            }
        }
        if (syncError != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "⚠️ $syncError",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = onOpenFilterDialog,
                enabled = !isSyncing
            ) {
                Text(
                    when (filter) {
                        ChallengeFilter.ALL -> "🔍 Все"
                        ChallengeFilter.LOCAL -> "📱 Локальные"
                        ChallengeFilter.REGULAR -> "⚔️ Обычные"
                        ChallengeFilter.BOSS -> "👑 Боссы"
                    }
                )
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = onToggleTestMode,
                enabled = !isSyncing,
                colors = if (isTestMode)
                    ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                else
                    ButtonDefaults.buttonColors()
            ) {
                Text("Тест")
            }
        }
    }
}