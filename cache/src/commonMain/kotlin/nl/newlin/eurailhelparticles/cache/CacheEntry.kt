package nl.newlin.eurailhelparticles.cache

import kotlinx.serialization.Serializable

@Serializable
data class CacheEntry<T>(
    val data: T,
    val timestamp: Long = System.currentTimeMillis()
)

sealed class CacheResult<out T> {
    data class Hit<T>(val data: T) : CacheResult<T>()
    data object Miss : CacheResult<Nothing>()
    data class Stale<T>(val data: T) : CacheResult<T>()
}

data class CacheStats(
    val entryCount: Int,
    val totalSizeBytes: Long
)
