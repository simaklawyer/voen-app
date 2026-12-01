package com.simak.voenapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material.icons.outlined.ZoomOut
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.simak.voenapp.data.BoardSnapshot
import com.simak.voenapp.data.BoardStore
import com.simak.voenapp.data.model.DiagramEdge
import com.simak.voenapp.data.model.NoteNode
import com.simak.voenapp.ui.components.SectionEyebrow
import com.simak.voenapp.ui.theme.VoenColors
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import java.util.UUID
import kotlin.math.roundToInt

@Composable
fun NotesScreen() {
    val context = LocalContext.current
    val store = remember(context) { BoardStore(context) }
    val nodes = remember { mutableStateListOf<NoteNode>() }
    val edges = remember { mutableStateListOf<DiagramEdge>() }
    var hydrated by remember { mutableStateOf(false) }
    var selectedId by remember { mutableStateOf<String?>(null) }
    var linkMode by remember { mutableStateOf(false) }
    var editingNode by remember { mutableStateOf<NoteNode?>(null) }
    var editTitle by remember { mutableStateOf("") }
    var editText by remember { mutableStateOf("") }
    var scale by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(store) {
        val saved = store.snapshots.first()
        nodes.clear()
        nodes.addAll(saved.nodes)
        edges.clear()
        edges.addAll(saved.edges)
        scale = saved.scale
        pan = Offset(saved.panX, saved.panY)
        hydrated = true
    }
    LaunchedEffect(store) {
        snapshotFlow {
            if (!hydrated) null else BoardSnapshot(nodes.toList(), edges.toList(), scale, pan.x, pan.y)
        }.filterNotNull().debounce(350).collectLatest { store.save(it) }
    }

    Box(Modifier.fillMaxSize().background(VoenColors.background)) {
        Column(Modifier.fillMaxSize().padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 16.dp)) {
            SectionEyebrow("Рабочее поле")
            Text("Заметки и схемы", style = MaterialTheme.typography.headlineLarge)
            Text("Сохраняется локально на этом устройстве · карточек: ${nodes.size}/100", color = VoenColors.onSurfaceVariant, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
            if (nodes.size >= 100) Text("Достигнут лимит карточек. Удалите ненужную, чтобы добавить новую.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            Text(
                "Не вносите сведения, составляющие государственную или служебную тайну, и избыточные персональные данные.",
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
            Surface(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(top = 18.dp),
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Box(Modifier.fillMaxSize().pointerInput(Unit) {
                    detectTransformGestures { _, gesturePan, gestureZoom, _ ->
                        scale = (scale * gestureZoom).coerceIn(0.65f, 2.2f)
                        pan += gesturePan
                    }
                }) {
                    Box(Modifier.fillMaxSize().graphicsLayer {
                        translationX = pan.x
                        translationY = pan.y
                        scaleX = scale
                        scaleY = scale
                        transformOrigin = TransformOrigin(0f, 0f)
                    }) {
                    Canvas(Modifier.fillMaxSize()) {
                        val byId = nodes.associateBy { it.id }
                        edges.forEach { edge ->
                            val from = byId[edge.from] ?: return@forEach
                            val to = byId[edge.to] ?: return@forEach
                            drawLine(Color(0xFF6E8C7A), Offset(from.x + 72f, from.y + 36f), Offset(to.x, to.y + 36f), strokeWidth = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                        }
                    }
                    nodes.forEach { node ->
                        NoteCard(node, selectedId == node.id, onSelect = {
                            if (linkMode && selectedId != null && selectedId != node.id) {
                                if (edges.size < 250 && edges.none { (it.from == selectedId && it.to == node.id) || (it.from == node.id && it.to == selectedId) }) edges.add(DiagramEdge(selectedId!!, node.id))
                                linkMode = false
                            } else selectedId = node.id
                        }, onMove = { dx, dy ->
                            val index = nodes.indexOfFirst { it.id == node.id }
                            if (index >= 0) nodes[index] = nodes[index].copy(x = node.x + dx / scale, y = node.y + dy / scale)
                        }, modifier = Modifier)
                    }
                    }
                    Surface(Modifier.align(Alignment.TopEnd).padding(12.dp), shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.94f)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { scale = (scale - .12f).coerceAtLeast(.65f) }) { Icon(Icons.Outlined.ZoomOut, "Уменьшить") }
                            Text("${(scale * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium)
                            IconButton(onClick = { scale = (scale + .12f).coerceAtMost(2.2f) }) { Icon(Icons.Outlined.ZoomIn, "Увеличить") }
                            IconButton(enabled = selectedId != null, onClick = {
                                nodes.firstOrNull { it.id == selectedId }?.let { node -> editingNode = node; editTitle = node.title; editText = node.text }
                            }) { Icon(Icons.Outlined.Edit, "Редактировать") }
                            IconButton(onClick = { linkMode = !linkMode }) { Icon(Icons.Outlined.Link, "Связать", tint = if (linkMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant) }
                            IconButton(onClick = { selectedId?.let { id -> nodes.removeAll { it.id == id }; edges.removeAll { it.from == id || it.to == id }; selectedId = null } }) { Icon(Icons.Outlined.DeleteOutline, "Удалить") }
                        }
                    }
                    Surface(Modifier.align(Alignment.BottomStart).padding(12.dp), shape = RoundedCornerShape(15.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .95f)) {
                        Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Link, "Связи", tint = MaterialTheme.colorScheme.secondary)
                            Text(if (linkMode) "  Выберите второй узел для создания связи" else "  Перетаскивайте карточки и масштабируйте поле", style = MaterialTheme.typography.labelSmall, color = VoenColors.onSurfaceVariant)
                        }
                    }
                }
            }
        }
        FloatingActionButton(onClick = {
            if (nodes.size < 100) {
                val id = "note-${UUID.randomUUID()}"
                nodes.add(NoteNode(id, "Новая заметка", "Добавьте мысль", 80f + nodes.size * 18f, 300f, "purple"))
                selectedId = id
            }
        }, modifier = Modifier.align(Alignment.BottomEnd).padding(end = 22.dp, bottom = 16.dp), containerColor = MaterialTheme.colorScheme.primary) {
            Icon(Icons.Outlined.Add, "Добавить заметку")
        }
        editingNode?.let { node ->
            AlertDialog(
                onDismissRequest = { editingNode = null },
                title = { Text("Редактировать заметку") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = editTitle, onValueChange = { editTitle = it.take(120) }, label = { Text("Заголовок") }, singleLine = true)
                        OutlinedTextField(value = editText, onValueChange = { editText = it.take(2000) }, label = { Text("Текст") }, minLines = 3)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val index = nodes.indexOfFirst { it.id == node.id }
                        if (index >= 0) nodes[index] = nodes[index].copy(title = editTitle.ifBlank { "Без названия" }, text = editText)
                        editingNode = null
                    }) { Text("Сохранить") }
                },
                dismissButton = { TextButton(onClick = { editingNode = null }) { Text("Отмена") } }
            )
        }
    }
}

@Composable
private fun NoteCard(node: NoteNode, selected: Boolean, onSelect: () -> Unit, onMove: (Float, Float) -> Unit, modifier: Modifier) {
    val color = when (node.colorKey) { "gold" -> Color(0xFFFFD98A); "blue" -> Color(0xFFB8D8FF); "purple" -> Color(0xFFD8C4FF); else -> Color(0xFFBCE7CF) }
    Surface(onClick = onSelect, modifier = modifier.offset { IntOffset(node.x.roundToInt(), node.y.roundToInt()) }.size(width = 144.dp, height = 82.dp).pointerInput(node.id) {
        detectDragGestures(onDrag = { change, dragAmount -> change.consume(); onMove(dragAmount.x, dragAmount.y) })
    }, shape = RoundedCornerShape(16.dp), color = color, shadowElevation = if (selected) 10.dp else 3.dp, border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(node.title, style = MaterialTheme.typography.titleSmall, color = Color(0xFF17251D))
            Text(node.text, style = MaterialTheme.typography.bodySmall, color = Color(0xFF344238))
        }
    }
}
