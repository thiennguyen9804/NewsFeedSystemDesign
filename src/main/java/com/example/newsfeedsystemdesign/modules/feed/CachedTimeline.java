package com.example.newsfeedsystemdesign.modules.feed;

import java.util.List;
import java.util.Objects;

public record CachedTimeline(String ownerId, List<TimelineEntry> entries) {

    private static final String CACHE_KEY_PREFIX = "feed:timeline:";

    public CachedTimeline {
        Objects.requireNonNull(ownerId, "ownerId must not be null");
        entries = List.copyOf(entries);
    }

    public static String cacheKeyForOwner(String ownerId) {
        return CACHE_KEY_PREFIX + ownerId;
    }
}
