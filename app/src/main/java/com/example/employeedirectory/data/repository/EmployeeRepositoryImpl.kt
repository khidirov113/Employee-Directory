package com.example.employeedirectory.data.repository

import com.example.employeedirectory.data.local.EmployeeDao
import com.example.employeedirectory.data.mapper.mapDbModelToEntity
import com.example.employeedirectory.data.mapper.mapDtoToDbModel
import com.example.employeedirectory.data.remote.EmployeeApiService
import com.example.employeedirectory.domain.entity.Employee
import com.example.employeedirectory.domain.error.AppException
import com.example.employeedirectory.domain.repository.EmployeeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class EmployeeRepositoryImpl @Inject constructor(
    private val apiService: EmployeeApiService,
    private val employeeDao: EmployeeDao
) : EmployeeRepository {
    override suspend fun refresh() {
        try {
            val response = apiService.getEmployees()
            val dbModels = response.results.map {
                mapDtoToDbModel(it)
            }
            employeeDao.clearAllEmployee()
            employeeDao.refresh(dbModels)
        } catch (e: Exception) {
            throw AppException.NetworkException()
        }
    }

    override fun getAllEmployees(): Flow<List<Employee>> {
        return employeeDao.getAllEmployees().map { list ->
            list.map {
                mapDbModelToEntity(it)
            }
        }
    }

    override fun searchEmployees(query: String): Flow<List<Employee>> {
        return employeeDao.searchEmployees(query).map { list ->
            list.map { mapDbModelToEntity(it) }
        }
    }

    override fun getEmployeesByDepartment(department: String): Flow<List<Employee>> {
        return employeeDao.getEmployeesByDepartment(department).map { list ->
            list.map { mapDbModelToEntity(it) }
        }

    }

    override fun getFilterDepartments(): Flow<List<String>> {
        return employeeDao.getUniqueDepartments()
    }

    override suspend fun getEmployeeById(id: String): Employee {
        return try {
            val dbModule = employeeDao.getEmployeeById(id)
            mapDbModelToEntity(dbModule)
        } catch (e: Exception) {
            throw AppException.NetworkException()
        }
    }
}