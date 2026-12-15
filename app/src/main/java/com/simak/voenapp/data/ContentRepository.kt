package com.simak.voenapp.data

import android.content.Context
import com.simak.voenapp.data.model.ArticleMeta
import com.simak.voenapp.data.model.Article
import com.simak.voenapp.data.model.Section
import org.json.JSONArray
import java.util.Locale

class ContentRepository private constructor(
    val sections: List<Section>,
    val articles: List<ArticleMeta>
) {
    fun articlesForSection(sectionId: String): List<ArticleMeta> = articles.filter { it.sectionId == sectionId }

    fun article(articleId: String): Article? = articles.firstOrNull { it.id == articleId }?.let { meta ->
        Article(meta = meta, body = meta.body)
    }

    fun relatedArticles(articleId: String, limit: Int = 4): List<ArticleMeta> {
        val source = articles.firstOrNull { it.id == articleId } ?: return emptyList()
        return articles.asSequence()
            .filter { it.id != articleId }
            .map { candidate ->
                val sharedTags = source.tags.count { it in candidate.tags }
                val sameSection = if (source.sectionId == candidate.sectionId) 2 else 0
                candidate to (sharedTags + sameSection)
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(limit)
            .map { it.first }
            .toList()
    }

    fun search(rawQuery: String): List<ArticleMeta> {
        val queryTokens = tokenize(rawQuery)
        if (queryTokens.isEmpty()) return emptyList()
        return articles.mapNotNull { article ->
            val title = normalize(article.title)
            val summary = normalize(article.summary)
            val tags = article.tags.joinToString(" ").let(::normalize)
            val score = queryTokens.fold(0) { total, token ->
                total + when {
                    title.contains(token) -> 3
                    summary.contains(token) || tags.contains(token) -> 1
                    else -> 0
                }
            }
            if (score == 0) null else article to score
        }.sortedWith(compareByDescending<Pair<ArticleMeta, Int>> { it.second }.thenBy { it.first.title })
            .map { it.first }
    }

    private fun tokenize(value: String): List<String> = normalize(value)
        .split(Regex("\\s+"))
        .filter { it.length > 1 && it !in STOP_WORDS }
        .map(::stem)
        .distinct()

    private fun normalize(value: String): String = value.lowercase(Locale.ROOT)
        .replace('ё', 'е')
        .replace(Regex("[^\\p{L}\\p{N}\\s-]"), " ")
        .replace(Regex("\\s+"), " ")
        .trim()

    private fun stem(value: String): String {
        val suffixes = listOf("иями", "ами", "ого", "ему", "ов", "ев", "ах", "ях", "ы", "и", "а", "я", "у", "ю", "е")
        return suffixes.firstOrNull { value.length > it.length + 2 && value.endsWith(it) }
            ?.let { value.removeSuffix(it) } ?: value
    }

    companion object {
        private val STOP_WORDS = setOf("как", "что", "это", "для", "при", "или", "куда", "если", "после", "вас", "ваш", "есть", "по", "на", "из", "и", "в", "с")

        fun fromAssets(context: Context): ContentRepository {
            val sections = context.assets.open("content/sections.json").bufferedReader().use { reader ->
                parseSections(JSONArray(reader.readText()))
            }
            val articles = context.assets.open("content/articles.json").bufferedReader().use { reader ->
                parseArticles(JSONArray(reader.readText()))
            }
            return ContentRepository(sections, articles)
        }

        private fun parseSections(json: JSONArray): List<Section> = buildList {
            for (i in 0 until json.length()) {
                val item = json.getJSONObject(i)
                add(Section(item.getString("id"), item.getString("title"), item.getString("description"), item.getString("icon"), item.getInt("count")))
            }
        }

        private fun parseArticles(json: JSONArray): List<ArticleMeta> = buildList {
            for (i in 0 until json.length()) {
                val item = json.getJSONObject(i)
                val tags = buildList {
                    val array = item.optJSONArray("tags") ?: JSONArray()
                    for (tagIndex in 0 until array.length()) add(array.getString(tagIndex))
                }
                val sourceUrls = buildList {
                    val array = item.optJSONArray("sourceUrls") ?: JSONArray()
                    for (sourceIndex in 0 until array.length()) add(array.getString(sourceIndex))
                }
                val normativeSource = buildList {
                    val array = item.optJSONArray("normativeSource") ?: JSONArray()
                    for (sourceIndex in 0 until array.length()) add(array.getString(sourceIndex))
                }
                val targetRoles = buildList {
                    val array = item.optJSONArray("targetRoles") ?: JSONArray()
                    for (roleIndex in 0 until array.length()) add(array.getString(roleIndex))
                }
                add(ArticleMeta(
                    item.getString("id"),
                    item.getString("updated"),
                    item.getString("sectionId"),
                    item.getString("title"),
                    item.getString("summary"),
                    tags,
                    item.optString("body"),
                    sourceUrls,
                    item.optString("lastVerifiedDate").takeIf { it.isNotBlank() && it != "null" },
                    normativeSource,
                    targetRoles,
                    item.optString("reviewStatus", "pending_review")
                ))
            }
        }
    }
}
