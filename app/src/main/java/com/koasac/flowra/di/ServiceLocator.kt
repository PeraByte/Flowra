package com.koasac.flowra.di

import android.content.Context
import com.koasac.flowra.data.local.FlowraDatabase
import com.koasac.flowra.data.preferences.PreferencesRepository
import com.koasac.flowra.data.repository.TaskRepository

/**
 * Tiny manual DI container. Keeps the project Hilt-free while still allowing
 * ViewModels to be constructed from a single canonical place.
 */
object ServiceLocator {

    @Volatile private var taskRepo: TaskRepository? = null
    @Volatile private var prefsRepo: PreferencesRepository? = null

    fun taskRepository(context: Context): TaskRepository =
        taskRepo ?: synchronized(this) {
            taskRepo ?: TaskRepository(FlowraDatabase.get(context).taskDao())
                .also { taskRepo = it }
        }

    fun preferencesRepository(context: Context): PreferencesRepository =
        prefsRepo ?: synchronized(this) {
            prefsRepo ?: PreferencesRepository(context.applicationContext)
                .also { prefsRepo = it }
        }
}
