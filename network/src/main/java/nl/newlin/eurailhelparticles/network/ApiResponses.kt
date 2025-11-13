package nl.newlin.eurailhelparticles.network

import kotlinx.serialization.Serializable

@Serializable
data class HelpArticleListResponse(
    val id: String,
    val title: String,
    val summary: String,
    val lastUpdated: Long
)

@Serializable
data class HelpArticleDetailResponse(
    val id: String,
    val content: String, // Markdown content
)

