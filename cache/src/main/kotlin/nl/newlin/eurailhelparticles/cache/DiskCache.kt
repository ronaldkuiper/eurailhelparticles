package nl.newlin.eurailhelparticles.cache

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import java.io.File

/**
 * Disk-based cache with TTL support for serializable data
 * 
 * @param cacheDir Directory where cache files will be stored
 * @param defaultTtlMillis Default time-to-live in milliseconds (default: 1 hour)
 */
class DiskCache(
    @PublishedApi
    internal val cacheDir: File,
    @PublishedApi
    internal val defaultTtlMillis: Long = 3600_000 // 1 hour
) {
    @PublishedApi
    internal val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    init {
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
    }

    /**
     * Store data in cache with a key
     * 
     * @param key Unique identifier for the cached data
     * @param data Data to cache (must be serializable)
     * @param serializer Serializer for the data type
     */
    inline fun <reified T> put(
        key: String,
        data: T,
        serializer: KSerializer<T> = serializer()
    ) {
        try {
            val entry = CacheEntry(data)
            val entrySerializer = CacheEntry.serializer(serializer)
            val jsonString = json.encodeToString(entrySerializer, entry)
            
            val file = getCacheFile(key)
            file.writeText(jsonString)
        } catch (e: Exception) {
            // Log error but don't crash
            e.printStackTrace()
        }
    }

    /**
     * Retrieve data from cache
     * 
     * @param key Unique identifier for the cached data
     * @param ttlMillis Time-to-live in milliseconds (null = use default)
     * @param serializer Serializer for the data type
     * @return CacheResult indicating if data is Hit, Miss, or Stale
     */
    inline fun <reified T> get(
        key: String,
        ttlMillis: Long? = null,
        serializer: KSerializer<T> = serializer()
    ): CacheResult<T> {
        try {
            val file = getCacheFile(key)
            if (!file.exists()) {
                return CacheResult.Miss
            }

            val jsonString = file.readText()
            val entrySerializer = CacheEntry.serializer(serializer)
            val entry = json.decodeFromString(entrySerializer, jsonString)

            val ttl = ttlMillis ?: defaultTtlMillis
            val age = System.currentTimeMillis() - entry.timestamp

            return when {
                age < ttl -> CacheResult.Hit(entry.data)
                else -> CacheResult.Stale(entry.data)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return CacheResult.Miss
        }
    }

    /**
     * Check if cache entry exists and is fresh
     * 
     * @param key Unique identifier for the cached data
     * @param ttlMillis Time-to-live in milliseconds (null = use default)
     * @return true if entry exists and is not stale
     */
    fun isFresh(key: String, ttlMillis: Long? = null): Boolean {
        try {
            val file = getCacheFile(key)
            if (!file.exists()) {
                return false
            }

            val lastModified = file.lastModified()
            val ttl = ttlMillis ?: defaultTtlMillis
            val age = System.currentTimeMillis() - lastModified

            return age < ttl
        } catch (e: Exception) {
            return false
        }
    }

    /**
     * Remove a specific cache entry
     * 
     * @param key Unique identifier for the cached data
     */
    fun remove(key: String) {
        try {
            val file = getCacheFile(key)
            if (file.exists()) {
                file.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Clear all cache entries
     */
    fun clear() {
        try {
            cacheDir.listFiles()?.forEach { it.delete() }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Get cache statistics
     */
    fun getStats(): CacheStats {
        val files = cacheDir.listFiles() ?: emptyArray()
        val totalSize = files.sumOf { it.length() }
        return CacheStats(
            entryCount = files.size,
            totalSizeBytes = totalSize
        )
    }

    @PublishedApi
    internal fun getCacheFile(key: String): File {
        // Sanitize key to create valid filename
        val sanitizedKey = key.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return File(cacheDir, "$sanitizedKey.json")
    }
}

/**
 * Cache statistics
 */
data class CacheStats(
    val entryCount: Int,
    val totalSizeBytes: Long
)
