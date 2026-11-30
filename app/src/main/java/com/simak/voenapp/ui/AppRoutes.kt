package com.simak.voenapp.ui

object AppRoutes {
    const val welcome = "welcome"
    const val onboarding = "onboarding"
    const val home = "home"
    const val sections = "sections"
    const val search = "search"
    const val profile = "profile"
    const val notes = "notes"
    const val contacts = "contacts"
    const val navigator = "navigator"
    const val case = "case?stage={stage}"
    const val documents = "documents"
    const val calculations = "calculations"
    const val reference = "reference"
    const val article = "article/{articleId}"

    val bottomNavigation = listOf(home, sections, search, profile)

    fun casePath(stage: Int = 0): String = "case?stage=${stage.coerceIn(0, 6)}"
    fun articlePath(articleId: String): String = "article/${articleId.trim()}"
}
