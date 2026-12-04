package com.example.lab1.ui.preparation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.lab1.network.Challenge
import com.example.lab1.network.ChallengeMember
import com.example.lab1.network.ChallengeType
import com.example.lab1.network.NetworkResult

@Composable
fun PreparationRoute(
    viewModel: PreparationViewModel = hiltViewModel(),
    onStartBattle: (List<Pair<String, String>>, List<Pair<String, String?>>) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val challengesFromDb by viewModel.challengesFromDb.collectAsState()
    val favoriteTeams by viewModel.favoriteTeamsState.collectAsState()

    val challengesMapped: List<Challenge> = challengesFromDb.map { entity ->
        Challenge(
            id = entity.challenge.id,
            name = entity.challenge.name,
            type = ChallengeType.valueOf(entity.challenge.type),
            description = entity.challenge.description,
            members = entity.members.map { member ->
                ChallengeMember(
                    heroClass = member.heroClass,
                    name = member.name
                )
            }
        )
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

    PreparationScreen(
        state = uiState.copy(
            challengesState = NetworkResult.Success(challengesMapped),
            favoriteTeams = favoriteTeams
        ),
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
        onToggleTestMode = { viewModel.showTestModeDialog() }
    )
}