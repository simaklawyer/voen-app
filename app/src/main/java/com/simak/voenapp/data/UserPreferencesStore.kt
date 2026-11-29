package com.simak.voenapp.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray

private val Context.userPreferencesDataStore by preferencesDataStore(name = "user_preferences")

data class UserReadingState(
    val favorites: Set<String> = emptySet(),
    val history: List<String> = emptyList()
)

class UserPreferencesStore(private val context: Context) {
    val onboardingCompleted: Flow<Boolean> = context.userPreferencesDataStore.data.map { preferences ->
        preferences[ONBOARDING_COMPLETED_KEY] ?: false
    }

    val role: Flow<String> = context.userPreferencesDataStore.data.map { preferences ->
        preferences[USER_ROLE_KEY] ?: DEFAULT_ROLE
    }

    val state: Flow<UserReadingState> = context.userPreferencesDataStore.data.map { preferences ->
        UserReadingState(
            favorites = decodeIds(preferences[FAVORITES_KEY]).toSet(),
            history = decodeIds(preferences[HISTORY_KEY])
        )
    }

    suspend fun toggleFavorite(articleId: String) {
        context.userPreferencesDataStore.edit { preferences ->
            val favorites = decodeIds(preferences[FAVORITES_KEY]).toMutableSet()
            if (!favorites.add(articleId)) favorites.remove(articleId)
            preferences[FAVORITES_KEY] = encodeIds(favorites.toList())
        }
    }

    suspend fun recordRead(articleId: String) {
        context.userPreferencesDataStore.edit { preferences ->
            val history = listOf(articleId) + decodeIds(preferences[HISTORY_KEY]).filterNot { it == articleId }
            preferences[HISTORY_KEY] = encodeIds(history.take(MAX_HISTORY))
        }
    }

    suspend fun setRole(role: String) {
        val safeRole = role.takeIf { it in SUPPORTED_ROLES } ?: DEFAULT_ROLE
        context.userPreferencesDataStore.edit { preferences ->
            preferences[USER_ROLE_KEY] = safeRole
        }
    }

    suspend fun markOnboardingCompleted() {
        context.userPreferencesDataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED_KEY] = true
        }
    }

    companion object {
        private const val MAX_HISTORY = 30
        private val FAVORITES_KEY = stringPreferencesKey("favorite_article_ids")
        private val HISTORY_KEY = stringPreferencesKey("reading_history_ids")
        private val ONBOARDING_COMPLETED_KEY = booleanPreferencesKey("onboarding_completed")
        private val USER_ROLE_KEY = stringPreferencesKey("user_role")
        private const val DEFAULT_ROLE = "Военнослужащий"
        private val SUPPORTED_ROLES = setOf("Военнослужащий", "Член семьи", "Призывник")

        private fun encodeIds(ids: List<String>): String = JSONArray(ids).toString()

        private fun decodeIds(raw: String?): List<String> = runCatching {
            if (raw.isNullOrBlank()) return emptyList()
            val json = JSONArray(raw)
            buildList { for (index in 0 until json.length()) add(json.getString(index)) }
        }.getOrDefault(emptyList())
    }
}
