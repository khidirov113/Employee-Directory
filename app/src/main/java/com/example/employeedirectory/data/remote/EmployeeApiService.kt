package com.example.employeedirectory.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface EmployeeApiService {

    @GET("api/")
    suspend fun getEmployees(
        @Query("results") results: Int = 50,
        @Query("inc") include: String = "name,email,login,phone,picture",
    ): EmployeeListResponseDto

}