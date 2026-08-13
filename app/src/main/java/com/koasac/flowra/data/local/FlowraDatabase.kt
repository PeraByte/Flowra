package com.koasac.flowra.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [TaskEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class FlowraDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile private var instance: FlowraDatabase? = null

        fun get(context: Context): FlowraDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FlowraDatabase::class.java,
                    "flowra_database",
                ).fallbackToDestructiveMigration().build().also { instance = it }
            }
    }
}
