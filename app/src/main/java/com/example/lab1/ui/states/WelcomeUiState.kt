package com.example.lab1.ui.states

data class WelcomeUiState(
    val nickname: String = "",
    val isLoading: Boolean = false,
    val isRegistering: Boolean = false,
    val error: String? = null,
    val loggedInProfileId: Long? = null,
    val loggedInNickname: String? = null
)