package com.simak.voenapp.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.simak.voenapp.data.model.DiagramEdge
import com.simak.voenapp.data.model.NoteNode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.boardDataStore by preferencesDataStore(name = "notes_board")

data class BoardSnapshot(
    val nodes: List<NoteNode>,
    val edges: List<DiagramEdge>,
    val scale: Float,
    val panX: Float,
    val panY: Float
) {
    companion object {
        fun defaults() = BoardSnapshot(
            nodes = listOf(
                NoteNode("start", "Ситуация", "Зафиксируйте вопрос", 32f, 170f, "gold"),
                NoteNode("action", "Действие", "Соберите документы", 210f, 110f),
                NoteNode("result", "Результат", "Проверьте ответ", 388f, 220f, "blue")
            ),
            edges = listOf(DiagramEdge("start", "action"), DiagramEdge("action", "result")),
            scale = 1f,
            panX = 0f,
            panY = 0f
        )
    }
}

class BoardStore(private val context: Context) {
    val snapshots: Flow<BoardSnapshot> = context.boardDataStore.data.map { preferences ->
        BoardSnapshot(
            nodes = decodeNodes(preferences[NODES_KEY]),
            edges = decodeEdges(preferences[EDGES_KEY]),
            scale = preferences[SCALE_KEY] ?: 1f,
            panX = preferences[PAN_X_KEY] ?: 0f,
            panY = preferences[PAN_Y_KEY] ?: 0f
        ).let { saved ->
            if (preferences[INITIALIZED_KEY] != true) {
                BoardSnapshot.defaults()
            } else {
                val nodeIds = saved.nodes.map { it.id }.toSet()
                saved.copy(
                    edges = saved.edges
                        .asSequence()
                        .filter { it.from in nodeIds && it.to in nodeIds && it.from != it.to }
                        .distinct()
                        .toList(),
                    scale = saved.scale.takeIf { it.isFinite() }?.coerceIn(0.55f, 2.4f) ?: 1f,
                    panX = saved.panX.takeIf { it.isFinite() }?.coerceIn(-5000f, 5000f) ?: 0f,
                    panY = saved.panY.takeIf { it.isFinite() }?.coerceIn(-5000f, 5000f) ?: 0f
                )
            }
        }
    }

    suspend fun save(snapshot: BoardSnapshot) {
        val safeNodes = snapshot.nodes.take(MAX_NODES).map { node ->
            node.copy(
                title = node.title.take(MAX_TITLE_LENGTH),
                text = node.text.take(MAX_TEXT_LENGTH),
                x = node.x.takeIf { it.isFinite() }?.coerceIn(-MAX_COORDINATE, MAX_COORDINATE) ?: 0f,
                y = node.y.takeIf { it.isFinite() }?.coerceIn(-MAX_COORDINATE, MAX_COORDINATE) ?: 0f
            )
        }
        val nodeIds = safeNodes.map { it.id }.toSet()
        val safeEdges = snapshot.edges
            .asSequence()
            .filter { it.from in nodeIds && it.to in nodeIds && it.from != it.to }
            .distinct()
            .take(MAX_EDGES)
            .toList()

        context.boardDataStore.edit { preferences ->
            preferences[NODES_KEY] = encodeNodes(safeNodes)
            preferences[EDGES_KEY] = encodeEdges(safeEdges)
            preferences[SCALE_KEY] = snapshot.scale.takeIf { it.isFinite() }?.coerceIn(MIN_SCALE, MAX_SCALE) ?: 1f
            preferences[PAN_X_KEY] = snapshot.panX.takeIf { it.isFinite() }?.coerceIn(-MAX_COORDINATE, MAX_COORDINATE) ?: 0f
            preferences[PAN_Y_KEY] = snapshot.panY.takeIf { it.isFinite() }?.coerceIn(-MAX_COORDINATE, MAX_COORDINATE) ?: 0f
            preferences[INITIALIZED_KEY] = true
        }
    }

    private fun encodeNodes(nodes: List<NoteNode>) = JSONArray().apply {
        nodes.forEach { node ->
            put(JSONObject().apply {
                put("id", node.id)
                put("title", node.title)
                put("text", node.text)
                put("x", node.x)
                put("y", node.y)
                put("color", node.colorKey)
            })
        }
    }.toString()

    private fun encodeEdges(edges: List<DiagramEdge>) = JSONArray().apply {
        edges.forEach { edge -> put(JSONObject().apply { put("from", edge.from); put("to", edge.to) }) }
    }.toString()

    companion object {
        private val NODES_KEY = stringPreferencesKey("nodes")
        private val EDGES_KEY = stringPreferencesKey("edges")
        private val SCALE_KEY = floatPreferencesKey("scale")
        private val PAN_X_KEY = floatPreferencesKey("pan_x")
        private val PAN_Y_KEY = floatPreferencesKey("pan_y")
        private val INITIALIZED_KEY = booleanPreferencesKey("initialized")
        private const val MAX_NODES = 100
        private const val MAX_EDGES = 250
        private const val MAX_TITLE_LENGTH = 120
        private const val MAX_TEXT_LENGTH = 2_000
        private const val MAX_COORDINATE = 5_000f
        private const val MIN_SCALE = 0.55f
        private const val MAX_SCALE = 2.4f

        private fun decodeNodes(raw: String?): List<NoteNode> = runCatching {
            if (raw.isNullOrBlank()) return emptyList()
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    if (index < MAX_NODES) {
                        add(
                            NoteNode(
                                item.getString("id"),
                                item.getString("title").take(MAX_TITLE_LENGTH),
                                item.getString("text").take(MAX_TEXT_LENGTH),
                                item.getDouble("x").toFloat().takeIf { it.isFinite() }?.coerceIn(-MAX_COORDINATE, MAX_COORDINATE) ?: 0f,
                                item.getDouble("y").toFloat().takeIf { it.isFinite() }?.coerceIn(-MAX_COORDINATE, MAX_COORDINATE) ?: 0f,
                                item.optString("color", "green")
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())

        private fun decodeEdges(raw: String?): List<DiagramEdge> = runCatching {
            if (raw.isNullOrBlank()) return emptyList()
            val json = JSONArray(raw)
            buildList {
                for (index in 0 until json.length()) {
                    val item = json.getJSONObject(index)
                    if (index < MAX_EDGES) add(DiagramEdge(item.getString("from"), item.getString("to")))
                }
            }
        }.getOrDefault(emptyList())
    }
}
