package com.example

import android.app.Application
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.StatementRepository

class StatementApp : Application() {
    lateinit var database: AppDatabase
        private set

    lateinit var repository: StatementRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "statement_database"
        ).fallbackToDestructiveMigration().build()
        
        repository = StatementRepository(database.statementDao())
    }
}
