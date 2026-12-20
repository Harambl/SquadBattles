package com.example.lab1.ui.preparation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab1.data.ChallengeWithMembers
import com.example.lab1.data.ProfileRepository
import com.example.lab1.data.ProfileStats
import com.example.lab1.data.SavedEnemyTeamEntity
import com.example.lab1.network.NetworkResult
import com.example.lab1.network.NetworkTestSettings
import com.example.lab1.network.ChallengeRepository
import com.example.lab1.network.Challenge
import com.example.lab1.network.ChallengeMember
import com.example.lab1.network.ChallengeType
import com.example.lab1.ui.states.HeroSlot
import com.example.lab1.ui.states.PreparationUiState
import com.example.lab1.ui.states.SortType
import com.example.lab1.ui.states.TeamConfig
import com.example.lab1.utils.NameGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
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

enum class ChallengeFilter {
    ALL,
    LOCAL,
    REGULAR,
    BOSS
}


fun ChallengeWithMembers.toChallenge(): Challenge = Challenge(
    id = challenge.id,
    name = challenge.name,
    type = ChallengeType.valueOf(challenge.type),
    description = challenge.description,
    members = members.map { ChallengeMember(it.heroClass, it.name) }
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PreparationViewModel @Inject constructor(
    private val repository: ChallengeRepository,
    private val profileRepository: ProfileRepository,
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

    var selectedPresetName by mutableStateOf<String?>(null)
        private set

    var selectedChallengeId by mutableStateOf<String?>(null)
        private set

    var currentMode by mutableStateOf(BattleMode.LOCAL)
        private set

    private var activeProfileId: Long? = null

    private val _profileStatsId = MutableStateFlow<Long?>(null)

    val profileStats: StateFlow<ProfileStats?> =
        _profileStatsId
            .flatMapLatest { id ->
                if (id != null) profileRepository.getProfileStatsFlow(id)
                else flowOf(null)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val presetTeams = listOf(
        TeamConfig("Сбалансированный", NameGenerator.generateTeam(3)),
        TeamConfig("Отряд Лучников", List(3) { "Archer" to NameGenerator.generateArcherName() }),
        TeamConfig("Отряд Воинов", List(3) { "Warrior" to NameGenerator.generateWarriorName() }),
        TeamConfig("Отряд Магов", List(3) { "Mage" to NameGenerator.generateMageName() })
    )

    var showTestModeDialog by mutableStateOf(false)
        private set

    private val _filterFlow = MutableStateFlow(ChallengeFilter.ALL)
    val filter: StateFlow<ChallengeFilter> = _filterFlow.asStateFlow()

    val testModeSettings = testSettings

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val debouncedSearchQuery = _searchQuery
        .debounce(500)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    private val _sortType = MutableStateFlow(SortType.BY_NAME_ASC)
    val sortType: StateFlow<SortType> = _sortType.asStateFlow()

    val challengesFromDb: StateFlow<List<Challenge>> =
        _filterFlow
            .flatMapLatest { currentFilter ->
                val type = when (currentFilter) {
                    ChallengeFilter.REGULAR -> "REGULAR"
                    ChallengeFilter.BOSS -> "BOSS"
                    else -> null
                }
                repository.getChallengesFlow(type)
                    .map { entities -> entities.map { it.toChallenge() } }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteTeamsState: StateFlow<List<SavedEnemyTeamEntity>> =
        _filterFlow
            .flatMapLatest { currentFilter ->
                val type = when (currentFilter) {
                    ChallengeFilter.LOCAL -> "local"
                    ChallengeFilter.REGULAR -> "REGULAR"
                    ChallengeFilter.BOSS -> "BOSS"
                    else -> null
                }
                repository.getFavoritesFlow(type)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow(PreparationUiState())
    val uiState: StateFlow<PreparationUiState> = _uiState.asStateFlow()

    private val _snackbarEvents = Channel<String>(Channel.BUFFERED)
    val snackbarEvents: Flow<String> = _snackbarEvents.receiveAsFlow()

    init {
        viewModelScope.launch {
            challengesFromDb.collect { challenges ->
                if (selectedChallengeId != null && challenges.none { it.id == selectedChallengeId }) {
                    selectedChallengeId = null
                    enemyTeam = emptyList()
                    updateUiState()
                }
            }
        }
        viewModelScope.launch {
            favoriteTeamsState.collect { favorites ->
                val selectedId = _uiState.value.selectedFavoriteTeamId
                if (selectedId != null && favorites.none { it.id == selectedId }) {
                    _uiState.update { it.copy(selectedFavoriteTeamId = null) }
                    enemyTeam = emptyList()
                    updateUiState()
                }
            }
        }

        updateLastUpdatedText()
        syncData()
    }

    val filteredChallenges: StateFlow<List<Challenge>> =
        combine(challengesFromDb, debouncedSearchQuery, _sortType) { challenges, query, sort ->
            challenges
                .filter { query.isBlank() || it.name.contains(query, ignoreCase = true) }
                .let { list ->
                    when (sort) {
                        SortType.BY_NAME_ASC -> list.sortedBy { it.name }
                        SortType.BY_NAME_DESC -> list.sortedByDescending { it.name }
                        SortType.BY_DATE_NEWEST -> list
                        SortType.BY_DATE_OLDEST -> list.reversed()
                    }
                }
        }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredFavorites: StateFlow<List<SavedEnemyTeamEntity>> =
        combine(favoriteTeamsState, debouncedSearchQuery, _sortType) { teams, query, sort ->
            teams
                .filter { query.isBlank() || it.name.contains(query, ignoreCase = true) }
                .let { list ->
                    when (sort) {
                        SortType.BY_NAME_ASC -> list.sortedBy { it.name }
                        SortType.BY_NAME_DESC -> list.sortedByDescending { it.name }
                        SortType.BY_DATE_NEWEST -> list.sortedByDescending { it.createdAt }
                        SortType.BY_DATE_OLDEST -> list.sortedBy { it.createdAt }
                    }
                }
        }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredPresets: StateFlow<List<TeamConfig>> =
        combine(
            MutableStateFlow(presetTeams),
            debouncedSearchQuery,
            _sortType
        ) { presets, query, sort ->
            presets
                .filter { query.isBlank() || it.name.contains(query, ignoreCase = true) }
                .let { list ->
                    when (sort) {
                        SortType.BY_NAME_ASC -> list.sortedBy { it.name }
                        SortType.BY_NAME_DESC -> list.sortedByDescending { it.name }
                        SortType.BY_DATE_NEWEST -> list
                        SortType.BY_DATE_OLDEST -> list.reversed()
                    }
                }
        }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), presetTeams)
    private fun updateLastUpdatedText() {
        viewModelScope.launch {
            val timestamp = repository.getLastUpdateTime()
            val text = if (timestamp != null && timestamp > 0) {
                formatRelativeTime(timestamp)
            } else {
                "Данные не загружались"
            }
            _uiState.update { it.copy(lastUpdatedText = text) }
        }
    }

    private fun formatRelativeTime(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp
        return when {
            diff < 60_000 -> "Только что"
            diff < 3_600_000 -> "${diff / 60_000} мин назад"
            diff < 86_400_000 -> "${diff / 3_600_000} ч назад"
            else -> SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(timestamp))
        }
    }

    private fun updateUiState() {
        _uiState.update {
            it.copy(
                playerSlots = playerSlots,
                presetTeams = presetTeams,
                currentMode = currentMode,
                selectedPresetName = selectedPresetName,
                selectedChallengeId = selectedChallengeId,
                canStartBattle = enemyTeam.isNotEmpty(),
                filter = _filterFlow.value
            )
        }
    }

    fun showProfileDialog() {
        _uiState.update { it.copy(showProfileDialog = true) }
    }

    fun hideProfileDialog() {
        _uiState.update { it.copy(showProfileDialog = false) }
    }

    fun setProfile(profileId: Long, nickname: String) {
        activeProfileId = profileId
        _profileStatsId.value = profileId
        _uiState.update { it.copy(nickname = nickname) }
        loadProfilePreset(profileId)
    }

    private fun loadProfilePreset(profileId: Long) {
        viewModelScope.launch {
            profileRepository.getProfileWithPreset(profileId).collect { profileWithPreset ->
                val preset = profileWithPreset?.activePreset
                if (preset != null) {
                    playerSlots = listOf(
                        HeroSlot(preset.member1Type, preset.member1Name),
                        HeroSlot(preset.member2Type, preset.member2Name),
                        HeroSlot(preset.member3Type, preset.member3Name)
                    )
                }
                updateUiState()
            }
        }
    }

    fun saveProfilePreset() {
        val profileId = activeProfileId ?: return
        if (playerSlots.size < 3) return
        viewModelScope.launch {
            profileRepository.saveActivePreset(
                profileId = profileId,
                name = "Текущий отряд",
                members = playerSlots.map { it.type to it.name }
            )
            _snackbarEvents.send("Отряд сохранён!")
        }

    }

    fun logout() {
        activeProfileId = null
        _profileStatsId.value = null
        _uiState.update {
            it.copy(
                nickname = null,
                showProfileDialog = false,
                profileStats = null,
                playerSlots = listOf(
                    HeroSlot("Archer", NameGenerator.generateArcherName()),
                    HeroSlot("Warrior", NameGenerator.generateWarriorName()),
                    HeroSlot("Mage", NameGenerator.generateMageName())
                )
            )
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setSortType(sort: SortType) {
        _sortType.value = sort
        _uiState.update { it.copy(sortType = sort) }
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

    fun showSettingsDialog() { _uiState.update { it.copy(showSettingsDialog = true) } }
    fun hideSettingsDialog() { _uiState.update { it.copy(showSettingsDialog = false) } }

    fun applyFilter(newFilter: ChallengeFilter) {
        _filterFlow.value = newFilter

        if (newFilter == ChallengeFilter.LOCAL && currentMode == BattleMode.NETWORK) {
            currentMode = BattleMode.LOCAL
            enemyTeam = emptyList()
        }
        if ((newFilter == ChallengeFilter.REGULAR || newFilter == ChallengeFilter.BOSS)
            && currentMode == BattleMode.LOCAL) {
            currentMode = BattleMode.NETWORK
            enemyTeam = emptyList()
        }

        updateUiState()
    }

    fun switchMode(mode: BattleMode) {
        if (currentMode != mode) {
            currentMode = mode
            enemyTeam = emptyList()
            selectedPresetName = null
            selectedChallengeId = null
            _uiState.update { it.copy(selectedFavoriteTeamId = null) }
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
        selectedPresetName = null
        _uiState.update { it.copy(selectedFavoriteTeamId = null) }
        updateUiState()
    }

    fun selectPresetTeam(preset: TeamConfig) {
        selectedPresetName = preset.name
        selectedChallengeId = null
        enemyTeam = preset.members
        _uiState.update {
            it.copy(
                selectedFavoriteTeamId = null
            )
        }
        updateUiState()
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
        _uiState.update { it.copy(selectedFavoriteTeamId = team.id) }
        updateUiState()
    }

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