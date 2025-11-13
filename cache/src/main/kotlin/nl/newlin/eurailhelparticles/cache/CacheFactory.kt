package nl.newlin.eurailhelparticles.cache

import android.content.Context
import java.io.File

/**
 * Factory for creating DiskCache instances on Android
 */
object CacheFactory {
    /**
     * Create a DiskCache instance for Android
     * 
     * @param context Android context
     * @param cacheName Name of the cache subdirectory
     * @param defaultTtlMillis Default TTL in milliseconds
     */
    fun create(
        context: Context,
        cacheName: String = "app_cache",
        defaultTtlMillis: Long = 3600_000 // 1 hour
    ): DiskCache {
        val cacheDir = File(context.cacheDir, cacheName)
        return DiskCache(cacheDir, defaultTtlMillis)
    }
}
