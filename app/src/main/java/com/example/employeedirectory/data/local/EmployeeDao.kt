package com.example.employeedirectory.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EmployeeDao {

    @Query("SELECT * FROM employee")
    fun getAllEmployees(): Flow<List<EmployeeDbModule>>

    @Query("SELECT * FROM employee WHERE department = :department")
    fun getEmployeesByDepartment(department: String): Flow<List<EmployeeDbModule>>

    @Query("SELECT DISTINCT department FROM employee")
    fun getUniqueDepartments(): Flow<List<String>>

    @Query("SELECT * FROM employee WHERE firstName LIKE '%' || :query || '%' OR lastName LIKE '%' || :query || '%'")
    fun searchEmployees(query: String): Flow<List<EmployeeDbModule>>

    @Query("SELECT * FROM employee WHERE id = :id")
    suspend fun getEmployeeById(id: String): EmployeeDbModule

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun refresh(employee: List<EmployeeDbModule>)

    @Query("DELETE FROM employee")
    suspend fun clearAllEmployee()

}