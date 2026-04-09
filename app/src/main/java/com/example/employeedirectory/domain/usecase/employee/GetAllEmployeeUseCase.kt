package com.example.employeedirectory.domain.usecase.employee

import com.example.employeedirectory.domain.entity.Employee
import com.example.employeedirectory.domain.repository.EmployeeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllEmployeeUseCase @Inject constructor(
    private val employeeRepository: EmployeeRepository
) {
   suspend operator fun invoke(): Flow<List<Employee>> {
       return employeeRepository.getAllEmployees()
   }
}
