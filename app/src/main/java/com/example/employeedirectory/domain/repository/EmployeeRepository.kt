package com.example.employeedirectory.domain.repository

import com.example.employeedirectory.domain.entity.Employee
import kotlinx.coroutines.flow.Flow

interface EmployeeRepository {
    suspend fun refresh()

    suspend fun getAllEmployees(): Flow<List<Employee>>

    fun searchEmployees(query: String): Flow<List<Employee>>

    fun getEmployeesByDepartment(department: String): Flow<List<Employee>>

    fun getFilterDepartments(): Flow<List<String>>
    suspend fun getEmployeeById(id: String): Employee
}