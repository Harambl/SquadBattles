package com.example.lab1.ui.preparation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab1.data.ChallengeWithMembers
import com.example.lab1.data.PlayerTeamEntity
import com.example.lab1.data.SavedEnemyTeamEntity
import com.example.lab1.network.NetworkResult
import com.example.lab1.network.NetworkTestSettings
import com.example.lab1.network.ChallengeRepository
import com.example.lab1.network.Challenge
import com.example.lab1.network.ChallengeType
import com.example.lab1.ui.states.HeroSlot
import com.example.lab1.ui.states.PreparationUiState
import com.example.lab1.ui.states.TeamConfig
import com.example.lab1.utils.NameGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject


enum class BattleMode {
    LOCAL,
    NETWORK,
    FAVORITES
}

@HiltViewModel
class PreparationViewModel @Inject constructor(
    private val repository: ChallengeRepository,
    private val testSettings: NetworkTestSettings
) : ViewModel() {

    var playerSlots by mutableStateOf(
        listOf(
            HeroSlot("Archer", NameGenerator.generateArcherName()),
            HeroSlot("Warrior", NameGenerator.generateWarriorName()),
            HeroSlot("Mage", NameGenerator.generateMageName())
        )
    )
        private set

    var enemyTeam by mutableStateOf<List<Pair<String, String?>>>(emptyList())
        private set

    var selectedEnemyIndex by mutableStateOf(-1)
        private set

    var selectedChallengeId by mutableStateOf<String?>(null)
        private set

    var currentMode by mutableStateOf(BattleMode.LOCAL)
        private set

    val presetTeams = listOf(
        TeamConfig("Сбалансированный", NameGenerator.generateTeam(3)),
        TeamConfig("Отряд Лучников", List(3) { "Archer" to NameGenerator.generateArcherName() }),
        TeamConfig("Отряд Воинов", List(3) { "Warrior" to NameGenerator.generateWarriorName() }),
        TeamConfig("Отряд Магов", List(3) { "Mage" to NameGenerator.generateMageName() })
    )

    var showTestModeDialog by mutableStateOf(false)
        private set

    val testModeSettings = testSettings

    val challengesFromDb: StateFlow<List<ChallengeWithMembers>> =
        repository.getChallengesFlow()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    val favoriteTeamsState: StateFlow<List<SavedEnemyTeamEntity>> =
        repository.getFavoriteTeamsFlow()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    private val _uiState = MutableStateFlow(PreparationUiState())
    val uiState: StateFlow<PreparationUiState> = _uiState.asStateFlow()

    init {
        loadSavedPlayerTeam()
        updateLastUpdatedText()
        syncData()
    }

    private fun loadSavedPlayerTeam() {
        viewModelScope.launch {
            val savedTeam = repository.getPlayerTeamFlow().firstOrNull()
            if (savedTeam != null) {
                playerSlots = listOf(
                    HeroSlot(savedTeam.slot1Type, savedTeam.slot1Name),
                    HeroSlot(savedTeam.slot2Type, savedTeam.slot2Name),
                    HeroSlot(savedTeam.slot3Type, savedTeam.slot3Name)
                )
            }
            updateUiState()
        }
    }

    private fun updateLastUpdatedText() {
        viewModelScope.launch {
            val timestamp = repository.getLastUpdateTime()
            val text = if (timestamp != null && timestamp > 0) {
                // Формат с датой И временем
                SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                    .format(Date(timestamp))
            } else {
                "Данные не загружались"
            }
            _uiState.update { it.copy(lastUpdatedText = text) }
        }
    }

    private fun updateUiState() {
        _uiState.update {
            it.copy(
                playerSlots = playerSlots,
                presetTeams = presetTeams,
                currentMode = currentMode,
                selectedEnemyIndex = selectedEnemyIndex,
                selectedChallengeId = selectedChallengeId,
                canStartBattle = enemyTeam.isNotEmpty()
            )
        }
    }

    private fun savePlayerTeamToDb() {
        viewModelScope.launch {
            if (playerSlots.size >= 3) {
                repository.savePlayerTeam(
                    PlayerTeamEntity(
                        id = 1,
                        slot1Type = playerSlots[0].type,
                        slot1Name = playerSlots[0].name,
                        slot2Type = playerSlots[1].type,
                        slot2Name = playerSlots[1].name,
                        slot3Type = playerSlots[2].type,
                        slot3Name = playerSlots[2].name
                    )
                )
            }
        }
    }

    fun syncData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, syncError = null) }

            val result = repository.syncChallenges()

            _uiState.update { it.copy(isSyncing = false) }

            when (result) {
                is NetworkResult.Success -> {
                    updateLastUpdatedText()
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(syncError = result.message) }
                    updateLastUpdatedText()
                }
                else -> {}
            }
        }
    }

    fun toggleTestMode() {
        testSettings.isTestMode = !testSettings.isTestMode
        _uiState.update { it.copy(isTestMode = testSettings.isTestMode) }
    }

    fun showTestModeDialog() { showTestModeDialog = true }
    fun hideTestModeDialog() { showTestModeDialog = false }

    fun setSimulateNoNetwork(enabled: Boolean) {
        testSettings.simulateNoNetwork = enabled
        testSettings.isTestMode = enabled || testSettings.simulateServerError || testSettings.simulateSlowResponse
        _uiState.update { it.copy(isTestMode = testSettings.isTestMode) }
    }

    fun setSimulateServerError(enabled: Boolean) {
        testSettings.simulateServerError = enabled
        testSettings.isTestMode = testSettings.simulateNoNetwork || enabled || testSettings.simulateSlowResponse
        _uiState.update { it.copy(isTestMode = testSettings.isTestMode) }
    }

    fun setSimulateSlowResponse(enabled: Boolean) {
        testSettings.simulateSlowResponse = enabled
        testSettings.simulateDelayMs = if (enabled) 5000L else 0L
        testSettings.isTestMode = testSettings.simulateNoNetwork || testSettings.simulateServerError || enabled
        _uiState.update { it.copy(isTestMode = testSettings.isTestMode) }
    }

    fun resetTestModeSettings() {
        testSettings.resetAll()
        _uiState.update { it.copy(isTestMode = false) }
    }

    fun switchMode(mode: BattleMode) {
        if (currentMode != mode) {
            currentMode = mode
            enemyTeam = emptyList()
            selectedEnemyIndex = -1
            selectedChallengeId = null
            updateUiState()
        }
    }

    fun selectChallenge(challenge: Challenge) {
        selectedChallengeId = challenge.id
        val mappedTeam = challenge.members.map { member ->
            val finalName = if (challenge.type == ChallengeType.BOSS && !member.name.isNullOrBlank()) {
                member.name
            } else {
                when (member.heroClass) {
                    "Archer" -> NameGenerator.generateArcherName()
                    "Warrior" -> NameGenerator.generateWarriorName()
                    "Mage" -> NameGenerator.generateMageName()
                    else -> "Неизвестно"
                }
            }
            member.heroClass to finalName
        }
        enemyTeam = mappedTeam
        selectedEnemyIndex = -1
        updateUiState()
    }

    fun selectPresetTeam(index: Int) {
        if (index in presetTeams.indices) {
            selectedEnemyIndex = index
            selectedChallengeId = null
            enemyTeam = presetTeams[index].members
            updateUiState()
        }
    }

    fun updateSlotType(index: Int, newType: String) {
        val newName = when (newType) {
            "Archer" -> NameGenerator.generateArcherName()
            "Warrior" -> NameGenerator.generateWarriorName()
            "Mage" -> NameGenerator.generateMageName()
            else -> "Неизвестно"
        }
        playerSlots = playerSlots.toMutableList().apply {
            this[index] = HeroSlot(newType, newName)
        }
        savePlayerTeamToDb()
        updateUiState()
    }

    fun updateSlotName(index: Int, newName: String) {
        playerSlots = playerSlots.toMutableList().apply {
            this[index] = this[index].copy(name = newName)
        }
        savePlayerTeamToDb()
        updateUiState()
    }

    fun randomizeSlotName(index: Int) {
        val currentType = playerSlots[index].type
        val newName = when (currentType) {
            "Archer" -> NameGenerator.generateArcherName()
            "Warrior" -> NameGenerator.generateWarriorName()
            "Mage" -> NameGenerator.generateMageName()
            else -> "Неизвестно"
        }
        updateSlotName(index, newName)
    }

    fun toggleFavoriteChallenge(challenge: Challenge) {
        viewModelScope.launch {
            val members = challenge.members.map { member ->
                val name = if (challenge.type == ChallengeType.BOSS && !member.name.isNullOrBlank()) {
                    member.name
                } else {
                    when (member.heroClass) {
                        "Archer" -> NameGenerator.generateArcherName()
                        "Warrior" -> NameGenerator.generateWarriorName()
                        "Mage" -> NameGenerator.generateMageName()
                        else -> "Безымянный"
                    }
                }
                member.heroClass to name
            }
            repository.toggleFavoriteChallenge(
                challengeId = challenge.id,
                name = challenge.name,
                type = challenge.type.name,
                members = members
            )
        }
    }

    fun toggleFavoriteLocalTeam(name: String, members: List<Pair<String, String>>) {
        viewModelScope.launch {
            repository.toggleFavoriteLocalTeam(
                name = name,
                members = members.map { it.first to it.second }
            )
        }
    }

    fun selectFavoriteTeam(team: SavedEnemyTeamEntity) {
        val members = listOf(
            team.member1Type to team.member1Name,
            team.member2Type to team.member2Name,
            team.member3Type to team.member3Name
        ).filter { it.first.isNotBlank() }

        enemyTeam = members
        selectedChallengeId = team.challengeId
        updateUiState()
    }

    fun canStartBattle(): Boolean = enemyTeam.isNotEmpty()

    fun getFinalPlayerTeam(): List<Pair<String, String>> {
        return playerSlots.map { slot ->
            val finalName = if (slot.name.isBlank()) {
                when (slot.type) {
                    "Archer" -> NameGenerator.generateArcherName()
                    "Warrior" -> NameGenerator.generateWarriorName()
                    "Mage" -> NameGenerator.generateMageName()
                    else -> "Безымянный"
                }
            } else {
                slot.name
            }
            slot.type to finalName
        }
    }
}