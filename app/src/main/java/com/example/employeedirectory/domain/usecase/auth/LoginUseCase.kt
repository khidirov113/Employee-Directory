package com.example.employeedirectory.domain.usecase.auth

import android.util.Patterns
import com.example.employeedirectory.domain.error.AppException
import com.example.employeedirectory.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String) {

        if (email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()){
            throw AppException.InvalidEmailException()
        }

        if (password.isBlank()){
            throw AppException.InvalidPasswordException()
        }
        authRepository.login(email, password)
    }
}