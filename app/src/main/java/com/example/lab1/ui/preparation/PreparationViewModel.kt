package com.example.lab1.ui.preparation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab1.network.NetworkResult
import com.example.lab1.network.NetworkTestSettings
import com.example.lab1.network.ChallengesRepository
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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject


enum class BattleMode {
    LOCAL,
    NETWORK
}

@HiltViewModel
class PreparationViewModel @Inject constructor(
    private val repository: ChallengesRepository,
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

    var enemyTeam by mutableStateOf<List<Pair<String, String>>>(emptyList())
        private set

    var selectedEnemyIndex by mutableStateOf(-1)
        private set

    var selectedChallengeId by mutableStateOf<String?>(null)
        private set

    var currentMode by mutableStateOf(BattleMode.LOCAL)
        private set

    val presetTeams = listOf(
        TeamConfig("Случайный", NameGenerator.generateTeam(3)),
        TeamConfig("Отряд Лучников", List(3) { "Archer" to NameGenerator.generateArcherName() }),
        TeamConfig("Отряд Воинов", List(3) { "Warrior" to NameGenerator.generateWarriorName() }),
        TeamConfig("Отряд Магов", List(3) { "Mage" to NameGenerator.generateMageName() })
    )

    var showTestModeDialog by mutableStateOf(false)
        private set

    val testModeSettings = testSettings

    fun showTestModeDialog() {
        showTestModeDialog = true
    }

    fun hideTestModeDialog() {
        showTestModeDialog = false
    }

    fun toggleTestMode() {
        testSettings.isTestMode = !testSettings.isTestMode
        if (!testSettings.isTestMode) {
            testSettings.resetAll()
        }
        _uiState.update { it.copy(isTestMode = testSettings.isTestMode) }
    }

    fun setSimulateNoNetwork(enabled: Boolean) {
        testSettings.simulateNoNetwork = enabled
    }

    fun setSimulateServerError(enabled: Boolean) {
        testSettings.simulateServerError = enabled
    }

    fun setSimulateSlowResponse(enabled: Boolean) {
        testSettings.simulateSlowResponse = enabled
        testSettings.simulateDelayMs = if (enabled) 5000L else 0L
    }

    fun resetTestModeSettings() {
        testSettings.resetAll()
    }

    val challengesFromDb: StateFlow<List<Challenge>> =
        repository.getChallengesFlow()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    private val _uiState = MutableStateFlow(
        PreparationUiState(
            playerSlots = playerSlots,
            presetTeams = presetTeams
        )
    )
    val uiState: StateFlow<PreparationUiState> = _uiState.asStateFlow()

    init {
        syncData()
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

    private fun updateLastUpdatedText() {
        viewModelScope.launch {
            val timestamp = repository.getLastUpdateTime()
            val text = if (timestamp != null && timestamp > 0) {
                "Обновлено: ${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(timestamp))}"
            } else {
                "Данные не загружались"
            }
            _uiState.update { it.copy(lastUpdatedText = text) }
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
                }
                else -> {}
            }
        }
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
        updateUiState()
    }

    fun updateSlotName(index: Int, newName: String) {
        playerSlots = playerSlots.toMutableList().apply {
            this[index] = this[index].copy(name = newName)
        }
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