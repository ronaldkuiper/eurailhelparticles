package nl.newlin.eurailhelparticles.cache

import android.content.Context
import java.io.File

object CacheFactory {
    fun create(
        context: Context,
        cacheName: String = "app_cache",
        defaultTtlMillis: Long = 3600_000 // 1 hour
    ): Cache {
        val cacheDir = File(context.cacheDir, cacheName)
        val storage = FileCacheStorage(cacheDir)
        return Cache(storage, defaultTtlMillis)
    }
    
    @Deprecated("Use create() instead which returns the new Cache class")
    fun createDiskCache(
        context: Context,
        cacheName: String = "app_cache",
        defaultTtlMillis: Long = 3600_000 // 1 hour
    ): DiskCache {
        val cacheDir = File(context.cacheDir, cacheName)
        return DiskCache(cacheDir, defaultTtlMillis)
    }
}
