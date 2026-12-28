package com.prof18.rssparser.atom

import com.prof18.rssparser.XmlParserTestExecutor
import com.prof18.rssparser.model.RssChannel
import com.prof18.rssparser.model.RssItem
import com.prof18.rssparser.parseFeed
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class XmlParserAtomBloggerTest : XmlParserTestExecutor() {

    private val expectedChannel = RssChannel(
        title = "Example Blog",
        link = "https://example.blogspot.com/",
        description = "A blog on Blogger",
        image = null,
        lastBuildDate = "2026-10-05T10:00:00.000+02:00",
        updatePeriod = null,
        itunesChannelData = null,
        youtubeChannelData = null,
        items = listOf(
            RssItem(
                guid = "tag:blogger.com,1999:blog-1234567890.post-1",
                title = "First post",
                author = "Jane Doe",
                link = "https://example.blogspot.com/2026/10/first-post.html",
                pubDate = "2026-10-05T09:00:00.000+02:00",
                description = null,
                content = "Hello from Blogger.",
                image = null,
                audio = null,
                video = null,
                sourceName = null,
                sourceUrl = null,
                categories = listOf(),
                itunesItemData = null,
                commentsUrl = null,
                youtubeItemData = null,
                rawEnclosure = null,
            )
        )
    )

    @Test
    fun channelIsParsedCorrectly() = runTest {
        val channel = parseFeed("atom-feed-blogger.xml")
        assertEquals(expectedChannel, channel)
    }
}
