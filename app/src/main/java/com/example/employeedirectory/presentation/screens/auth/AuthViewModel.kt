package com.example.employeedirectory.presentation.screens.auth

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.employeedirectory.domain.error.AppException
import com.example.employeedirectory.domain.usecase.auth.LoginUseCase
import com.example.employeedirectory.domain.usecase.auth.LogoutUseCase
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var emailError by mutableStateOf<String?>(null)
    var passwordError by mutableStateOf<String?>(null)

    private val _authState = MutableStateFlow<AuthScreenState>(AuthScreenState.Loading)
    val authState: StateFlow<AuthScreenState> = _authState
    private val firebaseAuth = FirebaseAuth.getInstance()


    init {
        checkSession()
    }

    private fun checkSession() {
        viewModelScope.launch {
            if (firebaseAuth.currentUser != null) {
                _authState.value = AuthScreenState.Success
            } else {
                _authState.value = AuthScreenState.Initial
            }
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
        if (password.isBlank() || password.length < 6) {
            passwordError = "Обязательное поле"
            hasError = true
        }
        if (hasError) return

        _authState.value = AuthScreenState.Loading

        viewModelScope.launch {
            runCatching {
                loginUseCase(email, password)
            }.onSuccess {
                _authState.value = AuthScreenState.Success
            }.onFailure { exception ->
                when (exception) {
                    is AppException.NetworkException -> {
                        _authState.value = AuthScreenState.Error("Ошибка сети")
                    }

                    else -> {
                        _authState.value = AuthScreenState.Error("Неверный логин или пароль")
                    }
                }
            }
        }
    }

    fun resetState() {
        _authState.value = AuthScreenState.Initial
    }
}
