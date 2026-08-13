package com.koasac.flowra.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.koasac.flowra.domain.model.TaskFilter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * DataStore-backed preferences. Only stores the user's preferred theme mode
 * (system/light/dark) and the last selected list filter. Nothing personal.
 */
private val Context.dataStore by preferencesDataStore(name = "flowra_prefs")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val FILTER = stringPreferencesKey("task_filter")
    }

    val themeMode: Flow<ThemeMode> = context.dataStore.data.map { prefs ->
        runCatching { ThemeMode.valueOf(prefs[Keys.THEME] ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
    }

    val taskFilter: Flow<TaskFilter> = context.dataStore.data.map { prefs ->
        runCatching { TaskFilter.valueOf(prefs[Keys.FILTER] ?: TaskFilter.ALL.name) }
            .getOrDefault(TaskFilter.ALL)
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME] = mode.name }
    }

    suspend fun setTaskFilter(filter: TaskFilter) {
        context.dataStore.edit { it[Keys.FILTER] = filter.name }
    }
}
