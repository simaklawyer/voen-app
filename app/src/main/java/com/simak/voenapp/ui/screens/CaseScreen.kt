package com.simak.voenapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.simak.voenapp.data.CaseRecord
import com.simak.voenapp.data.CaseStore
import com.simak.voenapp.ui.components.PremiumCard
import com.simak.voenapp.ui.components.SectionEyebrow
import com.simak.voenapp.ui.theme.VoenColors
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private data class CaseStageInfo(val id: Int, val title: String, val sign: String, val next: String, val articleIds: List<String>)
private val caseStageCatalog = listOf(
    CaseStageInfo(0, "Документов ещё нет", "Нет копий рапорта, контракта или справок; общение было устным.", "Соберите имеющиеся документы и зафиксируйте обращение письменно.", listOf("legal-2", "legal-3")),
    CaseStageInfo(1, "Рапорт подан, срок идёт", "Есть входящий номер, отметка или подтверждение отправки.", "Сохраните доказательство вручения и запишите дату подачи.", listOf("legal-2", "legal-3")),
    CaseStageInfo(2, "Ответа нет или он формальный", "Применимый срок истёк либо ответ не решает вопрос по существу.", "Сверьте срок для конкретного вида обращения и подготовьте документы о бездействии.", listOf("legal-1", "legal-3")),
    CaseStageInfo(3, "Жалоба в военной прокуратуре", "Жалоба направлена, есть отметка о приёме или трек-номер.", "Контролируйте срок рассмотрения и сохраняйте всю переписку.", listOf("legal-1")),
    CaseStageInfo(4, "Вышестоящий надзор", "Обжалуется отсутствие ответа или результат нижестоящего органа.", "Приложите предыдущие обращения, ответы и подтверждения вручения.", listOf("legal-1", "legal-3")),
    CaseStageInfo(5, "Суд", "Заявление подано или дело принято к производству.", "Отслеживайте судебные извещения, процессуальные сроки и комплект доказательств.", listOf("legal-3")),
    CaseStageInfo(6, "Решение есть, результата нет", "Есть решение или приказ, но требуемое действие не исполнено.", "Зафиксируйте неисполнение и уточните предусмотренный порядок исполнения.", listOf("legal-3", "legal-1"))
)

