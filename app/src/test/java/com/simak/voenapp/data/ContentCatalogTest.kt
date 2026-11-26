package com.simak.voenapp.data

import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.json.JSONArray

class ContentCatalogTest {
    private val root = Path.of("app/src/main/assets/content")

    @Test
    fun catalog_hasUniqueIdsAndKnownSections() {
        val sections = JSONArray(Files.readString(root.resolve("sections.json")))
        val sectionIds = (0 until sections.length()).map { sections.getJSONObject(it).getString("id") }.toSet()
        val articles = JSONArray(Files.readString(root.resolve("articles.json")))
        val ids = mutableSetOf<String>()
        for (index in 0 until articles.length()) {
            val article = articles.getJSONObject(index)
            assertTrue(ids.add(article.getString("id")), "Duplicate article id: ${article.getString("id")}")
            assertTrue(article.getString("sectionId") in sectionIds)
        }
    }

    @Test
    fun newArticles_haveOriginalBodyDisclaimerAndSources() {
        val articles = JSONArray(Files.readString(root.resolve("articles.json")))
        val newIds = listOf(
            "money-12", "money-13", "health-9", "health-10", "service-11", "service-12",
            "housing-4", "housing-5", "housing-6", "family-6", "family-7", "benefits-3",
            "documents-3", "legal-7", "legal-8"
        )
        val byId = (0 until articles.length()).associateBy(
            { articles.getJSONObject(it).getString("id") },
            { articles.getJSONObject(it) }
        )
        newIds.forEach { id ->
            val article = byId[id] ?: error("Missing new article: $id")
            assertFalse(article.optString("body").isBlank())
            assertTrue(article.getString("body").contains("Справочная информация, а не юридическая консультация"))
            assertTrue((article.optJSONArray("sourceUrls")?.length() ?: 0) >= 2)
        }
        assertEquals(newIds.size, newIds.count { it in byId })
    }

    @Test
    fun newThemes_areSearchableByTitleAndTags() {
        val articles = JSONArray(Files.readString(root.resolve("articles.json")))
        val haystack = buildString {
            for (index in 0 until articles.length()) {
                val article = articles.getJSONObject(index)
                append(article.getString("title")).append(' ')
                val tags = article.getJSONArray("tags")
                for (tagIndex in 0 until tags.length()) append(tags.getString(tagIndex)).append(' ')
                append('\n')
            }
        }.lowercase()
        assertTrue("ввк" in haystack)
        assertTrue("нис" in haystack)
        assertTrue("рапорт" in haystack)
        assertTrue("жалоба" in haystack)
    }
}
