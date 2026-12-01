package com.simak.voenapp.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.documentDraftDataStore by preferencesDataStore(name = "document_draft")

class DocumentDraftStore(private val context: Context) {
    val draft: Flow<Map<String, String>> = context.documentDraftDataStore.data.map { preferences ->
        decode(preferences[DRAFT_KEY])
    }

    suspend fun loadDraft(): Map<String, String> = draft.first()

    suspend fun saveDraft(values: Map<String, String>) {
        context.documentDraftDataStore.edit { preferences ->
            preferences[DRAFT_KEY] = JSONObject().apply {
                values.entries.take(MAX_FIELDS).forEach { (key, value) ->
                    put(key.take(MAX_KEY_LENGTH), value.take(MAX_VALUE_LENGTH))
                }
            }.toString()
        }
    }

    suspend fun clearDraft() {
        context.documentDraftDataStore.edit { it.remove(DRAFT_KEY) }
    }

    private fun decode(raw: String?): Map<String, String> = runCatching {
        if (raw.isNullOrBlank()) return emptyMap()
        val json = JSONObject(raw)
        buildMap {
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next().take(MAX_KEY_LENGTH)
                put(key, json.optString(key).take(MAX_VALUE_LENGTH))
            }
        }
    }.getOrDefault(emptyMap())

    companion object {
        private val DRAFT_KEY = stringPreferencesKey("document_draft")
        private const val MAX_FIELDS = 300
        private const val MAX_KEY_LENGTH = 80
        private const val MAX_VALUE_LENGTH = 5_000
    }
}
