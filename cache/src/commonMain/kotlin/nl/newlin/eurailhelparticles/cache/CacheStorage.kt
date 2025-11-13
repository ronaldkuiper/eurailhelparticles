package nl.newlin.eurailhelparticles.cache

interface CacheStorage {
    fun write(key: String, data: String, timestamp: Long)
    fun read(key: String): Pair<String, Long>?
    fun remove(key: String)
    fun clear()
}
