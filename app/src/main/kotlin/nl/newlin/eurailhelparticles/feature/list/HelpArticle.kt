package nl.newlin.eurailhelparticles.feature.list

import kotlinx.serialization.Serializable

@Serializable
data class HelpArticle(
    val id: String,
    val title: String,
    val summery: String,
    val lastUpdated: Long, // epoch millis (UTC)
)