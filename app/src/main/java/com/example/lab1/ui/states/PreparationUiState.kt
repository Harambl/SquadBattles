package com.example.lab1.ui.states

import com.example.lab1.data.SavedEnemyTeamEntity
import com.example.lab1.network.Challenge
import com.example.lab1.ui.preparation.BattleMode
import com.example.lab1.ui.preparation.ChallengeFilter

data class PreparationUiState(
    val playerSlots: List<HeroSlot> = emptyList(),
    val presetTeams: List<TeamConfig> = emptyList(),
    val challengesState: List<Challenge> = emptyList(),
    val currentMode: BattleMode = BattleMode.LOCAL,
    val favoriteTeams: List<SavedEnemyTeamEntity> = emptyList(),
    val selectedEnemyIndex: Int = -1,
    val selectedChallengeId: String? = null,
    val selectedFavoriteTeamId: Int? = null,
    val canStartBattle: Boolean = false,
    val isSyncing: Boolean = false,
    val lastUpdatedText: String = "Никогда",
    val syncError: String? = null,
    val isTestMode: Boolean = false,
    val filter: ChallengeFilter = ChallengeFilter.ALL,
    val showFilterDialog: Boolean = false,
    val nickname: String? = null,
    val showProfileDialog: Boolean = false,
    val showSaveConfirmation: Boolean = false
)

data class HeroSlot(val type: String, val name: String)

data class TeamConfig(val name: String, val members: List<Pair<String, String>>)