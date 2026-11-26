package com.simak.voenapp.data.model

data class Section(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    val count: Int
)

data class ArticleMeta(
    val id: String,
    val updated: String,
    val sectionId: String,
    val title: String,
    val summary: String,
    val tags: List<String>,
    val body: String = "",
    val sourceUrls: List<String> = emptyList()
)

data class Article(
    val meta: ArticleMeta,
    val body: String = meta.body.ifBlank { "Материал готовится к публикации. Следите за обновлениями каталога." }
)

data class NoteNode(
    val id: String,
    val title: String,
    val text: String,
    val x: Float,
    val y: Float,
    val colorKey: String = "green"
)

data class DiagramEdge(val from: String, val to: String)
