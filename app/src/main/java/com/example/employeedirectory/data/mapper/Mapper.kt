package com.example.employeedirectory.data.mapper

import com.example.employeedirectory.data.local.EmployeeDbModule
import com.example.employeedirectory.data.remote.EmployeeResponseDto
import com.example.employeedirectory.domain.entity.Employee

private val departments = listOf("IT", "HR", "Sales", "Marketing", "Finance")
private val positions =
    listOf(
        "Android Developer",
        "Backend Developer",
        "Frontend Developer",
        "HR Manager",
        "Manager",
        "QA Engineer"
    )

fun mapDtoToDbModel(dto: EmployeeResponseDto): EmployeeDbModule {
    return EmployeeDbModule(
        id = dto.login.id,
        firstName = dto.name.firstName,
        lastName = dto.name.lastName,
        email = dto.email,
        phone = dto.phone,
        department = departments.random(),
        position = positions.random(),
        image = dto.image.image ?: ""
    )
}

fun mapDbModelToEntity(dbModel: EmployeeDbModule): Employee {
    return Employee(
        id = dbModel.id,
        firstName = dbModel.firstName,
        lastName = dbModel.lastName,
        email = dbModel.email,
        phone = dbModel.phone,
        department = dbModel.department,
        position = dbModel.position,
        image = dbModel.image
    )
}