package com.example.lab1.ui.preparation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle


@Composable
fun PreparationRoute(
    viewModel: PreparationViewModel = hiltViewModel(),
    profileId: Long? = null,
    nickname: String? = null,
    onLogout: () -> Unit,
    onStartBattle: (List<Pair<String, String>>, List<Pair<String, String?>>) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val filter by viewModel.filter.collectAsState()
    val filteredChallenges by viewModel.filteredChallenges.collectAsState()
    val filteredFavorites by viewModel.filteredFavorites.collectAsState()
    val filteredPresets by viewModel.filteredPresets.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val sortType by viewModel.sortType.collectAsState()
    val profileStats by viewModel.profileStats.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.startAutoSync()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(profileId, nickname) {
        if (profileId != null && nickname != null) {
            viewModel.setProfile(profileId, nickname)
        }
    }

    if (viewModel.showTestModeDialog) {
        TestModeDialog(
            isTestModeEnabled = viewModel.testModeSettings.isTestMode,
            simulateNoNetwork = viewModel.testModeSettings.simulateNoNetwork,
            simulateServerError = viewModel.testModeSettings.simulateServerError,
            simulateSlowResponse = viewModel.testModeSettings.simulateSlowResponse,
            onDismiss = { viewModel.hideTestModeDialog() },
            onToggleTestMode = { viewModel.toggleTestMode() },
            onSetSimulateNoNetwork = { viewModel.setSimulateNoNetwork(it) },
            onSetSimulateServerError = { viewModel.setSimulateServerError(it) },
            onSetSimulateSlowResponse = { viewModel.setSimulateSlowResponse(it) },
            onResetSettings = { viewModel.resetTestModeSettings() }
        )
    }

    if (uiState.showSettingsDialog) {
        SettingsDialog(
            currentFilter = filter,
            currentSort = sortType,
            searchQuery = searchQuery,
            onDismiss = { viewModel.hideSettingsDialog() },
            onFilterSelected = { viewModel.applyFilter(it) },
            onSortSelected = { viewModel.setSortType(it) },
            onSearchQueryChanged = { viewModel.setSearchQuery(it) }
        )
    }

    if (uiState.showProfileDialog) {
        ProfileDialog(
            nickname = uiState.nickname,
            stats = profileStats,
            onDismiss = { viewModel.hideProfileDialog() },
            onLogout = {
                viewModel.logout()
                onLogout()
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        PreparationScreen(
            state = uiState.copy(
                filter = filter,
                favoriteTeams = filteredFavorites,
                challengesState = filteredChallenges,
                presetTeams = filteredPresets,
                searchQuery = searchQuery,
                profileStats = profileStats,
                sortType = sortType
            ),
            searchQuery = searchQuery,
            sortType = sortType,
            onSlotTypeChange = { index, type -> viewModel.updateSlotType(index, type) },
            onSlotNameChange = { index, name -> viewModel.updateSlotName(index, name) },
            onSlotNameRandomize = { index -> viewModel.randomizeSlotName(index) },
            onModeChange = { mode -> viewModel.switchMode(mode) },
            onPresetSelect = { index -> viewModel.selectPresetTeam(index) },
            onChallengeSelect = { challenge -> viewModel.selectChallenge(challenge) },
            onFavoriteSelect = { team -> viewModel.selectFavoriteTeam(team) },
            onToggleFavoriteChallenge = { challenge -> viewModel.toggleFavoriteChallenge(challenge) },
            onToggleFavoriteLocal = { name, members -> viewModel.toggleFavoriteLocalTeam(name, members) },
            onNetworkRetry = { viewModel.syncData() },
            onStartBattle = {
                onStartBattle(viewModel.getFinalPlayerTeam(), viewModel.enemyTeam)
            },
            onSyncClick = { viewModel.syncData() },
            onToggleTestMode = { viewModel.showTestModeDialog() },
            onOpenSettingsDialog = { viewModel.showSettingsDialog() },
            onOpenProfileDialog = { viewModel.showProfileDialog() },
            onSavePreset = { viewModel.saveProfilePreset() },
            onSearchQueryChange = { viewModel.setSearchQuery(it) },
            modifier = Modifier.padding(paddingValues)
        )
    }
}