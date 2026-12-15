package com.simak.voenapp.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.caseDataStore by preferencesDataStore(name = "my_cases")

data class CaseRecord(
    val id: String,
    val title: String,
    val stage: Int,
    val startedOn: String,
    val note: String,
    val kasKnowledgeDate: String? = null
)

class CaseStore(private val context: Context) {
    val cases: Flow<List<CaseRecord>> = context.caseDataStore.data.map { decode(it[CASES_KEY]) }

    suspend fun add(title: String, stage: Int, startedOn: String, note: String, kasKnowledgeDate: String? = null) {
        context.caseDataStore.edit { prefs ->
            prefs[CASES_KEY] = encode(listOf(CaseRecord(UUID.randomUUID().toString(), title.take(120), stage.coerceIn(0, 6), startedOn.take(10), note.take(1000), kasKnowledgeDate?.take(10))) + decode(prefs[CASES_KEY]).take(49))
        }
    }
    suspend fun updateStage(id: String, stage: Int) = update(id) { it.copy(stage = stage.coerceIn(0, 6)) }
    suspend fun updateNote(id: String, note: String) = update(id) { it.copy(note = note.take(1000)) }
    suspend fun updateKasKnowledgeDate(id: String, date: String?) = update(id) {
        it.copy(kasKnowledgeDate = date?.take(10))
    }
    suspend fun delete(id: String) {
        context.caseDataStore.edit { prefs -> prefs[CASES_KEY] = encode(decode(prefs[CASES_KEY]).filterNot { it.id == id }) }
    }
    private suspend fun update(id: String, transform: (CaseRecord) -> CaseRecord) {
        context.caseDataStore.edit { prefs -> prefs[CASES_KEY] = encode(decode(prefs[CASES_KEY]).map { if (it.id == id) transform(it) else it }) }
    }
    private fun encode(items: List<CaseRecord>) = JSONArray().apply {
        items.forEach { item -> put(JSONObject().apply {
            put("id", item.id); put("title", item.title); put("stage", item.stage); put("startedOn", item.startedOn); put("note", item.note)
            put("kasKnowledgeDate", item.kasKnowledgeDate ?: "")
        }) }
    }.toString()
    private fun decode(raw: String?): List<CaseRecord> = runCatching {
        if (raw.isNullOrBlank()) return emptyList()
        val json = JSONArray(raw)
        buildList { for (i in 0 until json.length()) {
            val item = json.getJSONObject(i)
            add(CaseRecord(
                item.optString("id"),
                item.optString("title").take(120),
                item.optInt("stage").coerceIn(0, 6),
                item.optString("startedOn").take(10),
                item.optString("note").take(1000),
                item.optString("kasKnowledgeDate").takeIf { it.isNotBlank() }
            ))
        } }.take(50)
    }.getOrDefault(emptyList())
    companion object { private val CASES_KEY = stringPreferencesKey("case_records") }
}
