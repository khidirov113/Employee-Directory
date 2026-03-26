package com.example.employeedirectory.domain.usecase.employee

import com.example.employeedirectory.domain.entity.Employee
import com.example.employeedirectory.domain.repository.EmployeeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetEmployeeByFilterUseCase @Inject constructor(
    private val employeeRepository: EmployeeRepository
) {
    operator fun invoke(positions: List<String>) : Flow<List<Employee>> {
        return employeeRepository.getEmployeeByFilter(positions)
    }
}