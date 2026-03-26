package com.example.employeedirectory.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [EmployeeDbModule::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun employeeDao(): EmployeeDao
}