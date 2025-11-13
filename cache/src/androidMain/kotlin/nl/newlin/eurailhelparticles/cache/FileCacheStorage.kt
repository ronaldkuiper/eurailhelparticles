package nl.newlin.eurailhelparticles.cache

import java.io.File

class FileCacheStorage(
    private val cacheDir: File
) : CacheStorage {
    
    init {
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
    }
    
    override fun write(key: String, data: String, timestamp: Long) {
        try {
            val file = getCacheFile(key)
            val content = "$timestamp\n$data"
            file.writeText(content)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    override fun read(key: String): Pair<String, Long>? {
        return try {
            val file = getCacheFile(key)
            if (!file.exists()) {
                return null
            }
            
            val content = file.readText()
            val lines = content.split("\n", limit = 2)
            if (lines.size < 2) {
                return null
            }
            
            val timestamp = lines[0].toLongOrNull() ?: return null
            val data = lines[1]
            
            Pair(data, timestamp)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    
    override fun exists(key: String): Boolean {
        return try {
            getCacheFile(key).exists()
        } catch (e: Exception) {
            false
        }
    }
    
    override fun remove(key: String) {
        try {
            val file = getCacheFile(key)
            if (file.exists()) {
                file.delete()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    override fun clear() {
        try {
            cacheDir.listFiles()?.forEach { file ->
                if (file.isFile && file.extension == "json") {
                    file.delete()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    override fun getAllKeys(): List<String> {
        return try {
            cacheDir.listFiles()
                ?.filter { it.isFile && it.extension == "json" }
                ?.map { it.nameWithoutExtension }
                ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    override fun getStats(): Pair<Int, Long> {
        return try {
            val files = cacheDir.listFiles()?.filter { it.isFile && it.extension == "json" } ?: emptyList()
            val entryCount = files.size
            val totalSize = files.sumOf { it.length() }
            Pair(entryCount, totalSize)
        } catch (e: Exception) {
            Pair(0, 0L)
        }
    }
    
    private fun getCacheFile(key: String): File {
        val sanitizedKey = key.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return File(cacheDir, "$sanitizedKey.json")
    }
}
