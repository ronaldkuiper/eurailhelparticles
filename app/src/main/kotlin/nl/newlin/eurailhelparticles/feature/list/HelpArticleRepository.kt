package nl.newlin.eurailhelparticles.feature.list

import nl.newlin.eurailhelparticles.network.HelpArticleListResponse
import nl.newlin.eurailhelparticles.network.RetrofitClient

class HelpArticleRepository {
    private val api = RetrofitClient.helpArticleApi

    suspend fun getArticles(): Result<List<HelpArticleListResponse>> {
        return try {
            Result.success(api.getArticles())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}