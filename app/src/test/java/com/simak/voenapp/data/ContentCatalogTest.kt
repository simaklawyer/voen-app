package com.simak.voenapp.data

import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.json.JSONArray

class ContentCatalogTest {
    private val root = Path.of("src/main/assets/content")

    @Test
    fun catalog_hasUniqueIdsAndKnownSections() {
        val sections = JSONArray(root.resolve("sections.json").toFile().readText())
        val sectionIds = (0 until sections.length()).map { sections.getJSONObject(it).getString("id") }.toSet()
        val articles = JSONArray(root.resolve("articles.json").toFile().readText())
        val ids = mutableSetOf<String>()
        for (index in 0 until articles.length()) {
            val article = articles.getJSONObject(index)
            assertTrue(ids.add(article.getString("id")), "Duplicate article id: ${article.getString("id")}")
            assertTrue(article.getString("sectionId") in sectionIds)
        }
    }

    @Test
    fun sectionArticleCounts_matchTheCatalog() {
        val sections = JSONArray(root.resolve("sections.json").toFile().readText())
        val articles = JSONArray(root.resolve("articles.json").toFile().readText())
        for (index in 0 until sections.length()) {
            val section = sections.getJSONObject(index)
            val sectionId = section.getString("id")
            val actualCount = (0 until articles.length()).count {
                articles.getJSONObject(it).getString("sectionId") == sectionId
            }
            assertEquals(actualCount, section.getInt("count"), "Incorrect article count for section: $sectionId")
        }
    }

    @Test
    fun newArticles_haveOriginalBodyDisclaimerAndSources() {
        val articles = JSONArray(root.resolve("articles.json").toFile().readText())
        val newIds = listOf(
            "money-12", "money-13", "health-9", "health-10", "service-11", "service-12",
            "housing-4", "housing-5", "housing-6", "family-6", "family-7", "benefits-3",
            "documents-3", "legal-7", "legal-8", "legal-9", "legal-10", "service-14", "housing-7", "health-11", "legal-11", "health-12", "emergency-5", "service-15", "service-16", "legal-12", "emergency-6", "after-2", "health-13", "service-17", "health-14", "health-15", "family-9", "legal-18", "legal-19"
        )
        val byId = (0 until articles.length()).associateBy(
            { articles.getJSONObject(it).getString("id") },
            { articles.getJSONObject(it) }
        )
        newIds.forEach { id ->
            val article = byId[id] ?: error("Missing new article: $id")
            assertFalse(article.optString("body").isBlank())
            assertTrue(article.getString("body").contains("Справочная информация, а не юридическая консультация"))
            if (id != "legal-18") assertTrue((article.optJSONArray("sourceUrls")?.length() ?: 0) >= (if (id in setOf("legal-9", "legal-10", "family-9", "legal-19")) 2 else 1))
        }
        assertEquals(newIds.size, newIds.count { it in byId })
    }

    @Test
    fun everyCatalogArticleHasFullTextAndImportedBodiesKeepTheirOrigin() {
        val articles = JSONArray(root.resolve("articles.json").toFile().readText())
        val missingBodies = mutableListOf<String>()
        val importedBodies = mutableListOf<String>()

        for (index in 0 until articles.length()) {
            val article = articles.getJSONObject(index)
            val id = article.getString("id")
            val body = article.optString("body")
            if (body.isBlank()) missingBodies += id
            if (article.optString("contentOrigin").isNotBlank()) {
                importedBodies += id
                assertTrue(article.getString("contentOrigin").startsWith("pravoboytsa/") || article.getString("contentOrigin").startsWith("user_upload/"))
                assertTrue(body.length >= 500, "Imported article is unexpectedly short: $id")
            }
        }

        assertTrue(missingBodies.isEmpty(), "Articles without full text: $missingBodies")
        assertEquals(89, articles.length())
        assertEquals(58, importedBodies.size)
    }

    @Test
    fun newReferenceAssets_haveExpectedRecordsAndSafeLabels() {
        val hospitalJson = root.resolve("hospital_directory.json").toFile().readText()
        val hospitals = org.json.JSONObject(hospitalJson)
        assertEquals(52, hospitals.getJSONArray("items").length())
        assertEquals("user_supplied_unverified", hospitals.getString("verificationStatus"))
        assertFalse(hospitalJson.contains("42600"), "Unit-specific contacts must not be published")
        val hospitalRows = hospitals.getJSONArray("items")
        for (index in 0 until hospitalRows.length()) {
            val item = hospitalRows.getJSONObject(index)
            assertTrue(item.getString("phone").matches(Regex("\\+7\\d{10}")), "Invalid normalized phone: ${item.getString("phone")}")
            assertFalse(item.getString("name").isBlank())
            assertFalse(item.getString("city").contains("в/ч", ignoreCase = true))
            assertFalse(item.getString("name").contains("в/ч", ignoreCase = true))
        }

        val courtPractice = org.json.JSONObject(root.resolve("court_practice.json").toFile().readText())
        val practiceRows = courtPractice.getJSONArray("items")
        assertEquals(13, practiceRows.length())
        val pointsById = (0 until practiceRows.length()).associate {
            val item = practiceRows.getJSONObject(it)
            item.getString("id") to item.getJSONArray("points").length()
        }
        assertEquals(15, pointsById["vs-17-2026"])
        assertEquals(5, pointsById["vs-1-2026"])
        assertTrue(pointsById.values.all { it > 0 })
        for (index in 0 until practiceRows.length()) {
            val item = practiceRows.getJSONObject(index)
            assertFalse(item.optString("summary").isBlank())
            val hasPublicSource = item.getJSONArray("sourceUrls").length() > 0
            val hasArchiveProvenance = !item.optString("sourceNote").isBlank()
            assertTrue(hasPublicSource || hasArchiveProvenance, "Missing source provenance: ${item.getString("id")}");
        }
    }

    @Test
    fun newThemes_areSearchableByTitleAndTags() {
        val articles = JSONArray(root.resolve("articles.json").toFile().readText())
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
        assertTrue("ротация" in haystack)
        assertTrue("объяснение" in haystack)
        assertTrue("сводный список" in haystack)
    }
}
