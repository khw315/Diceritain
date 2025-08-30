package khw315.diceritain.data.local.pref

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import khw315.diceritain.data.local.pref.UserPreference.Keys.TOKEN
import java.io.IOException
import java.util.Locale
import khw315.diceritain.data.remote.response.auth.LoginResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Application-wide DataStore instance used to persist app preferences
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * Lightweight session model that isn't tied to any remote response
 * structures.
 */
data class Session(
    val userId: String = "",
    val name: String = "",
    val token: String = ""
) {
}

class UserPreference private constructor(
    private val dataStore: DataStore<Preferences>
) {

    /**
     * Safely expose the preferences stream:
     * - IOExceptions produce empty preferences
     * - Any other exception is propagated
     */
    private val prefsFlow: Flow<Preferences> =
        dataStore.data
            .catch { e ->
                if (e is IOException) emit(emptyPreferences()) else throw e
            }

    suspend fun getToken(): String {
        return dataStore.data.map { preferences ->
            preferences[TOKEN] ?: ""
        }.first()
    }

    /** Public flows for observing preference values */
    val sessionFlow: Flow<Session> =
        prefsFlow
            .map { p ->
                Session(
                    userId = p[Keys.USER_ID].orEmpty(),
                    name = p[Keys.USER_NAME].orEmpty(),
                    token = p[Keys.TOKEN].orEmpty()
                )
            }
            .distinctUntilChanged()

    val isLoggedInFlow: Flow<Boolean> =
        prefsFlow
            .map { p -> p[Keys.IS_LOGIN] ?: false }
            .distinctUntilChanged()

    val darkModeFlow: Flow<Boolean> =
        prefsFlow
            .map { p -> p[Keys.DARK_MODE] ?: false }
            .distinctUntilChanged()

    val languageFlow: Flow<String> =
        prefsFlow
            .map { p -> p[Keys.LANGUAGE] ?: Locale.getDefault().language.lowercase(Locale.ROOT) }
            .distinctUntilChanged()

    /** Legacy-style APIs retained for backward compatibility */
    suspend fun saveSession(user: LoginResult) {
        dataStore.edit { preferences ->
            preferences[Keys.USER_ID] = user.userId
            preferences[Keys.USER_NAME] = user.name
            preferences[Keys.TOKEN] = user.token
            preferences[Keys.IS_LOGIN] = true
        }
    }

    fun getSession(): Flow<LoginResult> =
        sessionFlow.map { s ->
            LoginResult(
                userId = s.userId,
                name = s.name,
                token = s.token
            )
        }

    fun isUserLoggedIn(): Flow<Boolean> = isLoggedInFlow

    suspend fun logout() = clearSession()

    /** Modern API with clearer naming */
    suspend fun clearSession() {
        dataStore.edit { p ->
            p.remove(Keys.USER_ID)
            p.remove(Keys.USER_NAME)
            p.remove(Keys.TOKEN)
            p.remove(Keys.IS_LOGIN)
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    fun getDarkMode(): Flow<Boolean> = darkModeFlow

    suspend fun setLanguage(code: String) {
        dataStore.edit { it[Keys.LANGUAGE] = code.lowercase(Locale.ROOT) }
    }

    fun getLanguage(): Flow<String> = languageFlow

    private object Keys {
        val USER_ID = stringPreferencesKey("user_id")
        val USER_NAME = stringPreferencesKey("user_name")
        val TOKEN = stringPreferencesKey("token")
        val IS_LOGIN = booleanPreferencesKey("is_login")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LANGUAGE = stringPreferencesKey("language")
    }

    companion object {
        @Volatile
        private var INSTANCE: UserPreference? = null

        fun getInstance(dataStore: DataStore<Preferences>): UserPreference {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: UserPreference(dataStore).also { INSTANCE = it }
            }
        }
    }
}