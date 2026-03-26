package com.example.employeedirectory.domain.repository

interface AuthRepository {

    suspend fun login(email: String, password: String)

    fun logout()

    fun isUserLoggedIn(): Boolean
}