package com.simak.voenapp.ui.screens

import androidx.compose.material3.MaterialTheme

import androidx.compose.material.icons.outlined.RadioButtonUnchecked

import androidx.compose.material.icons.outlined.CheckCircle

import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.horizontalScroll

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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import kotlinx.coroutines.launch

private data class OnboardingRole(
    val title: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

@Composable
fun ProfileScreen(repository: ContentRepository, userStore: UserPreferencesStore, onOpenArticle: (String) -> Unit) {
    val state by userStore.state.collectAsState(initial = com.simak.voenapp.data.UserReadingState())
    val role by userStore.role.collectAsState(initial = "Военнослужащий")
    val scope = rememberCoroutineScope()
    val favoriteArticles = state.favorites.mapNotNull(repository::article).map { it.meta }
    val historyArticles = state.history.mapNotNull(repository::article).map { it.meta }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { SectionEyebrow("Ваш профиль") }
        item { Text("Профиль", style = androidx.compose.material3.MaterialTheme.typography.headlineLarge) }
        item {
            PremiumCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Показывать материалы для:", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                    Text(role, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Военнослужащий", "Член семьи", "Призывник").forEach { option ->
                            FilterChip(
                                selected = role == option,
                                onClick = { scope.launch { userStore.setRole(option) } },
                                label = { Text(option) }
                            )
                        }
                    }
                    Text("${favoriteArticles.size} избранных · ${historyArticles.size} в истории чтения", color = VoenColors.onSurfaceVariant, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item { SectionEyebrow("Сохранённое") }
        item { SectionEyebrow("Избранное · ${favoriteArticles.size}") }
        items(favoriteArticles, key = { "favorite-${it.id}" }) { article ->
            SavedArticleCard(article, "Избранное", onOpenArticle)
        }
        item { SectionEyebrow("Недавно читали") }
        item { SectionEyebrow("История чтения · ${historyArticles.size}") }
        items(historyArticles, key = { "history-${it.id}" }) { article ->
            SavedArticleCard(article, "История", onOpenArticle)
        }

    }
}
