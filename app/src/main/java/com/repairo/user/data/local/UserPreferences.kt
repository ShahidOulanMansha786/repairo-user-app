package com.repairo.user.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val JWT_TOKEN = stringPreferencesKey("jwt_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_ROLE = stringPreferencesKey("user_role")
        val USER_ID = stringPreferencesKey("user_id")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_STATUS = stringPreferencesKey("user_status")
    }

    val jwtToken: Flow<String?> = context.dataStore.data.map { it[JWT_TOKEN] }
    val refreshToken: Flow<String?> = context.dataStore.data.map { it[REFRESH_TOKEN] }
    val userRole: Flow<String?> = context.dataStore.data.map { it[USER_ROLE] }
    val userId: Flow<String?> = context.dataStore.data.map { it[USER_ID] }
    val userEmail: Flow<String?> = context.dataStore.data.map { it[USER_EMAIL] }
    val userStatus: Flow<String?> = context.dataStore.data.map { it[USER_STATUS] }

    suspend fun saveTokens(jwt: String, refresh: String) {
        context.dataStore.edit {
            it[JWT_TOKEN] = jwt
            it[REFRESH_TOKEN] = refresh
        }
    }

    suspend fun saveUserInfo(userId: String, role: String, email: String, status: String) {
        context.dataStore.edit {
            it[USER_ID] = userId
            it[USER_ROLE] = role
            it[USER_EMAIL] = email
            it[USER_STATUS] = status
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}