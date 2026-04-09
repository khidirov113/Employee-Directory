package com.example.employeedirectory.presentation.screens.employee.employeelist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.employeedirectory.domain.entity.Employee
import com.example.employeedirectory.domain.error.AppException
import com.example.employeedirectory.domain.usecase.auth.LogoutUseCase
import com.example.employeedirectory.domain.usecase.employee.GetAllEmployeeUseCase
import com.example.employeedirectory.domain.usecase.employee.GetEmployeeByDepartmentUseCase
import com.example.employeedirectory.domain.usecase.employee.GetFilterDepartmentsUseCase
import com.example.employeedirectory.domain.usecase.employee.RefreshUseCase
import com.example.employeedirectory.domain.usecase.employee.SearchEmployeeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EmployeeViewModel @Inject constructor(
    private val getAllEmployeeUseCase: GetAllEmployeeUseCase,
    private val getEmployeeByDepartmentUseCase: GetEmployeeByDepartmentUseCase,
    private val getFilterDepartmentsUseCase: GetFilterDepartmentsUseCase,
    private val searchEmployeeUseCase: SearchEmployeeUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val refreshUseCase: RefreshUseCase
) : ViewModel() {
    private val _screenState = MutableStateFlow<ScreenState>(ScreenState.Loading)
    val screenState = _screenState.asStateFlow()
    private val _employees = MutableStateFlow<List<Employee>>(emptyList())
    val employees = _employees.asStateFlow()
    private var searchJob: Job? = null
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _departments = MutableStateFlow<List<String>>(emptyList())
    val departments = _departments.asStateFlow()
    private val _selectedDepartment = MutableStateFlow<String?>(null)
    val selectedDepartment = _selectedDepartment.asStateFlow()

    init {
        viewModelScope.launch {
            loadData()
        }
        loadDepartments()
    }

    fun loadDepartments() {
        viewModelScope.launch {
            getFilterDepartmentsUseCase().collect { list ->
                _departments.value = list
            }
        }
    }

    fun selectDepartment(department: String?) {
        _selectedDepartment.value = department
        _searchQuery.value = ""

        if (department == null || department == "Все") {
            loadData()
            return
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _screenState.value = ScreenState.Loading
            runCatching {
                getEmployeeByDepartmentUseCase(department).collect { list ->
                    _employees.value = list
                    if (list.isEmpty()) {
                        _screenState.value = ScreenState.Empty
                    } else {
                        _screenState.value = ScreenState.Success(list)
                    }
                }
            }.onFailure {
                _screenState.value = ScreenState.Error("Ошибка сети")
            }
        }
    }

    fun loadData() {
        viewModelScope.launch {
            _screenState.value = ScreenState.Loading
            runCatching {
                getAllEmployeeUseCase().collect { list ->
                    _employees.value = list
                    if (list.isEmpty()) {
                        _screenState.value = ScreenState.Empty
                    } else {
                        _screenState.value = ScreenState.Success(list)
                    }
                }
            }.onFailure { exception ->
                when (exception) {
                    is AppException.NetworkException -> {
                        _screenState.value = ScreenState.Error("Ошибка сети")
                    }

                    else -> {
                        _screenState.value = ScreenState.Error("Неизвестная ошибка")
                    }
                }
            }
            viewModelScope.launch {
                _screenState.value = ScreenState.Loading
                try {
                    refreshUseCase()
                } catch (e: AppException.NetworkException) {
                    _screenState.value = ScreenState.Error("Ошибка сети")
                } catch (e: Exception) {
                    _screenState.value = ScreenState.Error("Неизвестная ошибка")
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _screenState.value = ScreenState.Loading
            runCatching {
                refreshUseCase()
            }.onFailure { exception ->
                when (exception) {
                    is AppException.NetworkException -> {
                        _screenState.value =
                            ScreenState.Error("Ошибка сети")
                    }
                }
            }
        }
    }

    fun search(query: String) {

        _searchQuery.value = query

        if (query.isEmpty()) {
            val currentData = _selectedDepartment.value
            if (currentData == null || currentData == "Все") {
                viewModelScope.launch {
                    loadData()
                }
            } else {
                return
            }
        }
        searchJob?.cancel()

        searchJob = viewModelScope.launch {
            _screenState.value = ScreenState.Loading
            runCatching {
                searchEmployeeUseCase(query).collect { list ->
                    val currentDept = _selectedDepartment.value

                    val filterList = if (currentDept != null && currentDept != "Все") {
                        list.filter { it.department == currentDept }
                    } else {
                        list
                    }

                    _employees.value = filterList
                    if (list.isEmpty()) {
                        _screenState.value = ScreenState.Empty
                    } else {
                        _screenState.value = ScreenState.Success(list)
                    }
                }
            }.onFailure { exeption ->
                when (exeption) {
                    is AppException.NetworkException -> {
                        _screenState.value =
                            ScreenState.Error("Ошибка сети")
                    }

                    is AppException.EmptyResultException -> {
                        _screenState.value = ScreenState.Empty
                    }
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
        }
    }
}
