package com.simak.voenapp.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalUriHandler
import com.simak.voenapp.data.ContentRepository
import com.simak.voenapp.data.UserPreferencesStore
import com.simak.voenapp.data.model.ArticleMeta
import com.simak.voenapp.ui.components.PremiumCard
import com.simak.voenapp.ui.components.SectionEyebrow
import com.simak.voenapp.ui.theme.VoenColors
import kotlinx.coroutines.launch

@Composable
fun ArticleReaderScreen(
    articleId: String,
    repository: ContentRepository,
    userStore: UserPreferencesStore,
    onBack: () -> Unit,
    onOpenArticle: (String) -> Unit
) {
    val article = remember(articleId, repository) { repository.article(articleId) }
    val readingState by userStore.state.collectAsState(initial = com.simak.voenapp.data.UserReadingState())
    val coroutineScope = rememberCoroutineScope()
    val isFavorite = articleId in readingState.favorites
    LaunchedEffect(articleId, article != null) {
        if (article != null) userStore.recordRead(articleId)
    }
    if (article == null) {
        Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Назад") }
            Text("Материал не найден", style = MaterialTheme.typography.headlineSmall)
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, top = 12.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Назад") }
                SectionEyebrow("Запись · ${article.meta.updated}")
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { coroutineScope.launch { userStore.toggleFavorite(articleId) } }) {
                    Icon(if (isFavorite) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder, if (isFavorite) "Убрать из избранного" else "Сохранить")
                }
            }
        }
        item {
            Text(article.meta.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
            Text(article.meta.summary, modifier = Modifier.padding(top = 10.dp), style = MaterialTheme.typography.bodyLarge, color = VoenColors.onSurfaceVariant, lineHeight = 26.sp)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                article.meta.tags.take(3).forEach { tag ->
                    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text("#$tag", modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp), color = MaterialTheme.colorScheme.onPrimaryContainer, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        item {
            Text(
                "Дата относится к обновлению записи каталога и не подтверждает повторную проверку действующих норм права.",
                style = MaterialTheme.typography.bodySmall,
                color = VoenColors.onSurfaceVariant
            )
        }
        item {
            val verificationText = when (article.meta.reviewStatus) {
                "source_checked" -> "Проверены ключевые реквизиты источников" +
                    (article.meta.lastVerifiedDate?.let { ": $it." } ?: ".") +
                    " Это не заменяет проверку индивидуальных обстоятельств и применимой редакции закона."
                "archive_source_only" -> "Источник: пользовательский архив. Публичный первоисточник для этого материала не подтверждён."
                else -> "Правовая проверка материала ещё не завершена. Используйте текст только как предварительную справку и сверяйте каждую норму по первоисточнику."
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Статус правовой проверки", style = MaterialTheme.typography.labelLarge)
                    Text(verificationText, style = MaterialTheme.typography.bodySmall, color = VoenColors.onSurfaceVariant)
                    if (article.meta.targetRoles.isNotEmpty()) {
                        Text("Для кого: ${article.meta.targetRoles.joinToString(" · ")}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        if (article.meta.sourceUrls.isNotEmpty()) {
            item { SourcePanel(article.meta.updated, article.meta.sourceUrls) }
        }
        if (article.body.isBlank()) {
            item {
                PremiumCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionEyebrow("Материал готовится")
                        Text(
                            "Сейчас доступно краткое описание темы. Полная инструкция с порядком действий и проверенными нормативными источниками ещё не опубликована.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = VoenColors.onSurfaceVariant
                        )
                        Text(
                            "Не используйте эту страницу как самостоятельную юридическую инструкцию.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        } else {
            items(parseMarkdown(article.body)) { block ->
                when (block) {
                    is ReaderBlock.Heading -> Text(block.text, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 8.dp))
                    is ReaderBlock.Bullet -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("•", color = MaterialTheme.colorScheme.secondary, style = MaterialTheme.typography.titleMedium)
                        ReaderText(block.text, onOpenArticle, Modifier.weight(1f))
                    }
                    is ReaderBlock.Paragraph -> ReaderText(block.text, onOpenArticle)
                    is ReaderBlock.OrderedItem -> Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            "${block.number}.",
                            color = MaterialTheme.colorScheme.secondary,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        ReaderText(block.text, onOpenArticle, Modifier.weight(1f))
                    }
                }
            }
        }
        val hasExplicitLegalDisclaimer = listOf(
            "не является юридической консультацией",
            "не юридическая консультация",
            "не заменяет юридическую консультацию",
            "не является юридической помощью",
            "не заменяет консультацию юриста"
        ).any { phrase -> article.body.contains(phrase, ignoreCase = true) }

        if (!hasExplicitLegalDisclaimer) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        "Материал носит справочный характер и не является юридической консультацией. Перед действиями проверьте актуальную редакцию закона, ведомственные правила и документы по своей ситуации.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        item {
            SectionEyebrow("Читайте также")
            Spacer(Modifier.height(4.dp))
        }
        items(repository.relatedArticles(articleId), key = { it.id }) { related ->
            RelatedArticleCard(related, onClick = { onOpenArticle(related.id) })
        }
    }
}

@Composable
private fun SourcePanel(updated: String, sourceUrls: List<String>) {
    val uriHandler = LocalUriHandler.current
    PremiumCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            SectionEyebrow("Первоисточники")
            Text(
                "Дата обновления записи: $updated. Ссылки приведены для самостоятельной проверки; дата обновления не означает, что нормы права были повторно проверены на эту дату.",
                style = MaterialTheme.typography.bodySmall,
                color = VoenColors.onSurfaceVariant
            )
            sourceUrls.forEachIndexed { index, url ->
                Text(
                    text = "${index + 1}. $url",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { uriHandler.openUri(url) },
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = VoenColors.secondary,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }
    }
}

@Composable
private fun ReaderText(text: String, onOpenArticle: (String) -> Unit, modifier: Modifier = Modifier) {
    val annotated = remember(text) { linkAnnotatedString(text) }
    ClickableText(
        text = annotated,
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyLarge.copy(color = VoenColors.onSurface, lineHeight = 24.sp),
        onClick = { position -> annotated.getStringAnnotations("article", position, position).firstOrNull()?.let { onOpenArticle(it.item) } }
    )
}

@Composable
private fun RelatedArticleCard(article: ArticleMeta, onClick: () -> Unit) {
    PremiumCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(article.title, style = MaterialTheme.typography.titleMedium)
                Text(article.summary, style = MaterialTheme.typography.bodySmall, color = VoenColors.onSurfaceVariant)
            }
            Icon(Icons.Outlined.ArrowForward, "Открыть", tint = MaterialTheme.colorScheme.secondary)
        }
    }
}

