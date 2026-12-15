package com.simak.voenapp.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AppRoutesTest {
    @Test
    fun contactsRoute_isStableAndDoesNotRequireArguments() {
        assertEquals("contacts", AppRoutes.contacts)
        assertTrue(AppRoutes.contacts.matches(Regex("^[a-z]+$")))
        assertFalse(AppRoutes.contacts.contains("{"))
        assertFalse(AppRoutes.contacts.contains("/"))
    }

    @Test
    fun contactsRoute_isNotBottomNavigationDestination() {
        assertFalse(AppRoutes.contacts in AppRoutes.bottomNavigation)
        assertTrue(AppRoutes.home in AppRoutes.bottomNavigation)
        assertTrue(AppRoutes.profile in AppRoutes.bottomNavigation)
    }

    @Test
    fun articlePath_preservesArticleIdAndUsesExpectedPattern() {
        assertEquals("article/money-1", AppRoutes.articlePath("money-1"))
        assertEquals("article/health-2", AppRoutes.articlePath("  health-2  "))
        assertEquals("article/{articleId}", AppRoutes.article)
    }

    @Test
    fun allPrimaryRoutes_areUnique() {
        val routes = listOf(
            AppRoutes.onboarding,
            AppRoutes.home,
            AppRoutes.sections,
            AppRoutes.search,
            AppRoutes.profile,
            AppRoutes.contacts,
            AppRoutes.navigator,
            AppRoutes.case,
            AppRoutes.documents,
            AppRoutes.calculations,
            AppRoutes.reference,
            AppRoutes.article
        )
        assertEquals(routes.size, routes.toSet().size)
    }
}
