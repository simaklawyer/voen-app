package com.simak.voenapp.ui.screens

import org.json.JSONObject
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReferenceAssetsIntegrityTest {
    private fun readAsset(name: String): JSONObject =
        JSONObject(File("src/main/assets/content/$name").readText())

    @Test
    fun supportContactsHaveUniqueIdsAndVerifiedHttpsLinks() {
        val root = readAsset("support_contacts.json")
        val items = root.getJSONArray("items")
        assertEquals(18, items.length())

        val ids = mutableSetOf<String>()
        for (index in 0 until items.length()) {
            val item = items.getJSONObject(index)
            assertTrue(ids.add(item.getString("id")), "Duplicate contact id: ${item.optString("id")}")
            assertTrue(item.optString("name").isNotBlank())
            assertTrue(item.optString("description").isNotBlank())

            val phones = item.optJSONArray("phones")
            if (phones != null) {
                for (phoneIndex in 0 until phones.length()) {
                    val phone = phones.getJSONObject(phoneIndex)
                    assertTrue(phone.optString("dial").matches(Regex("\\+?[0-9]+")))
                }
            }

            val emails = item.optJSONArray("emails")
            if (emails != null) {
                for (emailIndex in 0 until emails.length()) {
                    val email = emails.getJSONObject(emailIndex).optString("address")
                    assertTrue(email.matches(Regex("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")), "Invalid email: $email")
                }
            }

            for (field in listOf("links", "sources")) {
                val links = item.optJSONArray(field) ?: continue
                for (linkIndex in 0 until links.length()) {
                    val url = links.getJSONObject(linkIndex).optString("url")
                    assertTrue(url.startsWith("https://"), "Non-HTTPS URL in ${item.optString("id")}: $url")
                }
            }
        }
    }

    @Test
    fun legalActLibraryHasUniqueIdsAndNewActsLinkToConsultantPlus() {
        val root = readAsset("legal_sources.json")
        assertEquals("14.12.2026", root.optString("lastUpdated"))
        val items = root.getJSONArray("items")
        assertEquals(51, items.length())

        val ids = mutableSetOf<String>()
        val newActIds = setOf(
            "323fz", "117fz", "8fz", "181fz", "2202i", "1fkz-military-courts", "61fz",
            "400fz", "166fz", "152fz", "324fz", "547fz"
        )

        for (index in 0 until items.length()) {
            val item = items.getJSONObject(index)
            val id = item.getString("id")
            assertTrue(ids.add(id), "Duplicate legal act id: $id")
            val url = item.optString("url")
            assertTrue(url.startsWith("https://"), "Invalid source URL for $id")
            if (id in newActIds) {
                assertTrue(url.contains("consultant.ru"), "New act must link to ConsultantPlus: $id")
            }
        }
        assertTrue(ids.containsAll(newActIds))
    }

    @Test
    fun homeDocumentCountMatchesActualTemplateCatalog() {
        assertEquals(34, documentTemplatesCount)
    }
}
