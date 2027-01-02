# RSS Parser

[![Maven Central](https://maven-badges.herokuapp.com/maven-central/com.prof18.rssparser/rssparser/badge.svg?style=plastic)](https://maven-badges.herokuapp.com/maven-central/com.prof18.rssparser/rssparser)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
![API](https://img.shields.io/badge/API-21%2B-brightgreen.svg?style=flat)

**RSS Parser** is a Kotlin Multiplatform library for parsing RSS, Atom and RDF feeds. It supports Android, JVM, iOS, macOS, tvOS, watchOS, wasmJS and JS.

With **RSS Parser**, you can fetch plenty of useful information from any RSS channel, be it a blog, magazine, a YouTube channel or even a podcast feed.

## Table of Contents

- [Installation](#installation)
- [Important Notices](#important-notices)
    - [Artifact change](#artifact-change)
    - [Breaking changes](#breaking-changes)
- [Available data](#available-data)
- [Usage](#usage)
    - [Creating a RssParser instance](#creating-an-rssparser-instance)
        - [Builder](#builder)
    - [RSS Parsing from URL](#rss-parsing-from-url)
    - [RSS Parsing from string](#rss-parsing-from-string)
    - [Using the library in a Java project](#using-the-library-in-a-java-project)
- [Error handling](#error-handling)
- [Parser behavior notes](#parser-behavior-notes)
- [Sample projects](#sample-projects)
- [Migration from version 5](#migration-from-version-5)
- [Changelog](#changelog)
- [License](#license)
- [Apps using RSS Parser](#apps-using-rss-parser)

## Installation

RSS Parser is currently published to Maven Central, so add it to your project's repositories.

```kotlin
repositories {
    mavenCentral()
    // ...
}
```

Then, add the dependency to your common source set's dependencies.

```kotlin
commonMain {
    dependencies {
        // ...
        implementation("com.prof18.rssparser:rssparser:<latest-version>")
    }
}
```

If you are in an Android-only project, simply add the dependency:

```kotlin
dependencies {
    // ...
    implementation("com.prof18.rssparser:rssparser:<latest-version>")
}
```

## Important Notices

### Artifact change

Since February 2022, the library artifacts have been moved to MavenCentral. The group ID changed from `com.prof.rssparser` to `com.prof18.rssparser`.
Be sure to add the gradle dependency to your root `build.gradle` file.
```
allprojects {
    repositories {
        mavenCentral()
    }
}
```

### Breaking changes

#### Version 6.3.0

With the move to Kotlin 2.5, RSS Parser no longer publishes the `macosX64`, `tvosX64`, or `watchosX64` targets.
The Arm64 targets for these platforms and the `iosX64` target remain available.

#### Version 6.2.0

`RssItem` now exposes every `media:content` element through `rawMediaContents: List<RawMediaContent>`, and `RawMediaContent` gained `width` and `height`.
The last constructor and `copy` parameter of `RssItem` changed from `RawMediaContent?` to `List<RawMediaContent>`, so code that builds or destructures an `RssItem` by position must be updated.
`rawMediaContent` is still available, now deprecated and derived from `rawMediaContents.firstOrNull()`.

#### Version 6.1.0

If all the fields of the following classes are `null`:

- RssItem 
- RssImage 
- RawEnclosure 
- YoutubeChannelData 
- YoutubeItemData 
- ItunesChannelData 
- ItunesItemData 
- ItunesOwner

then the class will be `null`! 

Before, the class was populated with all the fields as null, which is not very clear.

#### Version 6.x

From version 6.0, RSSParser has become Multiplatform. This update brought some breaking changes:

- Some class names and packages have been changed. Check out the [migration guide](#migration-from-version-5) for further info.
- Caching of feeds is not supported anymore. After some consideration, I decided that the aim of this library is not meant to provide a caching solution for RSS feeds, but just to do the parsing. The user of the library should implement any caching/storing solutions their project requires.
- Support for Java with the `OnTaskCompleted` and `onError` callbacks has been dropped. You can still use the library in a Java project, but you will need to write some Kotlin code to handle Coroutines. More details in the [section below](#using-the-library-in-a-java-project).

[Here](https://github.com/prof18/RSS-Parser/blob/version-5/README.md) you can find the README for version 5 of RSSParser.

## Available data

The [`RssChannel` result object](https://github.com/prof18/RSS-Parser/blob/master/rssparser/src/commonMain/kotlin/com/prof18/rssparser/model/RssChannel.kt) provides the following data:

- Title
- Description
- Link
- Items
- Image (Title, Url, Link and Description)
- Last build data
- Update period
- Itunes Data:
  - Author
  - Categories
  - Duration  
  - Explicit
  - Image
  - Keywords
  - News Feed URL
  - Owner  
  - Subtitle
  - Summary
  - Type
- Youtube Data
  - Channel ID

Items support the following attributes:

- Title
- Author
- Description
- Content
- Image
- Link
- Publication Date
- Categories
- Audio
- Source (name and URL)
- GUID
- Video
- Comments URL
- Raw enclosure (URL, length and type)
- Raw media contents (URL, type, medium, width and height of every `media:content`)
- Itunes Data:
  - Author
  - Duration
  - Episode
  - Episode Type
  - Explicit
  - Image
  - Keywords
  - Subtitle
  - Summary
  - Season
- Youtube Data
  - Video ID
  - Video Title
  - Video URL
  - Thumbnail URL
  - Description
  - Views count
  - Likes count

## Usage

RssParser uses [Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) for all the asynchronous work.

### Creating an RssParser instance

An `RssParser` instance is the entry point of the library. 

It's possible to create an instance of `RssParser` directly in the common code, without having to pass any platform-specific dependencies. 

```kotlin
val rssParser: RssParser = RssParser()
```

#### Builder

An `RssParser` instance can also be built with a platform-specific `RssParserBuilder`. Some custom and optional fields can be provided to the builder.

**On Android and the JVM**, a custom `OkHttpClient` instance and a custom `Charset` can be provided. If an `OkHttpClient` instance is not provided, the library will create one. If no `Charset` is provided, it will automatically be inferred from the feed XML.

```kotlin
val builder = RssParserBuilder(
    callFactory = OkHttpClient(),
    charset = Charsets.UTF_8,
)
val rssParser = builder.build() 
```

**On iOS**, a custom `NSURLSession` instance can be provided. If an `NSURLSession` instance is not provided, the library will use the shared `NSURLSession`. 

```kotlin
val builder = RssParserBuilder(
    nsUrlSession = NSURLSession(),
)
val rssParser = builder.build() 
```

**On Web (JS/Wasm)**, a custom Ktor `HttpClient` instance can be provided. If a `HttpClient` instance is not provided, the library will create one.

```kotlin
val builder = RssParserBuilder(
    httpClient = HttpClient(),
)
val rssParser = builder.build()
```

### RSS Parsing from URL
To parse an RSS feed from a URL, the suspending `getRssChannel` function can be used.

```kotlin
val rssChannel: RssChannel = rssParser.getRssChannel("https://www.rssfeed.com")
```

### RSS Parsing from string

To parse an RSS feed from an XML string, the suspending `parse` function can be used

```kotlin
val xmlString: String = "xml-string"
val rssChannel: RssChannel = rssParser.parse(xmlString)
```

### Using the library in a Java project

The support for Java with the `OnTaskCompleted` and `onError` callbacks has been dropped.
However, you can still use the library in a Java project, but you will need to write some Kotlin code to handle Coroutines. 

You can transform a Coroutine into a `CompletableFuture` using the `future` extension function from
the `kotlinx-coroutines-core` library. 

```kotlin
private val bridgeScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

fun parseFeed(parser: RssParser, url: String): CompletableFuture<RssChannel> = bridgeScope.future {
    parser.getRssChannel(url)
}
```

then, in your Java code, you can use the `CompletableFuture` API to handle the result.

```java
RssParser parser = new RssParserBuilder().build();
try {
    RssChannel channel = parseFeed(parser, urlString).get();
    setChannel(channel);
} catch (Exception e) {
    e.printStackTrace();
    snackbar.postValue("An error has occurred. Please try again");
}
```
An implementation of these code snippets is available in the [Java sample](samples/java/src/main/java/com/prof/rssparser/sample/java/), in `CoroutineBridge.kt` and `MainViewModel.java`.

N.B. To use CompletableFuture, you need to have a minimum API level of 24.

If you prefer Guava's `ListenableFuture`, you can use the `listenableFuture` extension function 
from the `kotlinx-coroutines-guava` library. 
More info in the official documentation [here](https://github.com/Kotlin/kotlinx.coroutines/blob/master/integration/kotlinx-coroutines-guava/README.md).

## Error handling

When loading feeds from a URL, handle parsing and network failures explicitly:

```kotlin
try {
    val channel = rssParser.getRssChannel("https://example.com/feed.xml")
    // Use parsed channel
} catch (e: HttpException) {
    // Non-success HTTP status
    println("HTTP error ${e.code}: ${e.message}")
} catch (e: RssParsingException) {
    // XML could not be parsed even after fallback cleanup
    println("Parsing error: ${e.message}")
} catch (e: Throwable) {
    // I/O and platform-specific errors
    println("Unexpected error: ${e.message}")
}
```

## Parser behavior notes

- On the JVM, the parser accepts `DOCTYPE` declarations and expands inline entities. It treats external entities as empty and skips external DTDs without opening files or making network requests.
- If parsing fails with a `RssParsingException`, the parser retries with an additional malformed-XML cleanup pass.
- Item and channel image extraction uses fallbacks. For example, iTunes image values are used when RSS image tags are missing.
- For Atom links, feed and entry links prioritize `rel="alternate"`. Entry links also avoid non-article relations like `related` media links.
- YouTube metadata for `YoutubeItemData` is only extracted from the proper `media:group` scope.

## Sample projects

The repository contains three samples projects: a [multiplatform](/samples/multiplatform), 
an [Android](/samples/android) and an [Android with Java](samples/java) project to showcase the
usage in a multiplatform app and an Android one.

## Migration from version 5

Version 6 of the library introduced the following breaking changes:

- The main package name has been changed from `com.prof.rssparser` to `com.prof18.rssparser`;
- `com.prof.rssparser.Parser` has been moved and renamed to `com.prof18.rssparser.RssParser`;
- `com.prof.rssparser.Parser.Builder` has been moved and renamed to `com.prof18.rssparser.RssParserBuilder`;
- `com.prof.rssparser.Channel` has been moved and renamed to `com.prof18.rssparser.model.RssChannel`;
- `com.prof.rssparser.Article` has been moved and renamed to `com.prof18.rssparser.model.RssItem`;
- `com.prof.rssparser.HTTPException` has been moved and renamed to `com.prof18.rssparser.exception.HttpException`;
- `com.prof.rssparser.Image` has been moved and renamed to `com.prof18.rssparser.model.RssImage`;
- `com.prof.rssparser.ItunesOwner` has been moved to `com.prof18.rssparser.model.ItunesOwner`;
- `com.prof.rssparser.ItunesArticleData` has been moved and renamed to `com.prof18.rssparser.model.ItunesItemData`;
- `com.prof.rssparser.ItunesChannelData` has been moved to `com.prof18.rssparser.model.ItunesChannelData`;
- `getChannel()` has been renamed to `getRssChannel()`;
- `cancel()` is not available anymore, the cancellation can be handled by the caller.

## Changelog

From version 1.4.4 and above, the changelog is available in the [release section.](https://github.com/prof18/RSS-Parser/releases)

- 14 December 2017 - Little fixes on Error Management - Version 1.3.1
- 13 December 2017 - Improved Error Management - Version 1.3
- 10 December 2017 - Added support for the categories - Version 1.2
- 12 August 2017 - Fixed the Library Manifest and updated the dependencies - Version 1.1
- 18 June 2016 - First release  - Version 1.0

## License

```
Copyright 2016-2026 Marco Gomiero

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
```

## Apps using RSS Parser
If you are using RSS Parser in your app and would like to be listed here, please open a pull request!

<details>
  <summary>List of Apps using RSS Parser</summary>

* [FeedFlow](https://www.feedflow.dev)
* [ReLabs](https://github.com/theimpulson/ReLabs)
* [CapyReader](https://capyreader.com/)

</details>
