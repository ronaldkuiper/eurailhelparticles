package nl.newlin.eurailhelparticles.app.cache

import android.content.Context
import nl.newlin.eurailhelparticles.cache.Cache
import nl.newlin.eurailhelparticles.cache.CacheFactory

/**
 * Singleton cache instance for the application
 */
object AppCache {
    private var instance: Cache? = null
    
    fun initialize(context: Context) {
        if (instance == null) {
            instance = CacheFactory.create(
                context = context.applicationContext,
                cacheName = "eurail_cache",
                defaultTtlMillis = 3600_000 // 1 hour
            )
        }
    }
    
    fun get(): Cache {
        return instance ?: throw IllegalStateException("AppCache not initialized. Call initialize() first.")
    }
}
