package com.example.employeedirectory.data.repository

import com.example.employeedirectory.data.local.EmployeeDao
import com.example.employeedirectory.data.mapper.mapDbModelToEntity
import com.example.employeedirectory.data.mapper.mapDtoToDbModel
import com.example.employeedirectory.data.remote.EmployeeApiService
import com.example.employeedirectory.domain.entity.Employee
import com.example.employeedirectory.domain.error.AppException
import com.example.employeedirectory.domain.repository.EmployeeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
class EmployeeRepositoryImpl @Inject constructor(
    private val apiService: EmployeeApiService,
    private val employeeDao: EmployeeDao
) : EmployeeRepository {

    override fun getFilteredEmployee(): Flow<List<String>> {
        return employeeDao.getAllEmployees().map { list ->
            list.map { it.position }.distinct().sorted()
        }
    }

    override fun searchEmployee(query: String): Flow<List<Employee>> {
        return employeeDao.getAllEmployees().map { list ->
            val mappedList = list.map { mapDbModelToEntity(it) }
            if (query.isBlank()) {
                mappedList
            } else {
                mappedList.filter { employee ->
                    val fulName = "${employee.firstName} ${employee.lastName}".lowercase()
                    fulName.contains(query.lowercase().trim())
                }
            }
        }
    }

    override suspend fun refresh() {
        try {
            val response = apiService.getEmployees()

            val dbModels = response.results.map { mapDtoToDbModel(it) }

            employeeDao.clearAllEmployee()
            employeeDao.refresh(dbModels)
        } catch (e: Exception) {
            throw AppException.NetworkException()
        }
    }

    override fun getEmployeeByFilter(positions: List<String>): Flow<List<Employee>> {
        val dbFlow = if (positions.isEmpty() || positions.contains("Все")) {
            employeeDao.getAllEmployees()
        } else {
            employeeDao.getEmployeeByFilter(positions)
        }

        return dbFlow.map { list ->
            list.map { mapDbModelToEntity(it) }
        }
    }


    override suspend fun getEmployeeById(id: String): Employee {
        val dbModel = employeeDao.getEmployeeById(id)
        return mapDbModelToEntity(dbModel)
    }
}