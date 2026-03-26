package com.example.employeedirectory.domain.repository

import com.example.employeedirectory.domain.entity.Employee
import kotlinx.coroutines.flow.Flow

interface EmployeeRepository {
    fun getFilteredEmployee(): Flow<List<String>>
    suspend fun refresh()
    fun getEmployeeByFilter(positions: List<String>): Flow<List<Employee>>
    fun searchEmployee(query: String): Flow<List<Employee>>
    suspend fun getEmployeeById(id: String): Employee
}