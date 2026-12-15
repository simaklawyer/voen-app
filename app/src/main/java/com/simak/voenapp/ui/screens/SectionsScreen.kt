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
fun SectionsScreen(onOpenArticle: (String) -> Unit) {
    val context = LocalContext.current
    val repository = remember(context) { ContentRepository.fromAssets(context) }
    val userStore = remember(context) { UserPreferencesStore(context) }
    val role by userStore.role.collectAsState(initial = "Военнослужащий")
    var expandedSectionId by rememberSaveable { mutableStateOf<String?>(null) }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionEyebrow("База знаний") }
        item { Text("Разделы", style = androidx.compose.material3.MaterialTheme.typography.headlineLarge) }
        item { Text("Выберите тему, чтобы быстро перейти к нужным материалам.", color = VoenColors.onSurfaceVariant, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 8.dp)) }
        items(repository.sections, key = { it.id }) { section ->
            val sectionArticles = repository.articlesForSection(section.id).filter { article ->
                article.reviewStatus != "source_checked" || article.targetRoles.isEmpty() || role in article.targetRoles
            }
            val expanded = expandedSectionId == section.id
            PremiumCard(modifier = Modifier.fillMaxWidth().animateContentSize()) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable {
                            expandedSectionId = if (expanded) null else section.id
                        }.padding(17.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(section.icon, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(section.title, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                            Text("${sectionArticles.size} материалов · ${section.description}", color = VoenColors.onSurfaceVariant, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                        }
                        Icon(Icons.Outlined.NorthEast, contentDescription = if (expanded) "Свернуть раздел" else "Открыть раздел", tint = VoenColors.secondary, modifier = Modifier.size(19.dp))
                    }
                    if (expanded) {
                        sectionArticles.forEach { article ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { onOpenArticle(article.id) }.padding(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(article.title, style = androidx.compose.material3.MaterialTheme.typography.titleSmall)
                                    Text(article.summary, color = VoenColors.onSurfaceVariant, style = androidx.compose.material3.MaterialTheme.typography.bodySmall, maxLines = 2)
                                    Text(if (article.body.isBlank()) "Краткая карточка · полный материал готовится" else "Полный материал", color = VoenColors.secondary, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
                                }
                                Icon(Icons.Outlined.NorthEast, contentDescription = "Открыть материал", tint = VoenColors.secondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
