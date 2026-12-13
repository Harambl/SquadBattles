package com.example.lab1.ui.welcome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab1.data.ProfileRepository
import com.example.lab1.ui.states.WelcomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WelcomeViewModel @Inject constructor(
    private val repository: ProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WelcomeUiState())
    val uiState: StateFlow<WelcomeUiState> = _uiState.asStateFlow()

    fun setNickname(value: String) {
        _uiState.update { it.copy(nickname = value, error = null) }
    }

    fun reset() {
        _uiState.value = WelcomeUiState()
    }

    fun toggleMode() {
        _uiState.update { it.copy(isRegistering = !it.isRegistering, error = null) }
    }

    fun submit() {
        val state = _uiState.value
        if (state.nickname.isBlank()) {
            _uiState.update { it.copy(error = "Введите никнейм") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            if (state.isRegistering) {
                val result = repository.registerProfile(state.nickname)
                result.fold(
                    onSuccess = { profileId ->
                        _uiState.update {
                            it.copy(isLoading = false, loggedInProfileId = profileId, loggedInNickname = state.nickname)
                        }
                    },
                    onFailure = { e ->
                        _uiState.update {
                            it.copy(isLoading = false, error = e.message ?: "Ошибка регистрации")
                        }
                    }
                )
            } else {
                val profile = repository.loginByNickname(state.nickname)
                if (profile != null) {
                    _uiState.update {
                        it.copy(isLoading = false, loggedInProfileId = profile.id, loggedInNickname = state.nickname)
                    }
                } else {
                    _uiState.update {
                        it.copy(isLoading = false, error = "Пользователь не найден. Проверьте никнейм или зарегистрируйтесь.")
                    }
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}

private fun <T> MutableStateFlow<T>.update(transform: (T) -> T) {
    value = transform(value)
}