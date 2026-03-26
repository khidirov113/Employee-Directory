package com.example.employeedirectory.domain.usecase.auth

import com.example.employeedirectory.domain.repository.AuthRepository
import javax.inject.Inject

class IsUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Boolean {
       return authRepository.isUserLoggedIn()
    }
}