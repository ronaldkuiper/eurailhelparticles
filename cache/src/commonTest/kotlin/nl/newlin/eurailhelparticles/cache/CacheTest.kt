package nl.newlin.eurailhelparticles.cache

import kotlinx.serialization.Serializable
import kotlin.test.*

class CacheTest {
    
    private lateinit var cache: Cache
    private var currentTime = 0L
    
    @Serializable
    data class TestData(
        val id: String,
        val value: Int,
        val name: String
    )
    
    @BeforeTest
    fun setup() {
        currentTime = 1000L
        cache = Cache(
            storage = InMemoryCacheStorage(),
            defaultTtlMillis = 500,
            timeProvider = { currentTime }
        )
    }
    
    @Test
    fun `test cache miss when data does not exist`() {
        val key = "nonexistent_key"
        
        val result = cache.get<TestData>(key)
        
        assertTrue(result is CacheResult.Miss, "Expected CacheResult.Miss")
    }
    
    @Test
    fun `test cache hit when data is fresh`() {
        val key = "test_key"
        val testData = TestData(id = "123", value = 42, name = "Test")
        
        cache.put(key, testData)
        val result = cache.get<TestData>(key)
        
        assertTrue(result is CacheResult.Hit, "Expected CacheResult.Hit")
        if (result is CacheResult.Hit) {
            assertEquals("123", result.data.id)
            assertEquals(42, result.data.value)
            assertEquals("Test", result.data.name)
        }
    }
    
    @Test
    fun `test cache stale when data is expired`() {
        val key = "stale_key"
        val testData = TestData(id = "456", value = 99, name = "Stale")
        
        cache.put(key, testData)
        
        currentTime += 600
        
        val result = cache.get<TestData>(key)
        
        assertTrue(result is CacheResult.Stale, "Expected CacheResult.Stale but got ${result::class.simpleName}")
        if (result is CacheResult.Stale) {
            assertEquals("456", result.data.id)
            assertEquals(99, result.data.value)
            assertEquals("Stale", result.data.name)
        }
    }
    
    @Test
    fun `test cache with custom TTL`() {
        val key = "custom_ttl_key"
        val testData = TestData(id = "789", value = 100, name = "Custom")
        
        cache.put(key, testData)
        
        currentTime += 100
        val result = cache.get<TestData>(key, ttlMillis = 50)
        
        assertTrue(result is CacheResult.Stale, "Expected CacheResult.Stale with custom TTL")
    }
    
    @Test
    fun `test cache with long custom TTL remains fresh`() {
        val key = "long_ttl_key"
        val testData = TestData(id = "999", value = 200, name = "Long")
        
        cache.put(key, testData)
        
        currentTime += 300
        val result = cache.get<TestData>(key, ttlMillis = 10_000)
        
        assertTrue(result is CacheResult.Hit, "Expected CacheResult.Hit with long TTL")
    }
    
    @Test
    fun `test isFresh returns true for fresh data`() {
        val key = "fresh_check_key"
        val testData = TestData(id = "111", value = 50, name = "Fresh")
        
        cache.put(key, testData)
        
        val isFresh = cache.isFresh(key)
        
        assertTrue(isFresh, "Data should be fresh")
    }
    
    @Test
    fun `test isFresh returns false for stale data`() {
        val key = "stale_check_key"
        val testData = TestData(id = "222", value = 75, name = "Stale")
        
        cache.put(key, testData)
        
        currentTime += 600
        val isFresh = cache.isFresh(key)
        
        assertFalse(isFresh, "Data should be stale")
    }
    
    @Test
    fun `test isFresh returns false for missing data`() {
        val key = "missing_key"
        
        val isFresh = cache.isFresh(key)
        
        assertFalse(isFresh, "Missing data should not be fresh")
    }
    
    @Test
    fun `test remove deletes cache entry`() {
        val key = "remove_key"
        val testData = TestData(id = "333", value = 25, name = "Remove")
        
        cache.put(key, testData)
        
        cache.remove(key)
        val result = cache.get<TestData>(key)
        
        assertTrue(result is CacheResult.Miss, "Expected CacheResult.Miss after removal")
    }
    