private sealed interface ReaderBlock {
    data class Heading(val text: String) : ReaderBlock
    data class Paragraph(val text: String) : ReaderBlock
    data class Bullet(val text: String) : ReaderBlock
    data class OrderedItem(val number: String, val text: String) : ReaderBlock
}

private fun parseMarkdown(markdown: String): List<ReaderBlock> = buildList {
    markdown.lineSequence().forEach { raw ->
        val line = raw.trim()
        if (line.isBlank()) return@forEach

        val heading = when {
            line.startsWith("## ") -> line.removePrefix("## ").trim()
            line.matches(Regex("^\\*\\*.+\\*\\*$")) -> line.removePrefix("**").removeSuffix("**").trim()
            else -> null
        }
        val ordered = Regex("^(\\d+)[.)]\\s+(.+)$").matchEntire(line)
        val bullet = Regex("^[-•]\\s+(.+)$").matchEntire(line)

        when {
            heading != null -> add(ReaderBlock.Heading(heading))
            ordered != null -> add(ReaderBlock.OrderedItem(ordered.groupValues[1], ordered.groupValues[2]))
            bullet != null -> add(ReaderBlock.Bullet(bullet.groupValues[1]))
            else -> add(ReaderBlock.Paragraph(line))
        }
    }
}

private fun linkAnnotatedString(text: String): AnnotatedString = buildAnnotatedString {
    val pattern = Regex("\\[([^]]+)]\\(article:([^)]+)\\)|\\*\\*(.+?)\\*\\*")
    var cursor = 0
    pattern.findAll(text).forEach { match ->
        append(text.substring(cursor, match.range.first))
        val articleLabel = match.groupValues[1]
        val articleId = match.groupValues[2]
        val boldText = match.groupValues[3]
        when {
            articleId.isNotBlank() -> {
                pushStringAnnotation("article", articleId)
                withStyle(SpanStyle(color = VoenColors.secondary, fontWeight = FontWeight.SemiBold)) {
                    append(articleLabel)
                }
                pop()
            }
            boldText.isNotBlank() -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                append(boldText)
            }
        }
        cursor = match.range.last + 1
    }
    append(text.substring(cursor))
}
