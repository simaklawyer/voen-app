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
fun HomeScreen(
    onOpenSearch: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenContacts: () -> Unit,
    onOpenNavigator: () -> Unit,
    onOpenCase: () -> Unit,
    onOpenCalculations: () -> Unit,
    onOpenDocuments: () -> Unit,
    onOpenReference: () -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(com.simak.voenapp.R.drawable.ic_brand_emblem),
                        contentDescription = "Эмблема ВоенПраво",
                        modifier = Modifier.size(54.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        SectionEyebrow("ВоенПраво")
                        Text("Знай свои права!", style = androidx.compose.material3.MaterialTheme.typography.headlineMedium)
                        Text("Выберите путь или найдите нужный материал.", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = VoenColors.onSurfaceVariant)
                    }
                }
                Surface(onClick = onOpenProfile, shape = RoundedCornerShape(14.dp), color = VoenColors.surfaceVariant) { Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Открыть профиль и избранное", tint = VoenColors.secondary, modifier = Modifier.padding(12.dp).size(23.dp)) }
            }
        }
        item {
            Surface(onClick = onOpenSearch, shape = RoundedCornerShape(18.dp), color = VoenColors.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Search, contentDescription = null, tint = VoenColors.onSurfaceVariant)
                    Spacer(Modifier.width(12.dp))
                    Text("Что вас беспокоит?", color = VoenColors.onSurfaceVariant, style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
                }
            }
        }
        item { SectionEyebrow("Инструменты") }
        item { ToolCard(Icons.Outlined.MenuBook, "Навигатор", "Пошаговый маршрут по ситуации", onClick = onOpenNavigator) }
        item { ToolCard(Icons.Outlined.Gavel, "Моё дело", "Карточки дел, этапы, сроки и документы", onClick = onOpenCase) }
        item { ToolCard(Icons.Outlined.Calculate, "Расчёты", "Расчёт выплат, пособий, возраста и ИМТ", onClick = onOpenCalculations) }
        item { ToolCard(Icons.Outlined.Description, "Документы", "${documentTemplatesCount} основы документов и образцы обращений с экспортом", onClick = onOpenDocuments) }
        item { ToolCard(Icons.Outlined.MenuBook, "Справочник", "Госпитали, НПА, судебная практика и контакты помощи", onClick = onOpenReference) }
        item {
            Surface(
                onClick = onOpenContacts,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = androidx.compose.ui.graphics.Color(0xFF17140F),
                border = BorderStroke(1.dp, androidx.compose.ui.graphics.Color(0xFFC9A85B))
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(17.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(shape = RoundedCornerShape(17.dp), color = androidx.compose.ui.graphics.Color(0xFF2A2418)) {
                        Icon(Icons.Outlined.Gavel, contentDescription = null, tint = androidx.compose.ui.graphics.Color(0xFFE2C47B), modifier = Modifier.padding(14.dp).size(28.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("ЮРИДИЧЕСКАЯ ПОМОЩЬ", color = androidx.compose.ui.graphics.Color(0xFFE2C47B), style = androidx.compose.material3.MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Text("Связаться с компанией", color = androidx.compose.ui.graphics.Color.White, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
                        Text("Разберём вашу ситуацию и подскажем дальнейшие шаги", color = androidx.compose.ui.graphics.Color(0xFFD4CBB7), style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
                        Text("ОБРАТИТЬСЯ К ЮРИСТУ  →", color = androidx.compose.ui.graphics.Color(0xFFE2C47B), style = androidx.compose.material3.MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            PremiumCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionEyebrow("Важно")
                    Text("Материалы обновляются и дополняются", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                    Text("Сохраняйте важное в избранное — доступ к материалам останется под рукой.", style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, color = VoenColors.onSurfaceVariant)
                }
            }
        }
    }
}
@Composable
private fun SavedArticleCard(article: com.simak.voenapp.data.model.ArticleMeta, eyebrow: String, onOpenArticle: (String) -> Unit) {
    PremiumCard(modifier = Modifier.fillMaxWidth().clickable { onOpenArticle(article.id) }) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(eyebrow.uppercase(), color = VoenColors.secondary, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
            Text(article.title, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
            Text(article.summary, color = VoenColors.onSurfaceVariant, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
        }
    }
}
