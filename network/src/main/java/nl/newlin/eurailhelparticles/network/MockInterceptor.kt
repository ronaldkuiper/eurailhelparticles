package nl.newlin.eurailhelparticles.network

import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import kotlin.random.Random

class MockInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val path = request.url.encodedPath
        
        // Simulate network delay (500ms to 2000ms)
        val delay = Random.nextLong(500, 2000)
        Thread.sleep(delay)
        
        // 20% chance of server error
        val shouldError = Random.nextFloat() < 0.2
        
        if (shouldError) {
            return Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(500)
                .message("Internal Server Error")
                .body("""{"error": "Internal server error occurred"}""".toResponseBody("application/json".toMediaTypeOrNull()))
                .build()
        }
        
        // Mock response based on the endpoint
        val (responseCode, responseBody) = when {
            path.endsWith("/articles") -> {
                200 to getMockArticlesList()
            }
            path.matches(Regex(".*/articles/\\d+")) -> {
                val articleId = path.substringAfterLast("/")
                200 to getMockArticleDetail(articleId)
            }
            else -> {
                404 to """{ "error": "Not found" }"""
            }
        }
        
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(responseCode)
            .message(if (responseCode == 200) "OK" else "Not Found")
            .body(responseBody.toResponseBody("application/json".toMediaTypeOrNull()))
            .build()
    }
    
    private fun getMockArticlesList(): String {
        return """
        [
          {
            "id": "1",
            "title": "How to activate your Eurail Pass",
            "summary": "Learn the simple steps to activate your Eurail Pass before your first train journey.",
            "lastUpdated": 1731024000000
          },
          {
            "id": "2",
            "title": "Making seat reservations",
            "summary": "Find out when and how to make seat reservations for high-speed and night trains.",
            "lastUpdated": 1730937600000
          },
          {
            "id": "3",
            "title": "Understanding travel days",
            "summary": "Everything you need to know about how travel days work with your Eurail Pass.",
            "lastUpdated": 1730851200000
          },
          {
            "id": "4",
            "title": "Night train travel tips",
            "summary": "Get the most out of your overnight train journeys with these helpful tips.",
            "lastUpdated": 1730764800000
          },
          {
            "id": "5",
            "title": "Mobile Pass vs Paper Pass",
            "summary": "Compare the benefits of mobile and paper passes to choose what works best for you.",
            "lastUpdated": 1730678400000
          },
          {
            "id": "6",
            "title": "Test without details",
            "summary": "This details wont load",
            "lastUpdated": 1730678400000
          }
        ]
        """.trimIndent()
    }
    
    private fun getMockArticleDetail(id: String): String {
        val content = when (id) {
            "1" -> """
                # How to activate your Eurail Pass
                
                Activating your Eurail Pass is a crucial step before you start your journey.
                
                ## Steps to activate:
                
                1. **Before your first train journey**: Your Pass must be activated before you board your first train
                2. **At a train station**: Visit any European train station ticket office
                3. **Show your documents**: Present your Pass and passport
                4. **Receive validation**: Staff will stamp and validate your Pass
                
                ## Important notes:
                
                - Mobile Passes can be activated in the Rail Planner app
                - Activation is free of charge
                - Once activated, the validity period starts immediately
                
                For more help, contact our customer service team.
            """.trimIndent()
            "2" -> """
                # Making seat reservations
                
                Some trains require seat reservations in addition to your Eurail Pass.
                
                ## When reservations are required:
                
                - High-speed trains (TGV, Eurostar, Thalys)
                - Night trains with sleeping accommodations
                - Some scenic routes
                
                ## How to reserve:
                
                1. Book online through our reservation service
                2. Reserve at train station ticket offices
                3. Use the Rail Planner app
                
                Reservation fees vary by train and route.
            """.trimIndent()
            "3" -> """
                # Understanding travel days
                
                Your Eurail Pass includes a specific number of travel days.
                
                ## What counts as a travel day:
                
                - Any day you board a train with your Pass
                - Overnight trains: only the departure date counts
                - Multiple trains on the same day = 1 travel day
                
                ## Tips:
                
                - Plan your itinerary to maximize travel days
                - Consider continuous passes for extensive travel
                - Use non-travel days to explore cities
            """.trimIndent()
            "4" -> """
                # Night train travel tips
                
                Night trains are a great way to save time and accommodation costs.
                
                ## What to bring:
                
                - Earplugs and eye mask
                - Light snacks and water
                - Comfortable clothes
                - Valuables in a secure bag
                
                ## Accommodation types:
                
                - **Couchette**: Shared compartment with bunks
                - **Sleeper**: Private cabin with beds
                - **Seat**: Reclining seat option
                
                Book early for the best prices and availability!
            """.trimIndent()
            "5" -> """
                # Mobile Pass vs Paper Pass
                
                Choose between a mobile or paper Eurail Pass.
                
                ## Mobile Pass benefits:
                
                - Instant delivery
                - Easy to manage in the app
                - No risk of losing a physical pass
                - Add travel days on the go
                
                ## Paper Pass benefits:
                
                - No need for smartphone
                - Works without battery or internet
                - Traditional travel experience
                
                Both options offer the same travel benefits and coverage.
            """.trimIndent()
            else -> "# Article not found\n\nThe requested article could not be found."
        }
        
        return """
        {
          "id": "$id",
          "content": ${escapeJson(content)}
        }
        """.trimIndent()
    }
    
    private fun escapeJson(str: String): String {
        return "\"" + str
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t") + "\""
    }
}
