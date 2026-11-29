package com.simak.voenapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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

@Composable
fun NavigatorScreen(repository: ContentRepository, onOpenArticle: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var matches by remember { mutableStateOf(emptyList<IntentMatch>()) }
    var results by remember { mutableStateOf(emptyList<ArticleMeta>()) }
    var searched by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 54.dp, end = 20.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SectionEyebrow("Локальный навигатор") }
        item { Text("С чего начнём?", style = MaterialTheme.typography.headlineLarge) }
        item {
            Text(
                "Опишите ситуацию своими словами. Приложение подберёт подходящие материалы из встроенной базы — без отправки текста на сервер.",
                color = VoenColors.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                label = { Text("Ваша ситуация") },
                placeholder = { Text("Например: после ранения не назначили выплату") }
            )
        }
        item {
            Button(
                onClick = {
                    matches = IntentRouter.match(query)
                    results = (matches.flatMap { repository.search(it.searchTerms) } + repository.search(query))
                        .distinctBy { it.id }
                        .take(10)
                    searched = true
                },
                enabled = query.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Подобрать материалы")
            }
        }
        if (searched) {
            item {
                SectionEyebrow(if (results.isEmpty()) "Совпадений нет" else "Подходящие темы и материалы")
            }
            if (matches.isNotEmpty()) {
                items(matches, key = { "intent-${it.title}" }) { match ->
                    PremiumCard(modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(match.title, style = MaterialTheme.typography.titleMedium)
                            Text("Тема определена по ключевым словам. Проверьте содержание и применимость источников.", color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            if (results.isEmpty()) {
                item {
                    Text("Попробуйте описать вопрос другими словами или откройте нужный раздел базы знаний.", color = VoenColors.onSurfaceVariant)
                }
            } else {
                items(results, key = { it.id }) { article ->
                    PremiumCard(modifier = Modifier.fillMaxWidth().clickable { onOpenArticle(article.id) }) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(article.title, style = MaterialTheme.typography.titleMedium)
                            Text(article.summary, color = VoenColors.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                            Text(if (article.body.isBlank()) "Краткая карточка · полный материал готовится" else "Полный материал", color = VoenColors.secondary, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
            item {
                Text(
                    "Подборка носит справочный характер и не определяет право на выплату, увольнение или иную меру. Проверьте актуальные нормы и документы по своей ситуации.",
                    color = VoenColors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