@Composable
fun CaseScreen(initialStage: Int = 0, onOpenArticle: (String) -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { CaseStore(context) }
    val records by store.cases.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var title by rememberSaveable(initialStage) { mutableStateOf(caseStageCatalog.getOrNull(initialStage.coerceIn(0, 6))?.let { if (initialStage == 0) "" else "Ситуация: ${it.title}" } ?: "") }
    var stage by rememberSaveable(initialStage) { mutableStateOf(initialStage.coerceIn(0, 6)) }
    var date by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var note by rememberSaveable { mutableStateOf("") }
    var kasKnowledgeDate by rememberSaveable { mutableStateOf("") }
    var editingKas by remember { mutableStateOf<CaseRecord?>(null) }
    var editKasDate by rememberSaveable { mutableStateOf("") }
    var editing by remember { mutableStateOf<CaseRecord?>(null) }
    var editNote by rememberSaveable { mutableStateOf("") }
    var deleteTarget by rememberSaveable { mutableStateOf<String?>(null) }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { SectionEyebrow("Локальный контроль") }
        item { Text("Моё дело", style = MaterialTheme.typography.headlineLarge) }
        item { Text("Создавайте карточки дел, фиксируйте стадии, даты и важные события. Данные хранятся только на устройстве и исключены из резервного копирования.", color = VoenColors.onSurfaceVariant) }
        item { Text("Не сохраняйте государственную или служебную тайну, пароли и избыточные персональные данные. Локальное хранение не означает отдельного шифрования содержимого.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        item {
            PremiumCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Новое дело", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(title, { title = it.take(120) }, Modifier.fillMaxWidth(), label = { Text("Название ситуации") }, placeholder = { Text("Например: направление на ВВК") }, singleLine = true)
                    OutlinedTextField(date, { date = it.take(10) }, Modifier.fillMaxWidth(), label = { Text("Дата начала дела, ГГГГ-ММ-ДД") }, singleLine = true)
                    OutlinedTextField(
                        kasKnowledgeDate,
                        { kasKnowledgeDate = it.take(10) },
                        Modifier.fillMaxWidth(),
                        label = { Text("Дата, когда стало известно о нарушении (для срока КАС РФ)") },
                        placeholder = { Text("Необязательно, ГГГГ-ММ-ДД") },
                        singleLine = true
                    )
                    Text("Текущая стадия", style = MaterialTheme.typography.labelLarge)
                    caseStageCatalog.forEach { item ->
                        Surface(
                            onClick = { stage = item.id }, modifier = Modifier.fillMaxWidth(),
                            color = if (stage == item.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Row(Modifier.padding(11.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(if (stage == item.id) "●" else "○", color = MaterialTheme.colorScheme.primary)
                                Text("${item.id}. ${item.title}", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    OutlinedTextField(note, { note = it.take(1000) }, Modifier.fillMaxWidth(), label = { Text("Заметка, номер, подтверждение") }, minLines = 2)
                    Button(
                        onClick = {
                            if (title.isNotBlank() && runCatching { LocalDate.parse(date) }.isSuccess &&
                                (kasKnowledgeDate.isBlank() || runCatching { LocalDate.parse(kasKnowledgeDate) }.isSuccess)) {
                                scope.launch {
                                    store.add(title.trim(), stage, date, note.trim(), kasKnowledgeDate.takeIf { it.isNotBlank() })
                                }
                                title = ""; note = ""; stage = 0; date = LocalDate.now().toString(); kasKnowledgeDate = ""
                            }
                        },
                        enabled = title.isNotBlank() && runCatching { LocalDate.parse(date) }.isSuccess &&
                            (kasKnowledgeDate.isBlank() || runCatching { LocalDate.parse(kasKnowledgeDate) }.isSuccess),
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Сохранить дело") }
                }
            }
        }
        item { SectionEyebrow("Мои карточки · ${records.size}") }
        if (records.isEmpty()) item { Text("Пока нет сохранённых дел. Создайте первую карточку выше.", color = VoenColors.onSurfaceVariant) }
        items(records, key = { it.id }) { record ->
            val current = caseStageCatalog.first { it.id == record.stage }
            val days = runCatching { ChronoUnit.DAYS.between(LocalDate.parse(record.startedOn), LocalDate.now()).toInt() }.getOrNull()
            val kasDeadline = record.kasKnowledgeDate?.let { runCatching { LocalDate.parse(it).plusMonths(3) }.getOrNull() }
            val kasDaysLeft = kasDeadline?.let { ChronoUnit.DAYS.between(LocalDate.now(), it).toInt() }
            PremiumCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(record.title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = { deleteTarget = record.id }) { Text("Удалить") }
                    }
                    Text("${current.title} · ${record.startedOn}" + (days?.let { " · ${it.coerceAtLeast(0)} дн." } ?: ""), color = VoenColors.secondary, style = MaterialTheme.typography.labelMedium)
                    Text("Текущая ситуация: ${current.sign}", color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    Text("Следующий шаг: ${current.next}", style = MaterialTheme.typography.bodyMedium)
                    if (record.note.isNotBlank()) Text(record.note, color = VoenColors.onSurfaceVariant)
                    if (kasDeadline != null && kasDaysLeft != null) {
                        Text(
                            "Ориентировочный трёхмесячный срок по ч. 1 ст. 219 КАС РФ: ${kasDeadline}. " +
                                if (kasDaysLeft >= 0) "Осталось дней: ${kasDaysLeft}." else "Ориентир пропущен на ${-kasDaysLeft} дн.",
                            color = if (kasDaysLeft < 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    TextButton(onClick = { editingKas = record; editKasDate = record.kasKnowledgeDate.orEmpty() }) {
                        Text(if (record.kasKnowledgeDate.isNullOrBlank()) "Добавить дату для срока КАС РФ" else "Изменить дату для срока КАС РФ")
                    }
                    Text("Изменить стадию", style = MaterialTheme.typography.labelLarge)
                    caseStageCatalog.forEach { item ->
                        if (item.id != record.stage) {
                            TextButton(onClick = { scope.launch { store.updateStage(record.id, item.id) } }) { Text("→ ${item.id}. ${item.title}") }
                        }
                    }
                    TextButton(onClick = { editing = record; editNote = record.note }) { Text("Изменить заметку") }
                    current.articleIds.forEach { id -> TextButton(onClick = { onOpenArticle(id) }) { Text("Материал по теме: $id") } }
                }
            }
        }
    }

    editing?.let { record ->
        AlertDialog(
            onDismissRequest = { editing = null }, title = { Text("Заметка к делу") },
            text = { OutlinedTextField(editNote, { editNote = it.take(1000) }, label = { Text("Заметка") }, minLines = 3) },
            confirmButton = { TextButton(onClick = { scope.launch { store.updateNote(record.id, editNote); editing = null } }) { Text("Сохранить") } },
            dismissButton = { TextButton(onClick = { editing = null }) { Text("Отмена") } }
        )
    }

    editingKas?.let { record ->
        AlertDialog(
            onDismissRequest = { editingKas = null },
            title = { Text("Дата для контроля срока КАС РФ") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        editKasDate,
                        { editKasDate = it.take(10) },
                        label = { Text("Когда стало известно о нарушении, ГГГГ-ММ-ДД") },
                        placeholder = { Text("Оставьте пустым, чтобы убрать дату") },
                        singleLine = true
                    )
                    Text("Трёхмесячный срок — общий ориентир по ч. 1 ст. 219 КАС РФ, а не универсальный срок для любого спора. Для отдельных требований предусмотрены специальные сроки; возможно восстановление пропущенного срока при наличии оснований.", style = MaterialTheme.typography.bodySmall, color = VoenColors.onSurfaceVariant)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = editKasDate.isBlank() || runCatching { LocalDate.parse(editKasDate) }.isSuccess,
                    onClick = {
                        val value = editKasDate.takeIf { it.isNotBlank() }
                        scope.launch { store.updateKasKnowledgeDate(record.id, value) }
                        editingKas = null
                    }
                ) { Text("Сохранить") }
            },
            dismissButton = { TextButton(onClick = { editingKas = null }) { Text("Отмена") } }
        )
    }

    deleteTarget?.let { id ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null }, title = { Text("Удалить карточку?") },
            text = { Text("Карточка и её заметка будут удалены с этого устройства.") },
            confirmButton = { TextButton(onClick = { scope.launch { store.delete(id); deleteTarget = null } }) { Text("Удалить") } },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Отмена") } }
        )
    }
}
