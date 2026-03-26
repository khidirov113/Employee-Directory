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

    @Query("SELECT * FROM employee WHERE position IN (:positions)")
    fun getEmployeeByFilter(positions: List<String>): Flow<List<EmployeeDbModule>>

    @Query("SELECT * FROM employee WHERE id = :id")
    suspend fun getEmployeeById(id: String): EmployeeDbModule

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun refresh(employee: List<EmployeeDbModule>)

    @Query("DELETE FROM employee")
    suspend fun clearAllEmployee()

}