package com.example.lab1.ui.battle

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.lab1.R
import com.example.lab1.ui.states.BattleUiState
import com.example.lab1.ui.HeroCard
import com.example.lab1.ui.states.HeroUiState

@Composable
fun BattleScreen(
    state: BattleUiState,
    onAttackClick: () -> Unit,
    onDefendClick: () -> Unit,
    onSpecClick: () -> Unit,
    onSwitchHeroClick: () -> Unit,
    onShowTeam1Details: () -> Unit,
    onShowTeam2Details: () -> Unit,
    onHideTeam1Details: () -> Unit,
    onHideTeam2Details: () -> Unit,
    onRestartClick: () -> Unit
) {
    Scaffold { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            Column(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text("ПОЛЕ БОЯ", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

                val hero1 = state.team1.getOrNull(state.currentTeam1Index)
                if (hero1 != null) HeroCard(hero = hero1, isActive = state.isTeam1Turn && hero1.isAlive)

                Spacer(Modifier.height(8.dp))

                AnimatedVisibility(visible = state.battleLog.isNotEmpty(), enter = fadeIn(), exit = fadeOut()) {
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(text = state.battleLog, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                    }
                }

                Spacer(Modifier.height(8.dp))

                val hero2 = state.team2.getOrNull(state.currentTeam2Index)
                if (hero2 != null) HeroCard(hero = hero2, isActive = !state.isTeam1Turn && hero2.isAlive)

                if (state.winnerMessage == null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        val activeTeam = if (state.isTeam1Turn) state.team1 else state.team2
                        val activeIndex = if (state.isTeam1Turn) state.currentTeam1Index else state.currentTeam2Index
                        val currentHero = activeTeam.getOrNull(activeIndex)

                        Text(text = "Ходит: ${currentHero?.name ?: "Нет живых"}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(bottom = 12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(onClick = onAttackClick, modifier = Modifier.weight(1f)) { Text("Атака") }
                            Button(onClick = onDefendClick, modifier = Modifier.weight(1f)) { Text("Защита") }

                            val isSpecAvailable = currentHero != null && currentHero.specUses < 2

                            Button(
                                onClick = onSpecClick,
                                modifier = Modifier.weight(1f),
                                enabled = isSpecAvailable
                            ) {
                                Text(if (isSpecAvailable) "Спец." else "Спец. (0)")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = onSwitchHeroClick, modifier = Modifier.fillMaxWidth()) { Text("🔄 Сменить героя") }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = onShowTeam1Details, modifier = Modifier.weight(1f)) {
                                Text("👥 Мой отряд")
                            }
                            OutlinedButton(onClick = onShowTeam2Details, modifier = Modifier.weight(1f)) {
                                Text("👥 Враг")
                            }
                        }
                    }
                }
            }

            if (state.showTeam1Details) {
                TeamDetailsDialog(
                    team = state.team1,
                    title = "Твой отряд",
                    onDismiss = onHideTeam1Details
                )
            }

            if (state.showTeam2Details) {
                TeamDetailsDialog(
                    team = state.team2,
                    title = "Отряд противника",
                    onDismiss = onHideTeam2Details
                )
            }

            if (state.winnerMessage != null) {
                Dialog(onDismissRequest = { }, properties = DialogProperties(dismissOnBackPress = false)) {
                    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, tonalElevation = 8.dp, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🏆", style = MaterialTheme.typography.displayLarge, modifier = Modifier.padding(bottom = 16.dp))
                            Text("Бой окончен!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.height(16.dp))
                            Text(text = state.winnerMessage, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 24.dp))
                            if (state.statsDelta != null && state.profileStats != null) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                                Text("📊 Обновление статистики:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                Text("🏆 Побед: ${state.profileStats.wins} (${if (state.statsDelta.wins > 0) "+${state.statsDelta.wins}" else "0"})")
                                Text("❌ Поражений: ${state.profileStats.losses} (${if (state.statsDelta.losses > 0) "+${state.statsDelta.losses}" else "0"})")
                                Text("⚔️ Всего матчей: ${state.profileStats.totalMatches} (+${state.statsDelta.total})")
                            }
                            Button(onClick = onRestartClick, modifier = Modifier.fillMaxWidth()) {
                                Text("Новый бой", modifier = Modifier.padding(vertical = 8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun TeamDetailsDialog(
    team: List<HeroUiState>,
    title: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                team.forEach { hero ->
                    HeroDetailCard(hero = hero)
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Закрыть") }
        }
    )
}


@Composable
private fun HeroDetailCard(hero: HeroUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (hero.health <= 0) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.size(100.dp)
                ) {
                    Image(
                        painter = when (hero.heroType) {
                            "Archer" -> painterResource(R.drawable.archer)
                            "Warrior" -> painterResource(R.drawable.warrior)
                            "Mage" -> painterResource(R.drawable.wizard)
                            else -> painterResource(R.drawable.que)
                        },
                        hero.name,
                        modifier = Modifier.fillMaxSize(),
                        colorFilter = if (hero.isAlive) null
                        else ColorFilter.colorMatrix(
                            ColorMatrix().apply
                            { setToSaturation(0f) }),
                        alpha = if (hero.isAlive) 1f else 0.5f
                    )
                }
                Text(
                    "${hero.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (hero.health <= hero.maxHealth / 3) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "❤️ ${hero.health}/${hero.maxHealth}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (hero.health <= hero.maxHealth / 3) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(Modifier.height(4.dp))

            LinearProgressIndicator(
                progress = (hero.health.toFloat() / hero.maxHealth.toFloat()).coerceIn(0f, 1f),
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = if (hero.health <= hero.maxHealth / 3) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "✨ Спец: ${2 - hero.specUses}/2",
                    style = MaterialTheme.typography.bodySmall
                )
                if (hero.isDefended) {
                    Text("🛡️ Защита", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                if (hero.isInvulnerable) {
                    Text("✨ Неуязв.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                }
            }
        }
    }
}

