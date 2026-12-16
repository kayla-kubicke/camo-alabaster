package com.camoalabaster.ingestion;

import com.camoalabaster.model.Headline;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class RedditProvider implements FeedProvider {

    private final String sourceName;
    private final URI jsonUri;
    private final int maxItems;
    private final HttpClient httpClient;
    private final ObjectMapper mapper = new ObjectMapper();

    public RedditProvider(String sourceName, String jsonUrl, int maxItems) {
        this(sourceName, URI.create(jsonUrl), maxItems, HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build());
    }

    RedditProvider(String sourceName, URI jsonUri, int maxItems, HttpClient httpClient) {
        this.sourceName = sourceName;
        this.jsonUri = jsonUri;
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
            HttpRequest request = HttpRequest.newBuilder(jsonUri)
                    .header("User-Agent", "java:com.camoalabaster.agent:v0.1.0 (autonomous lyricist)")
                    .timeout(Duration.ofSeconds(15))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new RuntimeException("HTTP " + response.statusCode());
            }
            return parseJson(response.body());
        } catch (Exception e) {
            throw new RuntimeException("Reddit fetch error for " + sourceName, e);
        }
    }

    List<Headline> parseJson(String jsonBody) throws Exception {
        JsonNode root = mapper.readTree(jsonBody);
        JsonNode children = root.path("data").path("children");
        List<Headline> results = new ArrayList<>();
        Instant now = Instant.now();

        for (JsonNode child : children) {
            if (results.size() >= maxItems) break;
            JsonNode data = child.path("data");
            String title = data.path("title").asText("").trim();
            String subreddit = data.path("subreddit_name_prefixed").asText("");
            String permalink = data.path("permalink").asText("");

            if (!title.isEmpty()) {
                String label = subreddit.isEmpty() ? title : title + " (" + subreddit + ")";
                String fullUrl = permalink.isEmpty() ? jsonUri.toString() : "https://reddit.com" + permalink;
                results.add(new Headline(sourceName, label, fullUrl, now));
            }
        }
        return List.copyOf(results);
    }
}