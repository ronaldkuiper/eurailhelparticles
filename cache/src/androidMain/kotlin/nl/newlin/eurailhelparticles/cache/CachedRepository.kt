package nl.newlin.eurailhelparticles.cache

/**
 * Example base class for repositories with caching support
 * 
 * This demonstrates a common pattern for implementing cache-aside strategy:
 * 1. Check cache first
 * 2. If miss, fetch from source
 * 3. Store in cache
 * 4. Return data
 */
abstract class CachedRepository<T>(
    protected val cache: DiskCache
) {
    /**
     * Get data with cache-aside pattern
     * 
     * @param key Cache key
     * @param ttlMillis TTL for this specific request
     * @param fetchFromSource Function to fetch data if cache misses
     * @return The data (from cache or source)
     */
    protected suspend inline fun <reified T> getWithCache(
        key: String,
        ttlMillis: Long? = null,
        crossinline fetchFromSource: suspend () -> T
    ): T {
        // Try cache first
        when (val cached = cache.get<T>(key, ttlMillis)) {
            is CacheResult.Hit -> {
                return cached.data
            }
            is CacheResult.Stale -> {
                // Return stale data but trigger refresh in background
                // Note: In production, you might want to use a coroutine scope
                // to refresh in the background
                return cached.data
            }
            is CacheResult.Miss -> {
                // Fetch from source and cache
                val data = fetchFromSource()
                cache.put(key, data)
                return data
            }
        }
    }

    /**
     * Invalidate cache for a specific key
     */
    protected fun invalidate(key: String) {
        cache.remove(key)
    }

    /**
     * Clear all cache
     */
    protected fun clearCache() {
        cache.clear()
    }
}
