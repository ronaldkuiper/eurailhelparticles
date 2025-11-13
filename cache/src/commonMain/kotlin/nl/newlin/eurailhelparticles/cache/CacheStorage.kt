package nl.newlin.eurailhelparticles.cache

interface CacheStorage {
    fun write(key: String, data: String, timestamp: Long)
    fun read(key: String): Pair<String, Long>?
    fun exists(key: String): Boolean
    fun remove(key: String)
    fun clear()
    fun getAllKeys(): List<String>
    fun getStats(): Pair<Int, Long>
}
