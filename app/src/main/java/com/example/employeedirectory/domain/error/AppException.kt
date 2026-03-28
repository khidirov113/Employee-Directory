package com.example.employeedirectory.domain.error

sealed class AppException(massage: String) : RuntimeException(massage) {
    class NetworkException : AppException("Не удается подключиться к интернету")

    class InvalidEmailException : AppException("Неверный email")
    class EmptyResultException : AppException("Нет результатов")
    class InvalidPasswordException : AppException("Неверный пароль")
}