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
import androidx.compose.material.icons.outlined.Tune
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
import com.simak.voenapp.data.BoardSnapshot
import com.simak.voenapp.data.BoardStore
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
fun OnboardingScreen(onContinue: (String) -> Unit) {
    var selectedRole by rememberSaveable { mutableStateOf("Военнослужащий") }
    val roles = listOf(
        OnboardingRole(
            "Военнослужащий",
            "Выплаты, рапорты, ВВК и вопросы прохождения службы",
            Icons.Outlined.Shield
        ),
        OnboardingRole(
            "Член семьи",
            "Поиск близкого, семейные выплаты, дети и жильё",
            Icons.Outlined.FavoriteBorder
        ),
        OnboardingRole(
            "Призывник",
            "Призыв, медицинское освидетельствование и отсрочка",
            Icons.Outlined.Description
        )
    )

    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 24.dp)
            .padding(top = 24.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(26.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(com.simak.voenapp.R.drawable.ic_brand_emblem),
                    contentDescription = "Эмблема ВоенПраво",
                    modifier = Modifier.padding(5.dp).size(60.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                SectionEyebrow("ВоенПраво · правовая поддержка")
                Text(
                    "Знай свои права!",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    "Выберите, для кого подобрать материалы. Это поможет быстрее найти нужную тему.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = VoenColors.onSurfaceVariant
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionEyebrow("Начнём с малого")
            Text("Кому помочь?", style = MaterialTheme.typography.headlineMedium)
            roles.forEach { role ->
                OnboardingRoleCard(
                    role = role,
                    selected = selectedRole == role.title,
                    onClick = { selectedRole = role.title }
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { onContinue(selectedRole) },
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(17.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Text("Перейти к материалам", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.width(10.dp))
                Icon(Icons.Outlined.NorthEast, contentDescription = null, modifier = Modifier.size(18.dp))
            }
            Text(
                "Роль можно изменить позже. Материалы носят справочный характер и не заменяют юридическую консультацию.",
                style = MaterialTheme.typography.bodySmall,
                color = VoenColors.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun OnboardingRoleCard(
    role: OnboardingRole,
    selected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        label = "role-card-background"
    )
    val borderColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        label = "role-card-border"
    )
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = backgroundColor,
        border = androidx.compose.foundation.BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        tonalElevation = if (selected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Icon(
                    role.icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(12.dp).size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(role.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(role.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                if (selected) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = if (selected) "Выбрано" else "Выбрать",
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun HomeScreen(
    onOpenSearch: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenNotes: () -> Unit,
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
        item { ToolCard(Icons.Outlined.MenuBook, "Навигатор", "Пошаговый маршрут по ситуации", onClick = onOpenNavigator, entryDelayMillis = 60) }
        item { ToolCard(Icons.Outlined.Gavel, "Моё дело", "Карточки дел, стадии, сроки и заметки", onClick = onOpenCase, entryDelayMillis = 120) }
        item { ToolCard(Icons.Outlined.Calculate, "Расчёты", "Расчёт выплат, пособий, возраста и ИМТ", onClick = onOpenCalculations, entryDelayMillis = 180) }
        item { ToolCard(Icons.Outlined.Description, "Документы", "23 шаблона обращений с основой текста и экспортом", onClick = onOpenDocuments, entryDelayMillis = 240) }
        item { ToolCard(Icons.Outlined.MenuBook, "Справочник", "Госпитали, судебная практика и филиалы фонда", onClick = onOpenReference, entryDelayMillis = 270) }
        item { ToolCard(Icons.Outlined.Tune, "Заметки и схемы", "Соберите визуальный маршрут по делу", onClick = onOpenNotes, entryDelayMillis = 300) }
        item { ToolCard(Icons.Outlined.Gavel, "Связаться с компанией", "Сайт, email, Telegram и контакт юриста", onClick = onOpenContacts, entryDelayMillis = 360) }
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
fun SectionsScreen(onOpenArticle: (String) -> Unit) {
    val context = LocalContext.current
    val repository = remember(context) { ContentRepository.fromAssets(context) }
    var expandedSectionId by rememberSaveable { mutableStateOf<String?>(null) }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { SectionEyebrow("База знаний") }
        item { Text("Разделы", style = androidx.compose.material3.MaterialTheme.typography.headlineLarge) }
        item { Text("Выберите тему, чтобы быстро перейти к нужным материалам.", color = VoenColors.onSurfaceVariant, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 8.dp)) }
        items(repository.sections, key = { it.id }) { section ->
            val sectionArticles = repository.articlesForSection(section.id)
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

@Composable
fun SearchScreen(onOpenArticle: (String) -> Unit, onOpenNotes: () -> Unit, boardStore: BoardStore) {
    val context = LocalContext.current
    val repository = remember(context) { ContentRepository.fromAssets(context) }
    val board by boardStore.snapshots.collectAsState(initial = BoardSnapshot.defaults())
    var query by rememberSaveable { mutableStateOf("") }
    val results = remember(query, repository) { repository.search(query) }
    val noteResults = remember(query, board.nodes) {
        val normalized = query.lowercase().replace('ё', 'е')
        if (normalized.isBlank()) emptyList() else board.nodes.filter { "${it.title} ${it.text}".lowercase().replace('ё', 'е').contains(normalized) }
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { SectionEyebrow("Поиск по базе") }
        item { Text("Найдём нужное", style = androidx.compose.material3.MaterialTheme.typography.headlineLarge) }
        item {
            OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth().animateContentSize(), singleLine = true, shape = RoundedCornerShape(16.dp), leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) }, placeholder = { Text("Например, выплаты") })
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
            if (noteResults.isNotEmpty()) {
                item { SectionEyebrow("В ваших заметках · ${noteResults.size}") }
                items(noteResults, key = { it.id }) { note ->
                    PremiumCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenNotes)) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(note.title, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                            Text(note.text, color = VoenColors.onSurfaceVariant, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
                            Text("Заметка на рабочем поле", color = VoenColors.secondary, style = androidx.compose.material3.MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileScreen(repository: ContentRepository, userStore: UserPreferencesStore, onOpenArticle: (String) -> Unit) {
    val state by userStore.state.collectAsState(initial = com.simak.voenapp.data.UserReadingState())
    val role by userStore.role.collectAsState(initial = "Военнослужащий")
    val favoriteArticles = state.favorites.mapNotNull(repository::article).map { it.meta }
    val historyArticles = state.history.mapNotNull(repository::article).map { it.meta }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { SectionEyebrow("Ваш профиль") }
        item { Text("Профиль", style = androidx.compose.material3.MaterialTheme.typography.headlineLarge) }
        item { PremiumCard(modifier = Modifier.fillMaxWidth()) { Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { Text(role, style = androidx.compose.material3.MaterialTheme.typography.titleLarge); Text("${favoriteArticles.size} избранных · ${historyArticles.size} в истории чтения", color = VoenColors.onSurfaceVariant, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium) } } }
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

@Composable
fun PlaceholderScreen(title: String, subtitle: String) {
    Column(modifier = Modifier.fillMaxSize().padding(start = 20.dp, top = 60.dp, end = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionEyebrow("Скоро")
        Text(title, style = androidx.compose.material3.MaterialTheme.typography.headlineLarge)
        Text(subtitle, color = VoenColors.onSurfaceVariant)
        Text("Функциональность этого раздела пока не реализована.", color = VoenColors.onSurfaceVariant, style = androidx.compose.material3.MaterialTheme.typography.bodySmall)
    }
}
