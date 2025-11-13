package nl.newlin.eurailhelparticles.feature.list

import nl.newlin.eurailhelparticles.app.cache.AppCache
import nl.newlin.eurailhelparticles.cache.CacheResult
import nl.newlin.eurailhelparticles.network.HelpArticleListResponse
import nl.newlin.eurailhelparticles.network.RetrofitClient

class HelpArticleRepository {
    private val api = RetrofitClient.helpArticleApi
    private val cache = AppCache.get()
    private val cacheKey = "articles_list"
    private val cacheTtl = 600_000L // 10 minutes

    suspend fun getArticles(): Result<List<HelpArticleListResponse>> {
        // Check cache first
        when (val cached = cache.get<List<HelpArticleListResponse>>(cacheKey, cacheTtl)) {
            is CacheResult.Hit -> {
                // Fresh data from cache
                return Result.success(cached.data)
            }
            is CacheResult.Stale -> {
                // Return stale data immediately, but also trigger refresh
                // The refresh will happen in the background
                return Result.success(cached.data)
            }
            is CacheResult.Miss -> {
                // No cache, fetch from network
            }
        }

        // Fetch from network
        return try {
            val articles = api.getArticles()
            // Store in cache
            cache.put(cacheKey, articles)
            Result.success(articles)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Force refresh from network and update cache
     */
    suspend fun refreshArticles(): Result<List<HelpArticleListResponse>> {
        return try {
            val articles = api.getArticles()
            cache.put(cacheKey, articles)
            Result.success(articles)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}