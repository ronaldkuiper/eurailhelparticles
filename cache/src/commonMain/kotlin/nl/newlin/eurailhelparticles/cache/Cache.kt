package nl.newlin.eurailhelparticles.cache

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer

class Cache(
    @PublishedApi
    internal val storage: CacheStorage,
    @PublishedApi
    internal val defaultTtlMillis: Long = 3600_000, // 1 hour
    @PublishedApi
    internal val timeProvider: () -> Long = { System.currentTimeMillis() }
) {
    @PublishedApi
    internal val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    inline fun <reified T> put(
        key: String,
        data: T,
        serializer: KSerializer<T> = serializer()
    ) {
        try {
            val timestamp = timeProvider()
            val entry = CacheEntry(data, timestamp)
            val entrySerializer = CacheEntry.serializer(serializer)
            val jsonString = json.encodeToString(entrySerializer, entry)
            
            storage.write(key, jsonString, timestamp)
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
            val stored = storage.read(key) ?: return CacheResult.Miss
            val (jsonString, _) = stored

            val entrySerializer = CacheEntry.serializer(serializer)
            val entry = json.decodeFromString(entrySerializer, jsonString)

            val ttl = ttlMillis ?: defaultTtlMillis
            val age = timeProvider() - entry.timestamp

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
        return try {
            val stored = storage.read(key) ?: return false
            val (_, timestamp) = stored
            
            val ttl = ttlMillis ?: defaultTtlMillis
            val age = timeProvider() - timestamp

            age < ttl
        } catch (e: Exception) {
            false
        }
    }

    fun remove(key: String) {
        storage.remove(key)
    }

    fun clear() {
        storage.clear()
    }

    fun getStats(): CacheStats {
        val (entryCount, totalSize) = storage.getStats()
        return CacheStats(
            entryCount = entryCount,
            totalSizeBytes = totalSize
        )
    }
}
