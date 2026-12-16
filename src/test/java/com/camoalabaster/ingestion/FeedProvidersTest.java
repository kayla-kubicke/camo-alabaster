package com.camoalabaster.ingestion;

import com.camoalabaster.model.Headline;
import com.camoalabaster.model.Mood;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class FeedProvidersTest {

    @Test
    void rssFeedProviderParsesValidRssEntriesAndRespectsLimit() throws Exception {
        String sampleRss = """
                <?xml version="1.0" encoding="UTF-8" ?>
                <rss version="2.0">
                <channel>
                  <title>Nature</title>
                  <link>https://nature.com</link>
                  <description>Science journal</description>
                  <item><title>Quantum entanglement over 100km fiber</title></item>
                  <item><title>Deep sea microbes eat plastic</title></item>
                  <item><title>Third headline ignored by limit</title></item>
                </channel>
                </rss>
                """;

        RssFeedProvider provider = new RssFeedProvider("Nature", URI.create("https://nature.com"), 2, null);
        List<Headline> headlines = provider.parseXml(sampleRss);

        assertThat(headlines).hasSize(2);
        assertThat(headlines.get(0).source()).isEqualTo("Nature");
        assertThat(headlines.get(0).title()).isEqualTo("Quantum entanglement over 100km fiber");
    }

    @Test
    void redditProviderExtractsTitlesAndSubreddits() throws Exception {
        String sampleJson = """
                {
                  "data": {
                    "children": [
                      {
                        "data": {
                          "title": "Scientists build battery from sand",
                          "subreddit_name_prefixed": "r/technology",
                          "permalink": "/r/technology/comments/abc/sand_battery/"
                        }
                      }
                    ]
                  }
                }
                """;

        RedditProvider provider = new RedditProvider("Reddit", URI.create("https://reddit.com"), 5, null);
        List<Headline> headlines = provider.parseJson(sampleJson);

        assertThat(headlines).hasSize(1);
        assertThat(headlines.get(0).title()).isEqualTo("Scientists build battery from sand (r/technology)");
        assertThat(headlines.get(0).url()).isEqualTo("https://reddit.com/r/technology/comments/abc/sand_battery/");
    }

    @Test
    void drudgeProviderFiltersShortLinksAndDeduplicates() {
        String sampleHtml = """
                <html><body>
                  <a href="https://drudgereport.com">PRIVACY</a>
                  <a href="https://example.com">SOLAR FLARE KNOCKS OUT SATELLITES OVER PACIFIC</a>
                  <a href="https://example.com">SOLAR FLARE KNOCKS OUT SATELLITES OVER PACIFIC</a>
                  <a href="https://example.com">CENTRAL BANKS DEBATE DIGITAL CURRENCY ROLLOUT</a>
                </body></html>
                """;

        DrudgeProvider provider = new DrudgeProvider(URI.create("https://drudgereport.com"), 5, null);
        List<Headline> headlines = provider.parseHtml(sampleHtml);

        assertThat(headlines).hasSize(2);
        assertThat(headlines.get(0).title()).isEqualTo("SOLAR FLARE KNOCKS OUT SATELLITES OVER PACIFIC");
    }

    @Test
    void aggregatorCombinesCoreAndMoodFeedsAndSurvivesProviderFailure() {
        FeedProvider workingCore = new FeedProvider() {
            @Override public String sourceName() { return "Science"; }
            @Override public List<Headline> fetch() {
                return List.of(new Headline("Science", "New exoplanet found", null, Instant.now()));
            }
        };

        FeedProvider brokenCore = new FeedProvider() {
            @Override public String sourceName() { return "BrokenSource"; }
            @Override public List<Headline> fetch() {
                throw new RuntimeException("503 Service Unavailable");
            }
        };

        FeedProvider existentialArxiv = new FeedProvider() {
            @Override public String sourceName() { return "ArXiv"; }
            @Override public List<Headline> fetch() {
                return List.of(new Headline("ArXiv", "Vacuum decay probability bounds", null, Instant.now()));
            }
        };

        FeedAggregator aggregator = new FeedAggregator(
                List.of(workingCore, brokenCore),
                Map.of(Mood.EXISTENTIAL, List.of(existentialArxiv))
        );

        List<Headline> detachedResult = aggregator.gatherForMood(Mood.DETACHED);
        assertThat(detachedResult).extracting(Headline::source).containsExactly("Science");

        List<Headline> existentialResult = aggregator.gatherForMood(Mood.EXISTENTIAL);
        assertThat(existentialResult).extracting(Headline::source).containsExactly("Science", "ArXiv");
    }
}