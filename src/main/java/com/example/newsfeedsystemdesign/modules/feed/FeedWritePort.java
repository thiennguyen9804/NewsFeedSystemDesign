package com.example.newsfeedsystemdesign.modules.feed;

import com.example.newsfeedsystemdesign.shared.CacheClient;
import com.example.newsfeedsystemdesign.shared.NewsFeedProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public interface FeedWritePort {
    void appendToTimeline(String ownerId, String postId, OffsetDateTime createdAt);

    @Service
    @RequiredArgsConstructor
    class FeedWriteService implements FeedWritePort {
        private final CacheClient cacheClient;
        private final NewsFeedProperties properties;

        @Override
        public void appendToTimeline(String ownerId, String postId, OffsetDateTime createdAt) {
            int maxSize = Math.max(0, properties.getFeed().getMaxTimelineSize());
            cacheClient.update(
                    CachedTimeline.cacheKeyForOwner(ownerId),
                    CachedTimeline.class,
                    () -> new CachedTimeline(ownerId, List.of()),
                    timeline -> {
                        List<TimelineEntry> entries = new ArrayList<>(timeline.entries());
                        entries.addFirst(new TimelineEntry(postId, createdAt.toInstant()));
                        entries.sort(Comparator.comparing(TimelineEntry::createdAt).reversed());
                        return new CachedTimeline(ownerId, entries.subList(0, Math.min(maxSize, entries.size())));
                    }
            );
        }
    }
}
