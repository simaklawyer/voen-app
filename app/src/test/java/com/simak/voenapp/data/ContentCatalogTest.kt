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
            "documents-3", "legal-7", "legal-8", "legal-9", "legal-10", "service-14", "housing-7", "health-11", "legal-11", "health-12", "emergency-5", "service-15", "service-16", "legal-12", "emergency-6", "after-2", "health-13", "service-17", "health-14", "health-15", "family-9", "legal-18", "legal-19", "money-credit-discharge-2026", "family-two-pensions-54p", "cto-border-payments-2026", "money-contract-payment-400k-2026", "money-military-pension-share-2026", "legal-tax-benefits-svo-2026", "service-conscription-year-round-2026"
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
        assertEquals(96, articles.length())
        val legalSources = org.json.JSONObject(root.resolve("legal_sources.json").toFile().readText())
        val courtPractice = org.json.JSONObject(root.resolve("court_practice.json").toFile().readText())
        assertFalse(legalSources.has("lastUpdated"))
        assertFalse(courtPractice.has("lastUpdated"))
        assertEquals(58, importedBodies.size)
    }

    @Test
    fun newReferenceAssets_haveExpectedRecordsAndSafeLabels() {
        val hospitalJson = root.resolve("hospital_directory.json").toFile().readText()
        val hospitals = org.json.JSONObject(hospitalJson)
        assertEquals(52, hospitals.getJSONArray("items").length())
        assertFalse(hospitals.has("lastReviewed"))
        assertFalse(hospitals.has("verificationStatus"))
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
        assertEquals(7, practiceRows.length())
        val pointsById = (0 until practiceRows.length()).associate {
            val item = practiceRows.getJSONObject(it)
            item.getString("id") to item.getJSONArray("points").length()
        }
        assertEquals(15, pointsById["vs-17-2026"])
        assertEquals(5, pointsById["vs-1-2026"])
        assertTrue(pointsById.values.all { it > 0 })
        assertFalse("gov-835-2024" in pointsById, "A government resolution must not appear as a court decision")
        assertFalse("vs-theme-17-2026" in pointsById)
        assertFalse("vs-theme-1-2026-regional-svo" in pointsById)
        assertEquals(7, pointsById.keys.toSet().size)
        for (index in 0 until practiceRows.length()) {
            val item = practiceRows.getJSONObject(index)
            assertFalse(item.optString("summary").isBlank())
            val hasPublicSource = item.getJSONArray("sourceUrls").length() > 0
            val hasArchiveProvenance = !item.optString("sourceNote").isBlank()
            assertTrue(hasPublicSource || hasArchiveProvenance, "Missing source provenance: ${item.getString("id")}");
        }
    }

    @Test
    fun everyArticleHasSourceMetadataAndAudienceRoles() {
        val articles = JSONArray(root.resolve("articles.json").toFile().readText())
        val allowedRoles = setOf("Военнослужащий", "Член семьи", "Призывник")
        for (index in 0 until articles.length()) {
            val article = articles.getJSONObject(index)
            assertFalse(article.has("lastVerifiedDate"))
            assertFalse(article.has("updated"))
            assertTrue(article.has("normativeSource"))
            assertTrue(article.has("targetRoles"))
            assertTrue(article.has("reviewStatus"))
            val roles = article.getJSONArray("targetRoles")
            assertTrue(roles.length() > 0, "No audience for ${article.getString("id")}")
            for (j in 0 until roles.length()) assertTrue(roles.getString(j) in allowedRoles)
            val status = article.getString("reviewStatus")
            assertTrue(status in setOf("pending_review", "source_checked", "archive_source_only"))
        }
    }

    @Test
    fun restrictedDspExtractIsNotPublishedInArticleBodies() {
        val articles = JSONArray(root.resolve("articles.json").toFile().readText())
        for (index in 0 until articles.length()) {
            val article = articles.getJSONObject(index)
            val body = article.optString("body").lowercase()
            assertFalse("указаний минобороны (с пометкой" in body, "Restricted-source retelling in ${article.getString("id")}")
        }
    }

    @Test
    fun everyNormativeReferenceResolvesAndPublicUrlsAreSecure() {
        val sources = org.json.JSONObject(root.resolve("legal_sources.json").toFile().readText()).getJSONArray("items")
        val sourceIds = mutableSetOf<String>()
        for (index in 0 until sources.length()) {
            val source = sources.getJSONObject(index)
            assertTrue(sourceIds.add(source.getString("id")), "Duplicate legal source ID: ${source.getString("id")}")
            val url = source.optString("url")
            if (url.isNotBlank()) assertTrue(url.startsWith("https://"), "Non-HTTPS legal source: ${source.getString("id")}")
        }

        val articles = JSONArray(root.resolve("articles.json").toFile().readText())
        for (index in 0 until articles.length()) {
            val article = articles.getJSONObject(index)
            val refs = article.optJSONArray("normativeSource") ?: JSONArray()
            for (refIndex in 0 until refs.length()) {
                assertTrue(refs.getString(refIndex) in sourceIds,
                    "Unknown normativeSource ${refs.getString(refIndex)} in ${article.getString("id")}")
            }
            val urls = article.optJSONArray("sourceUrls") ?: JSONArray()
            for (urlIndex in 0 until urls.length()) {
                val url = urls.getString(urlIndex)
                assertTrue(url.startsWith("https://"), "Non-HTTPS article source in ${article.getString("id")}: $url")
            }
        }
    }

    @Test
    fun obsoleteOrder506IsOnlyReferencedAsSuperseded() {
        val articles = JSONArray(root.resolve("articles.json").toFile().readText())
        for (index in 0 until articles.length()) {
            val article = articles.getJSONObject(index)
            val body = article.optString("body").lowercase()
            val position = body.indexOf("№ 506")
            if (position >= 0) {
                val context = body.substring(maxOf(0, position - 260), minOf(body.length, position + 300))
                assertTrue(
                    listOf("заменил прежний", "прежний перечень", "утратил силу", "заменён", "заменен").any { it in context },
                    "Order 506 must be marked obsolete in ${article.getString("id")}"
                )
            }
        }
    }

    @Test
    fun threeMillionInjuryClaimsHaveDateAndScopeQualification() {
        val articles = JSONArray(root.resolve("articles.json").toFile().readText())
        val guardedIds = setOf("money-4", "money-8", "military-injury-payments-2026")
        val byId = (0 until articles.length()).associateBy(
            { articles.getJSONObject(it).getString("id") },
            { articles.getJSONObject(it) }
        )
        guardedIds.forEach { id ->
            val article = byId[id] ?: error("Missing payout article: $id")
            val body = article.getString("body").lowercase()
            assertTrue("3 000 000" in body || "3 млн" in body, "Expected historical/modern 3m amount in $id")
            when (id) {
                "money-4", "military-injury-payments-2026" -> {
                    assertTrue("12 ноября 2024" in body || "13 ноября 2024" in body, "Missing transition date in $id")
                    assertTrue("степени тяжести" in body || "тяжёлое" in body || "тяжелое" in body,
                        "Missing severity distinction in $id")
                }
                "money-8" -> assertTrue("октябре 2023" in body && "сегодня" in body,
                    "Historical case must be distinguished from current payment rules")
            }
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
