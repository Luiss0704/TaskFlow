package com.lfgns.taskflow.data

import android.content.Context
import androidx.room3.ColumnTypeConverters
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver

@Database(
    entities = [MateriaEntity::class, TareaEntity::class],
    version = 1,
    exportSchema = false
)
@ColumnTypeConverters(Convertidores::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun materiaDao(): MateriaDao
    abstract fun tareaDao(): TareaDao
}

object BaseDeDatos {
    @Volatile
    private var instancia: AppDatabase? = null

    fun obtener(context: Context): AppDatabase =
        instancia ?: synchronized(this) {
            instancia ?: Room.databaseBuilder<AppDatabase>(
                context.applicationContext,
                "taskflow.db"
            )
                .setDriver(AndroidSQLiteDriver())
                .build()
                .also { instancia = it }
        }
}