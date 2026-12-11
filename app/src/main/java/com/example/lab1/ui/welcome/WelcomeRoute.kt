package com.example.lab1.ui.welcome

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun WelcomeRoute(
    viewModel: WelcomeViewModel = hiltViewModel(),
    onLoginSuccess: (profileId: Long, nickname: String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.loggedInProfileId) {
        val profileId = uiState.loggedInProfileId
        val nickname = uiState.loggedInNickname
        if (profileId != null && nickname != null) {
            onLoginSuccess(profileId, nickname)
            viewModel.reset()
        }
    }

    WelcomeScreen(
        nickname = uiState.nickname,
        isRegistering = uiState.isRegistering,
        isLoading = uiState.isLoading,
        error = uiState.error,
        onNicknameChange = { viewModel.setNickname(it) },
        onSubmit = { viewModel.submit() },
        onToggleMode = { viewModel.toggleMode() }
    )
}