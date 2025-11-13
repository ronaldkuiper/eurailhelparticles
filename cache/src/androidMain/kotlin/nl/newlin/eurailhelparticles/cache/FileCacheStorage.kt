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
            // this is simple, but elegant, we even support multiple newlines
            // as the timestamp is stored first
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
    
    private fun getCacheFile(key: String): File {
        return File(cacheDir, "$key.json")
    }
}
