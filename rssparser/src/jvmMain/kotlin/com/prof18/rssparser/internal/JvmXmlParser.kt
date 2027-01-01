package com.prof18.rssparser.internal

import com.prof18.rssparser.exception.RssParsingException
import com.prof18.rssparser.internal.atom.AtomFeedHandler
import com.prof18.rssparser.internal.rdf.RdfFeedHandler
import com.prof18.rssparser.internal.rss.RssFeedHandler
import com.prof18.rssparser.model.RssChannel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import org.xml.sax.Attributes
import org.xml.sax.InputSource
import org.xml.sax.SAXParseException
import org.xml.sax.helpers.DefaultHandler
import java.io.InputStream
import java.io.StringReader
import java.nio.charset.Charset
import javax.xml.parsers.SAXParserFactory

internal class JvmXmlParser(
    private val charset: Charset? = null,
    private val dispatcher: CoroutineDispatcher,
) : XmlParser {
    override suspend fun parseXML(input: ParserInput): RssChannel = withContext(dispatcher) {
        try {
            val parser = SAXParserFactory.newInstance().newSAXParser()
            val handler = SaxFeedHandler(input.baseUrl)

            if (charset != null) {
                val inputSource = InputSource(input.inputStream).apply {
                    encoding = charset.toString()
                }
                parser.parse(inputSource, handler)
            } else {
                parser.parse(input.inputStream, handler)
            }

            return@withContext handler.getChannel()
        } catch (exception: SAXParseException) {
            throw RssParsingException(
                message = "Something went wrong when parsing the feed. Please check if the XML is valid",
                cause = exception
            )
        } finally {
            input.inputStream.closeQuietly()
        }
    }

    override fun generateParserInputFromString(rawRssFeed: String): ParserInput {
        val cleanedXml = rawRssFeed.trim()
        val inputStream: InputStream = cleanedXml.byteInputStream(charset ?: Charsets.UTF_8)
        return ParserInput(inputStream)
    }
}

private class SaxFeedHandler(
    private val feedUrl: String?,
) : DefaultHandler() {
    private var feedHandler: FeedHandler? = null
    private val textBuilder: StringBuilder = StringBuilder()

    fun getChannel(): RssChannel =
        requireNotNull(feedHandler).buildRssChannel()

    // Keep DOCTYPE support without letting the feed open files or make network requests.
    override fun resolveEntity(publicId: String?, systemId: String?): InputSource =
        InputSource(StringReader(""))

    override fun startElement(
        uri: String?,
        localName: String?,
        qName: String?,
        attributes: Attributes?,
    ) {
        when (qName) {
            RssKeyword.RSS.value -> {
                feedHandler = RssFeedHandler()
            }
            AtomKeyword.ATOM.value -> {
                feedHandler = AtomFeedHandler(feedUrl)
            }
            RdfKeyword.RDF.value -> {
                feedHandler = RdfFeedHandler()
            }
            else -> {
                // Clear text builder only for known RSS/Atom/RDF tags
                // Don't clear for HTML tags within content to handle mismatched tag cases
                if (feedHandler?.shouldClearTextBuilder(qName) == true) {
                    textBuilder.clear()
                }
                feedHandler?.onStartRssElement(qName, attributes)
            }
        }
    }

    override fun endElement(
        uri: String?,
        localName: String?,
        qName: String?,
    ) {
        val text = textBuilder.toString().trim()
        feedHandler?.endElement(qName, text)
    }

    override fun characters(ch: CharArray, start: Int, length: Int) {
        textBuilder.append(String(ch, start, length))
    }
}
