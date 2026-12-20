package com.example.lab1.ui.battle

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun BattleRoute(
    viewModel: BattleViewModel = hiltViewModel(),
    playerTeam: List<Pair<String, String?>>,
    enemyTeam: List<Pair<String, String?>>,
    profileId: Long?,
    onBattleEnd: () -> Unit
) {

    LaunchedEffect(profileId) {
        viewModel.setProfileId(profileId)
    }

    LaunchedEffect(playerTeam, enemyTeam) {
        viewModel.startBattle(playerTeam, enemyTeam)
    }

    BattleScreen(
        state = viewModel.state,
        onAttackClick = { viewModel.attack() },
        onDefendClick = { viewModel.defend() },
        onSpecClick = { viewModel.spec() },
        onSwitchHeroClick = { viewModel.switchHero() },
        onShowTeam1Details = { viewModel.showTeam1Details() },
        onShowTeam2Details = { viewModel.showTeam2Details() },
        onHideTeam1Details = { viewModel.hideTeam1Details() },
        onHideTeam2Details = { viewModel.hideTeam2Details() },
        onRestartClick = {
            viewModel.restart()
            onBattleEnd()
        }
    )
}