    @Test
    fun `test clear removes all cache entries`() {
        cache.put("key1", TestData("1", 1, "One"))
        cache.put("key2", TestData("2", 2, "Two"))
        cache.put("key3", TestData("3", 3, "Three"))
        
        cache.clear()
        
        assertTrue(cache.get<TestData>("key1") is CacheResult.Miss)
        assertTrue(cache.get<TestData>("key2") is CacheResult.Miss)
        assertTrue(cache.get<TestData>("key3") is CacheResult.Miss)
    }
    
    @Test
    fun `test cache stats after operations`() {
        cache.put("stats1", TestData("1", 10, "Stats1"))
        cache.put("stats2", TestData("2", 20, "Stats2"))
        cache.put("stats3", TestData("3", 30, "Stats3"))
        
        val stats = cache.getStats()
        
        assertEquals(3, stats.entryCount, "Should have 3 entries")
        assertTrue(stats.totalSizeBytes > 0, "Total size should be greater than 0")
    }
    
    @Test
    fun `test cache handles complex nested data structures`() {
        @Serializable
        data class ComplexData(
            val items: List<TestData>,
            val metadata: Map<String, String>
        )
        
        val key = "complex_key"
        val complexData = ComplexData(
            items = listOf(
                TestData("1", 100, "First"),
                TestData("2", 200, "Second"),
                TestData("3", 300, "Third")
            ),
            metadata = mapOf(
                "version" to "1.0",
                "author" to "Test"
            )
        )
        
        cache.put(key, complexData)
        val result = cache.get<ComplexData>(key)
        
        assertTrue(result is CacheResult.Hit, "Expected CacheResult.Hit")
        if (result is CacheResult.Hit) {
            assertEquals(3, result.data.items.size)
            assertEquals("First", result.data.items[0].name)
            assertEquals("1.0", result.data.metadata["version"])
        }
    }
    
    @Test
    fun `test staleness at exact TTL boundary`() {
        val key = "boundary_key"
        val testData = TestData("boundary", 1, "Boundary")
        
        cache.put(key, testData)
        
        currentTime += 500
        val result = cache.get<TestData>(key)
        
        assertTrue(result is CacheResult.Stale, "Data should be stale at TTL boundary")
    }
    
    @Test
    fun `test staleness just before TTL boundary`() {
        val key = "before_boundary_key"
        val testData = TestData("before", 2, "Before")
        
        cache.put(key, testData)
        
        currentTime += 499
        val result = cache.get<TestData>(key)
        
        assertTrue(result is CacheResult.Hit, "Data should be fresh just before TTL")
    }
    
    @Test
    fun `test multiple get operations do not affect staleness`() {
        val key = "multi_get_key"
        val testData = TestData("multi", 42, "MultiGet")
        
        cache.put(key, testData)
        
        val result1 = cache.get<TestData>(key)
        currentTime += 100
        val result2 = cache.get<TestData>(key)
        currentTime += 100
        val result3 = cache.get<TestData>(key)
        
        assertTrue(result1 is CacheResult.Hit, "First get should be Hit")
        assertTrue(result2 is CacheResult.Hit, "Second get should be Hit")
        assertTrue(result3 is CacheResult.Hit, "Third get should be Hit")
    }
    
    @Test
    fun `test cache with zero TTL is immediately stale`() {
        val zeroTtlCache = Cache(
            storage = InMemoryCacheStorage(),
            defaultTtlMillis = 0,
            timeProvider = { currentTime }
        )
        val key = "zero_ttl_key"
        val testData = TestData("zero", 0, "Zero")
        
        zeroTtlCache.put(key, testData)
        
        val result = zeroTtlCache.get<TestData>(key)
        
        assertTrue(result is CacheResult.Stale, "Data with zero TTL should be immediately stale")
    }
}
