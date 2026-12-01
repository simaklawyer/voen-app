package com.simak.voenapp.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class IntentRouterTest {
    @Test
    fun injuryAndPaymentQuery_matchesRelevantTopics() {
        val matches = IntentRouter.match("После ранения не назначили выплату")

        assertTrue(matches.isNotEmpty())
        assertEquals("Ранение и выплаты", matches.first().title)
        assertTrue(matches.first().searchTerms.contains("ранение"))
    }

    @Test
    fun vvkQuery_matchesHealthTopic() {
        val matches = IntentRouter.match("Как обжаловать ВВК")

        assertTrue(matches.any { it.title == "ВВК и состояние здоровья" })
    }

    @Test
    fun missingPersonQuery_matchesEmergencyTopic() {
        val matches = IntentRouter.match("Военнослужащий пропал без вести")

        assertEquals("Пропал без вести или гибель", matches.first().title)
    }

    @Test
    fun blankQuery_returnsNoMatches() {
        assertTrue(IntentRouter.match("   ").isEmpty())
    }
}
