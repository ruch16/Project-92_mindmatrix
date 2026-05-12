package com.kaushalya.karnataka.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kaushalya.karnataka.data.db.entity.AppUser
import com.kaushalya.karnataka.data.db.entity.UserRole
import com.kaushalya.karnataka.data.repository.AuthRepository
import com.kaushalya.karnataka.data.repository.AuthResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ── UI state ──────────────────────────────────────────────────

data class AuthFormState(
    val name: String     = "",
    val email: String    = "",
    val phone: String    = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isSignUp: Boolean = true,     // toggle between Login / Sign Up

    // Validation errors
    val nameError: String?     = null,
    val emailError: String?    = null,
    val phoneError: String?    = null,
    val passwordError: String? = null,
    val confirmError: String?  = null
)

sealed class AuthUiState {
    data object Idle : AuthUiState()
    data object Loading : AuthUiState()
    data class Success(val user: AppUser) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _formState = MutableStateFlow(AuthFormState())
    val formState: StateFlow<AuthFormState> = _formState.asStateFlow()

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    // Session-aware flows
    val sessionUserId   = authRepository.sessionUserId
    val sessionRole     = authRepository.sessionRole
    val sessionUserName = authRepository.sessionUserName

    // ── Form field updates ────────────────────────────────────

    fun onNameChange(v: String)    = _formState.update { it.copy(name = v, nameError = null) }
    fun onEmailChange(v: String)   = _formState.update { it.copy(email = v, emailError = null) }
    fun onPhoneChange(v: String)   = _formState.update { it.copy(phone = v.filter(Char::isDigit).take(10), phoneError = null) }
    fun onPasswordChange(v: String)= _formState.update { it.copy(password = v, passwordError = null) }
    fun onConfirmChange(v: String) = _formState.update { it.copy(confirmPassword = v, confirmError = null) }
    fun toggleMode()               = _formState.update { it.copy(isSignUp = !it.isSignUp) }
    fun resetState()               { _uiState.value = AuthUiState.Idle }

    // ── Validation ────────────────────────────────────────────

    private fun validate(form: AuthFormState): Boolean {
        var valid = true
        val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        val passRegex  = Regex("^(?=.*[A-Z])(?=.*[0-9]).{8,}$")

        if (form.isSignUp) {
            if (form.name.trim().length < 2) {
                _formState.update { it.copy(nameError = "Enter your full name") }; valid = false
            }
            if (form.phone.length != 10) {
                _formState.update { it.copy(phoneError = "Enter a valid 10-digit mobile number") }; valid = false
            }
            if (form.confirmPassword != form.password) {
                _formState.update { it.copy(confirmError = "Passwords do not match") }; valid = false
            }
        }

        if (!emailRegex.matches(form.email)) {
            _formState.update { it.copy(emailError = "Enter a valid email address") }; valid = false
        }

        if (!passRegex.matches(form.password)) {
            _formState.update {
                it.copy(passwordError = "Min 8 chars, 1 uppercase letter, 1 number")
            }; valid = false
        }

        return valid
    }

    // ── Actions ───────────────────────────────────────────────

    fun submit(role: UserRole) {
        val form = _formState.value
        if (!validate(form)) return

        _uiState.value = AuthUiState.Loading
        viewModelScope.launch {
            val result = if (form.isSignUp) {
                authRepository.signUp(form.name, form.email, form.phone, form.password, role)
            } else {
                authRepository.login(form.email, form.password, role)
            }
            _uiState.value = when (result) {
                is AuthResult.Success -> AuthUiState.Success(result.user)
                is AuthResult.Error   -> AuthUiState.Error(result.message)
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.clearSession()
            _uiState.value = AuthUiState.Idle
            _formState.value = AuthFormState()
        }
    }
}
