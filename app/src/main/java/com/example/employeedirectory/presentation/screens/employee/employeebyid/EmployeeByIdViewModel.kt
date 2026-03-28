package com.example.employeedirectory.presentation.screens.employee.employeebyid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.employeedirectory.domain.entity.Employee
import com.example.employeedirectory.domain.usecase.employee.GetEmployeeByIdUseCase
import com.example.employeedirectory.presentation.screens.employee.employeelist.ScreenState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmployeeByIdViewModel @Inject constructor(
    private val getEmployeeByIdUseCase: GetEmployeeByIdUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<ScreenState>(ScreenState.Loading)
    val state = _state.asStateFlow()

    private val _employee = MutableStateFlow<Employee?>(null)
    val employee = _employee.asStateFlow()

    fun getEmployeeById(id: String) {
        viewModelScope.launch {
            _state.value = ScreenState.Loading
            runCatching {
                getEmployeeByIdUseCase(id)
            }.onSuccess {
                _employee.value = it
            }.onFailure {
                _state.value = ScreenState.Error("Ошибка загрузки данных")
            }
        }
    }
}