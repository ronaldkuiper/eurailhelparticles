package nl.newlin.eurailhelparticles.cache

class InMemoryCacheStorage : CacheStorage {
    private val storage = mutableMapOf<String, Pair<String, Long>>()
    
    override fun write(key: String, data: String, timestamp: Long) {
        storage[key] = Pair(data, timestamp)
    }
    
    override fun read(key: String): Pair<String, Long>? {
        return storage[key]
    }
    
    override fun remove(key: String) {
        storage.remove(key)
    }
    
    override fun clear() {
        storage.clear()
    }
}
