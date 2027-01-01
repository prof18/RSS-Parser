package com.prof18.rssparser

import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.test.runTest
import java.io.File
import java.net.InetSocketAddress
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ExternalEntityTest {
    @Test
    fun parseIgnoresExternalFilesButKeepsInlineEntities() = runTest {
        val file = File.createTempFile("rss-entity", ".txt")
        try {
            file.writeText("file contents")
            val channel = RssParser().parse(
                """
                <!DOCTYPE rss [
                    <!ENTITY name "Example">
                    <!ENTITY external SYSTEM "${file.toURI()}">
                ]>
                <rss version="2.0">
                    <channel><title>&name;[&external;] news</title></channel>
                </rss>
                """.trimIndent()
            )

            assertEquals("Example[] news", channel.title, "Only entities defined in the feed should contribute text")
        } finally {
            file.delete()
        }
    }

    @Test
    fun downloadedFeedDoesNotFetchExternalDtdOrEntities() = runTest {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        val baseUrl = "http://127.0.0.1:${server.address.port}"
        val feed = """
            <!DOCTYPE rss SYSTEM "$baseUrl/rss.dtd" [
                <!ENTITY % extra SYSTEM "$baseUrl/extra">
                %extra;
                <!ENTITY external SYSTEM "$baseUrl/text">
            ]>
            <rss version="2.0">
                <channel><title>Local[&external;] news</title></channel>
            </rss>
        """.trimIndent().toByteArray()
        val externalRequests = ConcurrentLinkedQueue<String>()
        server.createContext("/feed") { exchange ->
            exchange.sendResponseHeaders(200, feed.size.toLong())
            exchange.responseBody.use { it.write(feed) }
        }
        server.createContext("/") { exchange ->
            externalRequests.add(exchange.requestURI.path)
            exchange.sendResponseHeaders(200, -1)
            exchange.close()
        }
        server.start()
        try {
            val parser = RssParserBuilder(charset = Charsets.UTF_8).build()
            val channel = parser.getRssChannel("$baseUrl/feed")

            assertTrue(externalRequests.isEmpty(), "Unexpected external requests: $externalRequests")
            assertEquals("Local[] news", channel.title)
        } finally {
            server.stop(0)
        }
    }
}
