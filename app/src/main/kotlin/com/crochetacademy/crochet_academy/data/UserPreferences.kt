package com.crochetacademy.crochet_academy.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "studio_preferences")

class UserPreferences(private val context: Context) {
    private val languageKey = stringPreferencesKey("language_code")

    val language: Flow<String> = context.dataStore.data.map { preferences ->
        val code = preferences[languageKey]
        if (code == "fr") "fr" else "en"
    }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { preferences ->
            preferences[languageKey] = if (code == "fr") "fr" else "en"
        }
    }
}
