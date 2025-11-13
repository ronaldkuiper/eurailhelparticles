package nl.newlin.eurailhelparticles.feature.detail

import nl.newlin.eurailhelparticles.network.RetrofitClient

class HelpArticleDetailRepository {
    private val api = RetrofitClient.helpArticleApi

    suspend fun getArticleDetail(id: String): Result<String> {
        return try {
            Result.success(api.getArticleDetail(id).content)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}