package com.example.lab1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.lab1.navigation.BattleKey
import com.example.lab1.navigation.Navigator
import com.example.lab1.navigation.PreparationKey
import com.example.lab1.navigation.TeamMember
import com.example.lab1.navigation.WelcomeKey
import com.example.lab1.navigation.rememberNavigationState
import com.example.lab1.navigation.toEntries
import com.example.lab1.ui.battle.BattleRoute
import com.example.lab1.ui.preparation.PreparationRoute
import com.example.lab1.ui.welcome.WelcomeRoute
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { App_screen() }
    }
}

@Composable
fun App_screen() {
    var activeProfileId by remember { mutableStateOf<Long?>(null) }
    var activeNickname by remember { mutableStateOf<String?>(null) }

    val navigationState = rememberNavigationState(
        startRoute = if (activeProfileId != null) PreparationKey else WelcomeKey,
        topLevelRoutes = setOf(WelcomeKey, PreparationKey)
    )
    val navigator = remember { Navigator(navigationState) }

    val entryProvider = entryProvider {
        entry<WelcomeKey> {
            WelcomeRoute(
                onLoginSuccess = { profileId, nickname ->
                    activeProfileId = profileId
                    activeNickname = nickname
                    navigator.navigate(PreparationKey)
                }
            )
        }

        entry<PreparationKey> {
            PreparationRoute(
                profileId = activeProfileId,
                nickname = activeNickname,
                onLogout = {
                    activeProfileId = null
                    activeNickname = null
                    navigator.navigate(WelcomeKey)
                },
                onStartBattle = { playerTeam, enemyTeam ->
                    navigator.navigate(
                        BattleKey(
                            playerTeam = playerTeam.map { TeamMember(it.first, it.second) },
                            enemyTeam = enemyTeam.map { TeamMember(it.first, it.second ?: "") }
                        )
                    )
                }
            )
        }

        entry<BattleKey> { key ->
            BattleRoute(
                playerTeam = key.playerTeam.map { it.type to it.name },
                enemyTeam = key.enemyTeam.map { it.type to it.name },
                profileId = activeProfileId,
                onBattleEnd = { navigator.goBack() }
            )
        }
    }

    NavDisplay(
        entries = navigationState.toEntries(entryProvider),
        onBack = { navigator.goBack() }
    )
}