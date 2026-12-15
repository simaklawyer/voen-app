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
    val sourceUrls: List<String> = emptyList(),
    val lastVerifiedDate: String? = null,
    val normativeSource: List<String> = emptyList(),
    val targetRoles: List<String> = emptyList(),
    val reviewStatus: String = "pending_review"
)

data class Article(
    val meta: ArticleMeta,
    val body: String = meta.body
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
