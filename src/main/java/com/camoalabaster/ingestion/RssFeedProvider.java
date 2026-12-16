package com.camoalabaster.ingestion;

import com.camoalabaster.model.Headline;
import com.rometools.rome.feed.synd.SyndEntry;
import com.rometools.rome.feed.synd.SyndFeed;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

public class RssFeedProvider implements FeedProvider {

    private final String sourceName;
    private final URI feedUri;
    private final int maxItems;
    private final HttpClient httpClient;

    public RssFeedProvider(String sourceName, String feedUrl, int maxItems) {
        this(sourceName, URI.create(feedUrl), maxItems, HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build());
    }

    RssFeedProvider(String sourceName, URI feedUri, int maxItems, HttpClient httpClient) {
        this.sourceName = sourceName;
        this.feedUri = feedUri;
        this.maxItems = maxItems;
        this.httpClient = httpClient;
    }

    @Override
    public String sourceName() {
        return sourceName;
    }

    @Override
    public List<Headline> fetch() {
        try {
            HttpRequest request = HttpRequest.newBuilder(feedUri)
                    .header("User-Agent", "CamoAlabasterBot/0.1 (+https://github.com)")
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new RuntimeException("HTTP " + response.statusCode());
            }
            return parseXml(response.body());
        } catch (Exception e) {
            throw new RuntimeException("RSS fetch error for " + sourceName, e);
        }
    }

    List<Headline> parseXml(String xmlContent) throws Exception {
        try (InputStream stream = new ByteArrayInputStream(xmlContent.getBytes(StandardCharsets.UTF_8));
             XmlReader reader = new XmlReader(stream)) {
            SyndFeed feed = new SyndFeedInput().build(reader);
            Instant now = Instant.now();

            return feed.getEntries().stream()
                    .limit(maxItems)
                    .map(SyndEntry::getTitle)
                    .filter(title -> title != null && !title.isBlank())
                    .map(title -> new Headline(sourceName, title.trim(), feedUri.toString(), now))
                    .toList();
        }
    }
}