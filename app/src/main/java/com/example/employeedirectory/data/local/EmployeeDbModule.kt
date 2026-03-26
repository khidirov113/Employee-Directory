package com.example.employeedirectory.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "employee"
)
data class EmployeeDbModule(
    @PrimaryKey
    val id: String,
    val firstName : String,
    val lastName: String,
    val email: String,
    val phone: String,
    val department: String,
    val position: String,
    val image: String
)