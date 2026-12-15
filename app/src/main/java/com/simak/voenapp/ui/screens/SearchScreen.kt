package com.simak.voenapp.ui.screens

import androidx.compose.material3.MaterialTheme

import androidx.compose.material.icons.outlined.RadioButtonUnchecked

import androidx.compose.material.icons.outlined.CheckCircle

import androidx.compose.foundation.layout.imePadding

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape

import androidx.compose.foundation.rememberScrollState

import androidx.compose.foundation.BorderStroke

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.animation.animateContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.simak.voenapp.data.ContentRepository
import com.simak.voenapp.data.UserPreferencesStore
import com.simak.voenapp.ui.components.PremiumCard
import com.simak.voenapp.ui.components.SectionEyebrow
import com.simak.voenapp.ui.components.ToolCard
import com.simak.voenapp.ui.theme.VoenColors

private data class OnboardingRole(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun SearchScreen(onOpenArticle: (String) -> Unit) {
    val context = LocalContext.current
    val repository = remember(context) { ContentRepository.fromAssets(context) }
    val userStore = remember(context) { UserPreferencesStore(context) }
    val role by userStore.role.collectAsState(initial = "Военнослужащий")
    var query by rememberSaveable { mutableStateOf("") }
    val results = remember(query, repository, role) {
        repository.search(query).filter { article ->
            article.reviewStatus != "source_checked" || article.targetRoles.isEmpty() || role in article.targetRoles
        }
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { SectionEyebrow("Поиск по базе") }
        item { Text("Найдём нужное", style = androidx.compose.material3.MaterialTheme.typography.headlineLarge) }
        item {
            OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(16.dp), leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) }, placeholder = { Text("Например, выплаты") })
        }
        item { SectionEyebrow(if (query.isBlank()) "Подсказки" else "Результаты · ${results.size}") }
        if (query.isBlank()) {
            items(listOf("выплаты при ранении", "как пройти ВВК", "рапорт на увольнение", "жильё для семьи")) { suggestion ->
                PremiumCard(modifier = Modifier.fillMaxWidth().clickable { query = suggestion }) {
                    Text(suggestion, modifier = Modifier.padding(16.dp), color = VoenColors.onSurfaceVariant)
                }
            }
        } else {
            items(results, key = { it.id }) { article ->
                PremiumCard(modifier = Modifier.fillMaxWidth().clickable { onOpenArticle(article.id) }) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text(article.title, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                        Text(article.summary, color = VoenColors.onSurfaceVariant, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
                        Text("${article.tags.joinToString(" · ")}  ·  ${article.updated}", color = VoenColors.secondary, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
                        Text(if (article.body.isBlank()) "Полный текст готовится" else "Есть полный текст", color = VoenColors.onSurfaceVariant, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
                    }
                }
            }
            if (results.isEmpty()) item { Text("Пока ничего не нашли. Попробуйте изменить формулировку.", color = VoenColors.onSurfaceVariant) }
        }
    }
}
