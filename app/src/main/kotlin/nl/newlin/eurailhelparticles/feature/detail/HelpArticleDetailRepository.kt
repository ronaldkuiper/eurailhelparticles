package nl.newlin.eurailhelparticles.feature.detail

import nl.newlin.eurailhelparticles.app.cache.AppCache
import nl.newlin.eurailhelparticles.cache.CacheResult
import nl.newlin.eurailhelparticles.network.RetrofitClient

class HelpArticleDetailRepository {
    private val api = RetrofitClient.helpArticleApi
    private val cache = AppCache.get()
    private val cacheTtl = 3600_000L // 1 hour

    suspend fun getArticleDetail(id: String): Result<String> {
        val cacheKey = "article_detail_$id"
        
        // Check cache first
        when (val cached = cache.get<String>(cacheKey, cacheTtl)) {
            is CacheResult.Hit -> {
                // Fresh data from cache
                return Result.success(cached.data)
            }
            is CacheResult.Stale -> {
                // Return stale data immediately
                return Result.success(cached.data)
            }
            is CacheResult.Miss -> {
                // No cache, fetch from network
            }
        }

        // Fetch from network
        return try {
            val content = api.getArticleDetail(id).content
            // Store in cache
            cache.put(cacheKey, content)
            Result.success(content)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Force refresh from network and update cache
     */
    suspend fun refreshArticleDetail(id: String): Result<String> {
        val cacheKey = "article_detail_$id"
        return try {
            val content = api.getArticleDetail(id).content
            cache.put(cacheKey, content)
            Result.success(content)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}