package com.nhmp.fpm.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nhmp.fpm.data.AuthStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class AuthUiState(
    val hasAccount: Boolean = false,
    val officerId: String = "",
    val passcode: String = "",
    val busy: Boolean = false,
    val error: String? = null
)

class AuthViewModel(private val auth: AuthStore) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state

    init {
        viewModelScope.launch { _state.value = _state.value.copy(hasAccount = auth.session.first().onboarded) }
    }

    fun onIdChange(v: String) { _state.value = _state.value.copy(officerId = v, error = null) }
    fun onPassChange(v: String) { _state.value = _state.value.copy(passcode = v, error = null) }

    fun submit(isRegister: Boolean) {
        val s = _state.value
        when {
            s.officerId.isBlank() -> _state.value = s.copy(error = "Enter your Officer ID (e.g. SEW-0123)")
            s.passcode.length < 4 -> _state.value = s.copy(error = "Passcode must be at least 4 characters")
            else -> {
                _state.value = s.copy(busy = true, error = null)
                viewModelScope.launch {
                    if (isRegister) {
                        auth.createAccount(s.officerId, s.passcode)
                    } else {
                        val ok = auth.login(s.officerId, s.passcode)
                        if (!ok) _state.value = _state.value.copy(error = "Invalid Officer ID or passcode")
                    }
                    _state.value = _state.value.copy(busy = false)
                }
            }
        }
    }
}
