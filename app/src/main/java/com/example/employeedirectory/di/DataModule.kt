package com.example.employeedirectory.di

import android.content.Context
import androidx.room.Room
import com.example.employeedirectory.data.local.AppDatabase
import com.example.employeedirectory.data.local.EmployeeDao
import com.example.employeedirectory.data.remote.EmployeeApiService
import com.example.employeedirectory.data.repository.EmployeeRepositoryImpl
import com.example.employeedirectory.domain.repository.EmployeeRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Converter
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface DataModule {

    @Binds
    @Singleton
    fun bindEmployeeRepository(
        impl: EmployeeRepositoryImpl
    ): EmployeeRepository

    companion object {

        @Provides
        @Singleton
        fun provideJson(): Json {
            return Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            }
        }

        @Provides
        @Singleton
        fun provideConverterFactory(
            json: Json
        ): Converter.Factory {
            return json.asConverterFactory(
                "application/json".toMediaType()
            )
        }

        @Provides
        @Singleton
        fun provideRetrofit(
            converterFactory: Converter.Factory
        ): Retrofit {
            return Retrofit.Builder()
                .baseUrl("https://randomuser.me/")
                .addConverterFactory(converterFactory)
                .build()
        }

        @Provides
        @Singleton
        fun provideApiService(
            retrofit: Retrofit
        ): EmployeeApiService {
            return retrofit.create()
        }

        @Provides
        @Singleton
        fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
            return Room.databaseBuilder(
                context = context,
                klass = AppDatabase::class.java,
                name = "employee.db",
            ).build()
        }

        @Provides
        @Singleton
        fun provideEmployeeDao(
            database: AppDatabase
        ): EmployeeDao = database.employeeDao()
    }
}
