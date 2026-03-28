package com.example.employeedirectory.domain.usecase.employee

import com.example.employeedirectory.domain.repository.EmployeeRepository
import javax.inject.Inject

class RefreshUseCase @Inject constructor(
    private val employeeRepository: EmployeeRepository
) {
    suspend operator fun invoke() {
        employeeRepository.refresh()
    }

}