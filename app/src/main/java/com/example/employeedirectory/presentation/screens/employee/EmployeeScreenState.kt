package com.example.employeedirectory.presentation.screens.employee

sealed class EmployeeScreenState {
    object Loading : EmployeeScreenState()
    object Success : EmployeeScreenState()
    data class Error(val message: String) : EmployeeScreenState()
}