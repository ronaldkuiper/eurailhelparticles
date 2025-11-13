package nl.newlin.eurailhelparticles.app.cache

import android.content.Context
import nl.newlin.eurailhelparticles.cache.CacheFactory
import nl.newlin.eurailhelparticles.cache.DiskCache

/**
 * Singleton cache instance for the application
 */
object AppCache {
    private var instance: DiskCache? = null
    
    fun initialize(context: Context) {
        if (instance == null) {
            instance = CacheFactory.create(
                context = context.applicationContext,
                cacheName = "eurail_cache",
                defaultTtlMillis = 3600_000 // 1 hour
            )
        }
    }
    
    fun get(): DiskCache {
        return instance ?: throw IllegalStateException("AppCache not initialized. Call initialize() first.")
    }
}
