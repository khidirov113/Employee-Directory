package com.example.employeedirectory.presentation.screens.employee.employeelist

import com.example.employeedirectory.domain.entity.Employee

sealed class ScreenState {
    object Empty : ScreenState()
    data class Success(val data: List<Employee>) : ScreenState()
    object Loading : ScreenState()
    data class Error(val message: String) : ScreenState()
}