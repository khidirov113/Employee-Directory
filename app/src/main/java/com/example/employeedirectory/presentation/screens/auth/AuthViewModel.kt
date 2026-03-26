package com.example.employeedirectory.presentation.screens.auth

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.employeedirectory.domain.error.AppException
import com.example.employeedirectory.domain.usecase.auth.IsUserUseCase
import com.example.employeedirectory.domain.usecase.auth.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val isUserUseCase: IsUserUseCase,
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    var email by mutableStateOf("")
    var password by mutableStateOf("")

    var emailError by mutableStateOf<String?>(null)
    var passwordError by mutableStateOf<String?>(null)

    private val _authState = MutableStateFlow<AuthScreenState>(AuthScreenState.Initial)
    val authState: StateFlow<AuthScreenState> = _authState

    init {
        checkSession()
    }

    fun onEmailChanged(newValue: String) {
        email = newValue
        if (emailError != null) emailError = null
    }

    fun onPasswordChanged(newValue: String) {
        email = newValue
        if (passwordError != null) passwordError = null
    }

    private fun checkSession() {
        if (isUserUseCase()) {
            _authState.value = AuthScreenState.Success
        }
    }

    fun onLoginClicked() {
        var hasError = false
        if (email.isBlank()) {
            emailError = "Обязательное поле"
            hasError = true
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailError = "Некорректный формат email"
            hasError = true
        }
        if (password.isBlank()) {
            passwordError = "Обязательное поле"
            hasError = true
        }
        if (hasError) return

        _authState.value = AuthScreenState.Loading

        viewModelScope.launch {
            try {
                loginUseCase(email, password)
                _authState.value = AuthScreenState.Success
            } catch (e: AppException.NetworkException) {
                _authState.value = AuthScreenState.Error("Ошибка сети. Проверьте подключение")
            } catch (e: Exception) {
                _authState.value = AuthScreenState.Error("Ошибка авторизации: ${e.message}")
            }
        }
    }
}
