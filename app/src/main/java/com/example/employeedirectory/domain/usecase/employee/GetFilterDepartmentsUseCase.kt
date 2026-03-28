package com.example.employeedirectory.domain.usecase.employee

import com.example.employeedirectory.domain.repository.EmployeeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFilterDepartmentsUseCase @Inject constructor(
    private val employeeRepository: EmployeeRepository
) {
    operator fun invoke(): Flow<List<String>> {
        return employeeRepository.getFilterDepartments()
    }
}