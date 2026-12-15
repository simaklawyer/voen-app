package com.simak.voenapp.ui.screens

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class Vvk850CatalogTest {
    @Test
    fun catalogueContainsAll35DistinctItems() {
        assertEquals(35, vvk850Catalog.size)
        assertEquals((1..35).toSet(), vvk850Catalog.map { it.number }.toSet())
        assertTrue(vvk850Catalog.all { it.title.isNotBlank() && it.detail.isNotBlank() })
    }

    @Test
    fun keyUpdatesFromOrder286AreRepresented() {
        assertTrue(vvk850Catalog.any { it.number == 2 && "гепатит" in it.detail.lowercase() })
        assertTrue(vvk850Catalog.any { it.number == 6 && "сахарный диабет" in it.title.lowercase() })
        assertTrue(vvk850Catalog.any { it.number == 7 && "посттравмат" in it.detail.lowercase() })
        assertTrue(vvk850Catalog.any { it.number == 35 && "инородное тело" in it.title.lowercase() })
    }
}
