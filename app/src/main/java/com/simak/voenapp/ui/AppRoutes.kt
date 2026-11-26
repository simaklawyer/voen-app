package com.simak.voenapp.ui

object AppRoutes {
    const val onboarding = "onboarding"
    const val home = "home"
    const val sections = "sections"
    const val search = "search"
    const val profile = "profile"
    const val notes = "notes"
    const val contacts = "contacts"
    const val navigator = "navigator"
    const val case = "case"
    const val documents = "documents"
    const val calculations = "calculations"
    const val article = "article/{articleId}"

    val bottomNavigation = listOf(home, sections, search, profile)

    fun articlePath(articleId: String): String = "article/${articleId.trim()}"
}
