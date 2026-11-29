package com.simak.voenapp.data.model

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ArticleModelTest {
    @Test
    fun articleWithoutBody_remainsExplicitlyIncomplete() {
        val meta = ArticleMeta(
            id = "test-article",
            updated = "ноябрь 2026",
            sectionId = "test",
            title = "Тестовый материал",
            summary = "Краткое описание",
            tags = emptyList()
        )

        assertTrue(Article(meta).body.isBlank())
    }

    @Test
    fun articleWithBody_preservesProvidedContent() {
        val body = "## Проверенный текст\nСодержание."
        val meta = ArticleMeta(
            id = "test-article",
            updated = "ноябрь 2026",
            sectionId = "test",
            title = "Тестовый материал",
            summary = "Краткое описание",
            tags = emptyList(),
            body = body
        )

        assertEquals(body, Article(meta).body)
    }
}
