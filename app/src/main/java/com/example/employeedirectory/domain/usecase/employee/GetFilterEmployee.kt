package com.example.employeedirectory.domain.usecase.employee

import com.example.employeedirectory.domain.repository.EmployeeRepository
import javax.inject.Inject

class GetFilterEmployee @Inject constructor(
    private val employeeRepository: EmployeeRepository
) {
    operator fun invoke(positions: List<String>) = employeeRepository.getFilteredEmployee()
}