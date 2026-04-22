package com.rentdesk.app.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences>
        by preferencesDataStore(name = "rentdesk_session")

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val BROKER_ID    = stringPreferencesKey(Constants.PREF_BROKER_ID)
    private val BROKER_NAME  = stringPreferencesKey(Constants.PREF_BROKER_NAME)
    private val BROKER_EMAIL = stringPreferencesKey(Constants.PREF_BROKER_EMAIL)

    // ── Save session after login ──────────────────────────────────────────────
    suspend fun saveSession(brokerId: String, brokerName: String, brokerEmail: String) {
        context.dataStore.edit { prefs ->
            prefs[BROKER_ID]    = brokerId
            prefs[BROKER_NAME]  = brokerName
            prefs[BROKER_EMAIL] = brokerEmail
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }

    // ── Synchronous reads (safe for ViewModel init) ───────────────────────────
    fun getBrokerId(): String = runBlocking {
        context.dataStore.data.first()[BROKER_ID] ?: ""
    }

    fun getBrokerName(): String = runBlocking {
        context.dataStore.data.first()[BROKER_NAME] ?: "Broker"
    }

    fun getBrokerEmail(): String = runBlocking {
        context.dataStore.data.first()[BROKER_EMAIL] ?: ""
    }

    // ── Reactive flows ────────────────────────────────────────────────────────
    val brokerIdFlow: Flow<String> = context.dataStore.data.map {
        it[BROKER_ID] ?: ""
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map {
        !it[BROKER_ID].isNullOrBlank()
    }
}