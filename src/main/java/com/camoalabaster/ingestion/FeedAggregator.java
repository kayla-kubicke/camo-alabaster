package com.camoalabaster.ingestion;

import com.camoalabaster.model.Headline;
import com.camoalabaster.model.Mood;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class FeedAggregator {

    private final List<FeedProvider> coreProviders;
    private final Map<Mood, List<FeedProvider>> moodProviders;

    public FeedAggregator(List<FeedProvider> coreProviders, Map<Mood, List<FeedProvider>> moodProviders) {
        this.coreProviders = List.copyOf(coreProviders);
        this.moodProviders = Map.copyOf(moodProviders);
    }

    public List<Headline> gatherForMood(Mood currentMood) {
        List<Headline> collected = new ArrayList<>();

        for (FeedProvider provider : coreProviders) {
            collected.addAll(safeFetch(provider));
        }

        List<FeedProvider> extra = moodProviders.getOrDefault(currentMood, List.of());
        for (FeedProvider provider : extra) {
            collected.addAll(safeFetch(provider));
        }

        return List.copyOf(collected);
    }

    private List<Headline> safeFetch(FeedProvider provider) {
        try {
            return provider.fetch();
        } catch (Exception e) {
            System.err.println("[WARN] Failed to fetch feed from " + provider.sourceName() + ": " + e.getMessage());
            return List.of();
        }
    }
}
