package com.simak.voenapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.simak.voenapp.data.ContentRepository
import com.simak.voenapp.data.IntentMatch
import com.simak.voenapp.data.IntentRouter
import com.simak.voenapp.data.model.ArticleMeta
import com.simak.voenapp.ui.components.PremiumCard
import com.simak.voenapp.ui.components.SectionEyebrow
import com.simak.voenapp.ui.theme.VoenColors

private data class NavigatorStage(val id: Int, val title: String, val clue: String, val action: String, val articles: List<String>)
private val navigatorStages = listOf(
    NavigatorStage(0, "Пока нет документов", "Общение было устным, копий обращений и ответов нет.", "Соберите имеющиеся документы и зафиксируйте вопрос письменно.", listOf("legal-2", "legal-3")),
    NavigatorStage(1, "Обращение подано", "Есть входящий номер, отметка о приёме или подтверждение отправки.", "Сохраните доказательство вручения и запишите дату подачи.", listOf("legal-2", "legal-3")),
    NavigatorStage(2, "Нет ответа или пришла отписка", "Ответ не поступил либо не разрешает вопрос по существу.", "Проверьте срок именно для вашего обращения; соберите подтверждения и ответ.", listOf("legal-1", "legal-3")),
    NavigatorStage(3, "Жалоба направлена", "Есть подтверждение обращения в военную прокуратуру.", "Контролируйте рассмотрение и сохраняйте всю переписку.", listOf("legal-1")),
    NavigatorStage(4, "Обращение выше", "Обжалуется ответ или бездействие нижестоящего органа.", "Приложите предыдущие обращения, ответы и доказательства вручения.", listOf("legal-1", "legal-3")),
    NavigatorStage(5, "Дело в суде", "Заявление принято к производству либо назначено заседание.", "Следите за судебными извещениями, сроками и комплектом доказательств.", listOf("legal-3")),
    NavigatorStage(6, "Решение не исполнено", "Есть решение или приказ, но требуемое действие не выполнено.", "Зафиксируйте неисполнение и уточните порядок исполнения.", listOf("legal-3", "legal-1"))
)

@Composable
fun NavigatorScreen(repository: ContentRepository, onOpenArticle: (String) -> Unit, onOpenCase: (Int) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var matches by remember { mutableStateOf(emptyList<IntentMatch>()) }
    var results by remember { mutableStateOf(emptyList<ArticleMeta>()) }
    var searched by remember { mutableStateOf(false) }
    var selectedStage by rememberSaveable { mutableStateOf(0) }
    val current = navigatorStages.first { it.id == selectedStage }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SectionEyebrow("Пошаговый навигатор") }
        item { Text("Где вы сейчас?", style = MaterialTheme.typography.headlineLarge) }
        item { Text("Выберите этап. Навигатор покажет ближайшее действие и материалы для проверки. Это ориентир, а не автоматическое юридическое заключение.", color = VoenColors.onSurfaceVariant) }
        items(navigatorStages, key = { "stage-${it.id}" }) { item ->
            Surface(
                onClick = { selectedStage = item.id },
                modifier = Modifier.fillMaxWidth(),
                color = if (selectedStage == item.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.large,
                tonalElevation = if (selectedStage == item.id) 2.dp else 0.dp
            ) {
                Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("${item.id}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(item.title, style = MaterialTheme.typography.titleSmall)
                        Text(item.clue, style = MaterialTheme.typography.bodySmall, color = VoenColors.onSurfaceVariant)
                    }
                }
            }
        }
        item {
            PremiumCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionEyebrow("Ваш следующий шаг")
                    Text(current.action, style = MaterialTheme.typography.bodyLarge)
                    current.articles.forEach { id ->
                        val article = repository.articles.firstOrNull { it.id == id }
                        if (article != null) Text(article.title, Modifier.fillMaxWidth().clickable { onOpenArticle(id) }.padding(vertical = 5.dp), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(onClick = { onOpenCase(selectedStage) }, modifier = Modifier.fillMaxWidth()) { Text("Создать карточку по этому этапу") }
                }
            }
        }
        item { SectionEyebrow("Или опишите ситуацию своими словами") }
        item {
            OutlinedTextField(
                value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                minLines = 3, label = { Text("Ваша ситуация") },
                placeholder = { Text("Например: после ранения не назначили выплату") }
            )
        }
        item {
            Button(
                onClick = {
                    matches = IntentRouter.match(query)
                    results = (matches.flatMap { repository.search(it.searchTerms) } + repository.search(query)).distinctBy { it.id }.take(10)
                    searched = true
                },
                enabled = query.isNotBlank(), modifier = Modifier.fillMaxWidth()
            ) { Text("Подобрать материалы") }
        }
        if (searched) {
            item { SectionEyebrow(if (results.isEmpty()) "Совпадений нет" else "Подходящие темы и материалы") }
            if (matches.isNotEmpty()) {
                items(matches, key = { "intent-${it.title}" }) { match ->
                    PremiumCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(match.title, style = MaterialTheme.typography.titleMedium)
                            Text("Тема определена по ключевым словам. Проверьте содержание и применимость источников.", color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            if (results.isEmpty()) {
                item { Text("Попробуйте описать вопрос другими словами или откройте нужный раздел базы знаний.", color = VoenColors.onSurfaceVariant) }
            } else {
                items(results, key = { it.id }) { article ->
                    PremiumCard(Modifier.fillMaxWidth().clickable { onOpenArticle(article.id) }) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(article.title, style = MaterialTheme.typography.titleMedium)
                            Text(article.summary, color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                            Text(if (article.body.isBlank()) "Краткая карточка" else "Полный материал", color = VoenColors.secondary, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        item { Text("Подборка не определяет право на выплату, увольнение или иную меру. Проверьте действующие нормы и документы по своей ситуации.", color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall) }
    }
}
