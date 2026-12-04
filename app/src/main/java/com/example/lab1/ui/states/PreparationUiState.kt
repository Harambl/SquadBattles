package com.example.lab1.ui.states

import com.example.lab1.data.SavedEnemyTeamEntity
import com.example.lab1.network.Challenge
import com.example.lab1.network.NetworkResult
import com.example.lab1.ui.preparation.BattleMode

data class PreparationUiState(
    val playerSlots: List<HeroSlot> = emptyList(),
    val presetTeams: List<TeamConfig> = emptyList(),
    val challengesState: NetworkResult<List<Challenge>> = NetworkResult.Idle,
    val currentMode: BattleMode = BattleMode.LOCAL,
    val favoriteTeams: List<SavedEnemyTeamEntity> = emptyList(),
    val selectedEnemyIndex: Int = -1,
    val selectedChallengeId: String? = null,
    val canStartBattle: Boolean = false,
    val isSyncing: Boolean = false,
    val lastUpdatedText: String = "Никогда",
    val syncError: String? = null,
    val isTestMode: Boolean = false
)

data class HeroSlot(val type: String, val name: String)

data class TeamConfig(val name: String, val members: List<Pair<String, String>>)