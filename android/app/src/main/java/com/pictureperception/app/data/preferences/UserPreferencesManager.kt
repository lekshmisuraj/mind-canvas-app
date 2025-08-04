package com.pictureperception.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

@Singleton
class UserPreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.dataStore
    
    companion object {
        val KEY_USER_ID = stringPreferencesKey("user_id")
        val KEY_USER_NAME = stringPreferencesKey("user_name")
        val KEY_USER_EMAIL = stringPreferencesKey("user_email")
        val KEY_SUBSCRIPTION_TIER = stringPreferencesKey("subscription_tier")
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val KEY_EVALUATION_COUNT = intPreferencesKey("evaluation_count")
        val KEY_LAST_EVALUATION_DATE = longPreferencesKey("last_evaluation_date")
    }
    
    suspend fun getUserId(): String {
        return dataStore.data.map { preferences ->
            preferences[KEY_USER_ID] ?: generateAndSaveUserId()
        }.first()
    }
    
    private suspend fun generateAndSaveUserId(): String {
        val userId = UUID.randomUUID().toString()
        dataStore.edit { preferences ->
            preferences[KEY_USER_ID] = userId
        }
        return userId
    }
    
    fun isOnboardingCompleted(): Flow<Boolean> {
        return dataStore.data.map { preferences ->
            preferences[KEY_ONBOARDING_COMPLETED] ?: false
        }
    }
    
    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_ONBOARDING_COMPLETED] = completed
        }
    }
    
    fun getEvaluationCount(): Flow<Int> {
        return dataStore.data.map { preferences ->
            preferences[KEY_EVALUATION_COUNT] ?: 0
        }
    }
    
    suspend fun incrementEvaluationCount() {
        dataStore.edit { preferences ->
            val currentCount = preferences[KEY_EVALUATION_COUNT] ?: 0
            preferences[KEY_EVALUATION_COUNT] = currentCount + 1
            preferences[KEY_LAST_EVALUATION_DATE] = System.currentTimeMillis()
        }
    }
    
    suspend fun clearUserData() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}