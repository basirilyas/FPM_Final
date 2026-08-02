package com.nhmp.fpm

import android.content.Context
import androidx.room.Room
import com.nhmp.fpm.ai.GeminiService
import com.nhmp.fpm.data.AuthStore
import com.nhmp.fpm.data.IncidentRepository
import com.nhmp.fpm.data.db.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Tiny manual DI container — keeps the app single-module and dependency-light. */
object ServiceLocator {

    private lateinit var app: Context

    val database: AppDatabase by lazy {
        Room.databaseBuilder(app, AppDatabase::class.java, "fpm.db")
            .fallbackToDestructiveMigration()
            .build()
    }

    val repository: IncidentRepository by lazy {
        IncidentRepository(database.incidentDao(), CoroutineScope(SupervisorJob() + Dispatchers.IO))
    }

    val authStore: AuthStore by lazy { AuthStore(app) }

    val gemini: GeminiService by lazy { GeminiService(BuildConfig.GEMINI_API_KEY) }

    fun init(context: Context) {
        if (!::app.isInitialized) {
            app = context.applicationContext
            repository.seedDemoData()
        }
    }
}
