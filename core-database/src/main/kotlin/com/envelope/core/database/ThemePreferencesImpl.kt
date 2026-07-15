package com.envelope.core.database

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import com.envelope.core.domain.ThemeMode
import com.envelope.core.domain.ThemePreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.userPreferencesDataStore: DataStore<UserPreferences> by dataStore(
    fileName = "user_preferences.json",
    serializer = UserPreferencesSerializer
)

@Singleton
class ThemePreferencesImpl @Inject constructor(
    private val dataStore: DataStore<UserPreferences>
) : ThemePreferences {

    override val themeMode: Flow<ThemeMode> = dataStore.data
        .map { it.theme }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.updateData { it.copy(theme = mode) }
    }
}
