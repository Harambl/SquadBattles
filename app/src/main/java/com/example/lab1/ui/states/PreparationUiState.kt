package com.example.lab1.ui.states

import com.example.lab1.data.ProfileStats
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
    val selectedPresetName: String? = null,
    val selectedChallengeId: String? = null,
    val selectedFavoriteTeamId: Int? = null,
    val canStartBattle: Boolean = false,
    val isSyncing: Boolean = false,
    val lastUpdatedText: String = "Никогда",
    val syncError: String? = null,
    val isTestMode: Boolean = false,
    val filter: ChallengeFilter = ChallengeFilter.ALL,
    val showSettingsDialog: Boolean = false,
    val nickname: String? = null,
    val showProfileDialog: Boolean = false,
    val sortType: SortType = SortType.BY_NAME_ASC,
    val profileStats: ProfileStats? = null,
    val searchQuery: String = ""
)

data class HeroSlot(val type: String, val name: String)

data class TeamConfig(val name: String, val members: List<Pair<String, String>>)

enum class SortType(val displayName: String) {
    BY_NAME_ASC("Имя А-Я"),
    BY_NAME_DESC("Имя Я-А"),
    BY_DATE_NEWEST("Новые"),
    BY_DATE_OLDEST("Старые")
}