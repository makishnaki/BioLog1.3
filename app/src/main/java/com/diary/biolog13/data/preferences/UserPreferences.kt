package com.diary.biolog13.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_settings")

data class UserProfile(
    val nickname: String,
    val age: String
)

class UserPreferences(private val context: Context) {

    companion object {
        private val NICKNAME_KEY = stringPreferencesKey("user_nickname")
        private val AGE_KEY = stringPreferencesKey("user_age")
    }

    val userProfileFlow: Flow<UserProfile> = context.dataStore.data.map { preferences ->
        UserProfile(
            nickname = preferences[NICKNAME_KEY] ?: "Пользователь",
            age = preferences[AGE_KEY] ?: ""
        )
    }

    suspend fun saveUserProfile(nickname: String, age: String) {
        val cleanName = nickname.trim().ifEmpty { "Пользователь" }
        val cleanAge = age.filter { it.isDigit() }.take(3)

        context.dataStore.edit { preferences ->
            preferences[NICKNAME_KEY] = cleanName
            preferences[AGE_KEY] = cleanAge
        }
    }
}
