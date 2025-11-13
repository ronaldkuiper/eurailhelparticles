package nl.newlin.eurailhelparticles.network

import retrofit2.http.GET
import retrofit2.http.Path

interface HelpArticleApi {
    @GET("articles")
    suspend fun getArticles(): List<HelpArticleListResponse>

    @GET("articles/{id}")
    suspend fun getArticleDetail(@Path("id") id: String): HelpArticleDetailResponse
}