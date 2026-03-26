package com.example.employeedirectory.presentation.screens.employee

import androidx.lifecycle.ViewModel
import com.example.employeedirectory.domain.usecase.auth.LogoutUseCase
import com.example.employeedirectory.domain.usecase.employee.GetEmployeeByFilterUseCase
import com.example.employeedirectory.domain.usecase.employee.GetEmployeeByIdUseCase
import com.example.employeedirectory.domain.usecase.employee.GetFilterEmployee
import com.example.employeedirectory.domain.usecase.employee.RefreshUseCase
import com.example.employeedirectory.domain.usecase.employee.SearchEmployeeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class EmployeeViewModel @Inject constructor(
    private val refreshUseCase: RefreshUseCase,
    private val getFilterEmployee: GetFilterEmployee,
    private val getEmployeeById: GetEmployeeByIdUseCase,
    private val getEmployeeByFilterUseCase: GetEmployeeByFilterUseCase,
    private val searchEmployee: SearchEmployeeUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    fun refresh() {

    }


}

