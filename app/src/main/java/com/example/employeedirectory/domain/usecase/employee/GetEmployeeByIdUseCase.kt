package com.example.employeedirectory.domain.usecase.employee

import com.example.employeedirectory.domain.entity.Employee
import com.example.employeedirectory.domain.repository.EmployeeRepository
import javax.inject.Inject

class GetEmployeeByIdUseCase @Inject constructor(
    private val employeeRepository: EmployeeRepository
) {
    suspend operator fun invoke(id: String): Employee {
        return employeeRepository.getEmployeeById(id)
    }
}