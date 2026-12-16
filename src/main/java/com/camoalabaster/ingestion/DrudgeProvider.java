package com.camoalabaster.ingestion;

import com.camoalabaster.model.Headline;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class DrudgeProvider implements FeedProvider {

    private static final String DEFAULT_URL = "https://drudgereport.com";
    private final URI siteUri;
    private final int maxItems;
    private final HttpClient httpClient;

    public DrudgeProvider(int maxItems) {
        this(URI.create(DEFAULT_URL), maxItems, HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build());
    }

    DrudgeProvider(URI siteUri, int maxItems, HttpClient httpClient) {
        this.siteUri = siteUri;
        this.maxItems = maxItems;
        this.httpClient = httpClient;
    }

    @Override
    public String sourceName() {
        return "Drudge Report";
    }

    @Override
    public List<Headline> fetch() {
        try {
            HttpRequest request = HttpRequest.newBuilder(siteUri)
                    .header("User-Agent", "Mozilla/5.0 (compatible; CamoAlabasterBot/0.1)")
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new RuntimeException("HTTP " + response.statusCode());
            }
            return parseHtml(response.body());
        } catch (Exception e) {
            throw new RuntimeException("Drudge Report fetch error", e);
        }
    }

    List<Headline> parseHtml(String html) {
        Document doc = Jsoup.parse(html, siteUri.toString());
        Set<String> seenTitles = new LinkedHashSet<>();
        List<Headline> results = new ArrayList<>();
        Instant now = Instant.now();

        for (Element link : doc.select("a[href]")) {
            if (results.size() >= maxItems) break;
            String text = link.text().trim();
            String href = link.absUrl("href");

            // Filter out short nav links/ads and deduplicate
            if (text.length() >= 18 && !href.contains("drudgereport.com") && seenTitles.add(text)) {
                results.add(new Headline(sourceName(), text, href, now));
            }
        }
        return List.copyOf(results);
    }
}