package nl.newlin.eurailhelparticles.cache

class InMemoryCacheStorage : CacheStorage {
    private val storage = mutableMapOf<String, Pair<String, Long>>()
    
    override fun write(key: String, data: String, timestamp: Long) {
        storage[key] = Pair(data, timestamp)
    }
    
    override fun read(key: String): Pair<String, Long>? {
        return storage[key]
    }
    
    override fun exists(key: String): Boolean {
        return storage.containsKey(key)
    }
    
    override fun remove(key: String) {
        storage.remove(key)
    }
    
    override fun clear() {
        storage.clear()
    }
    
    override fun getAllKeys(): List<String> {
        return storage.keys.toList()
    }
    
    override fun getStats(): Pair<Int, Long> {
        val entryCount = storage.size
        val totalSize = storage.values.sumOf { (data, _) -> 
            data.length.toLong() 
        }
        return Pair(entryCount, totalSize)
    }
}
