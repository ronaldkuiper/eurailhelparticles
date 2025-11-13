package nl.newlin.eurailhelparticles.cache

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import java.io.File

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
            e.printStackTrace()
        }
    }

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

    fun clear() {
        try {
            cacheDir.listFiles()?.forEach { it.delete() }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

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
        val sanitizedKey = key.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return File(cacheDir, "$sanitizedKey.json")
    }
}
