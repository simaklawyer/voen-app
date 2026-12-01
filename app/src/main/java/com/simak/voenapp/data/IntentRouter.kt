package com.simak.voenapp.data

data class IntentMatch(
    val title: String,
    val searchTerms: String
)

/**
 * Local, deterministic topic matching for the navigator.
 * It selects relevant catalogue searches; it does not determine legal eligibility
 * or replace review of the underlying sources.
 */
object IntentRouter {
    private data class Rule(
        val title: String,
        val keywords: Set<String>,
        val searchTerms: String
    )

    private val rules = listOf(
        Rule("Ранение и выплаты", setOf("ранение", "ранен", "увеч", "травм", "страхов", "компенсац"), "ранение выплаты страховка"),
        Rule("ВВК и состояние здоровья", setOf("ввк", "комисс", "здоров", "годност", "инвалид", "лечен", "госпитал"), "ВВК здоровье обжалование"),
        Rule("Увольнение и контракт", setOf("увольн", "контракт", "исключен", "выслуг", "срок служб"), "увольнение контракт"),
        Rule("Рапорт и жалоба", setOf("рапорт", "жалоб", "прокурат", "суд", "обращен", "отказ", "бездейств"), "рапорт жалоба прокуратура суд"),
        Rule("Денежное довольствие", setOf("деньг", "довольств", "зарплат", "надбав", "начислен", "не плат", "задолж"), "денежное довольствие выплаты надбавки"),
        Rule("Жильё и военная ипотека", setOf("жиль", "ипотек", "нис", "субсид", "наем", "найм"), "жильё НИС военная ипотека"),
        Rule("Семья и дети", setOf("семь", "ребен", "дет", "алим", "пособ", "вдова", "кормилец"), "семья дети пособие выплаты"),
        Rule("Пропал без вести или гибель", setOf("пропал", "без вести", "гибел", "плен", "погиб", "поиск"), "пропал без вести гибель семья")
    )

    fun match(rawQuery: String): List<IntentMatch> {
        val query = rawQuery.lowercase().replace('ё', 'е').trim()
        if (query.isBlank()) return emptyList()

        return rules.mapNotNull { rule ->
            val score = rule.keywords.count { keyword -> query.contains(keyword) }
            if (score == 0) null else rule to score
        }
            .sortedByDescending { it.second }
            .take(2)
            .map { it.first.let { rule -> IntentMatch(rule.title, rule.searchTerms) } }
    }
}
