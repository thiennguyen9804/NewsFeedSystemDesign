package com.example.newsfeedsystemdesign.modules.feed;

import com.example.newsfeedsystemdesign.shared.CacheClient;
import com.example.newsfeedsystemdesign.shared.NewsFeedProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class FeedWriteServiceTest {

    @Mock TimelineEntryRepository repository;

    @Test
    void appendToTimeline_trimsOldestBeyondMaxSize() {
        NewsFeedProperties props = new NewsFeedProperties();
        props.getFeed().setMaxTimelineSize(2);
        CacheClient cacheClient = new CacheClient.InMemoryCacheClient();
        var service = new FeedWritePort.FeedWriteService(cacheClient, props);

        OffsetDateTime now = OffsetDateTime.now();
        cacheClient.put("feed:timeline:u1", new CachedTimeline("u1", List.of(
                new TimelineEntry("p2", now.minusSeconds(1).toInstant()),
                new TimelineEntry("p1", now.minusSeconds(2).toInstant())
        )));

        service.appendToTimeline("u1", "p3", now);

        assertThat(cacheClient.get("feed:timeline:u1", CachedTimeline.class).orElseThrow().entries())
                .extracting(TimelineEntry::postId)
                .containsExactly("p3", "p2");
        verifyNoInteractions(repository);
    }

    @Test
    void appendToTimeline_placesNewestAppendFirstWhenTimestampsMatch() {
        CacheClient cacheClient = new CacheClient.InMemoryCacheClient();
        var service = new FeedWritePort.FeedWriteService(cacheClient, new NewsFeedProperties());
        OffsetDateTime createdAt = OffsetDateTime.now();

        service.appendToTimeline("u1", "p1", createdAt);
        service.appendToTimeline("u1", "p2", createdAt);

        assertThat(cacheClient.get("feed:timeline:u1", CachedTimeline.class).orElseThrow().entries())
                .extracting(TimelineEntry::postId)
                .containsExactly("p2", "p1");
    }

    @Test
    void appendToTimeline_surfacesCacheFailures() {
        CacheClient failingCache = new CacheClient() {
            @Override
            public <T> void put(String key, T value) {
                throw new UnsupportedOperationException();
            }

            @Override
            public <T> Optional<T> get(String key, Class<T> type) {
                throw new UnsupportedOperationException();
            }

            @Override
            public <T> T update(String key, Class<T> type, Supplier<T> initialValue, UnaryOperator<T> mutation) {
                throw new IllegalStateException("cache unavailable");
            }
        };
        var service = new FeedWritePort.FeedWriteService(failingCache, new NewsFeedProperties());

        assertThatThrownBy(() -> service.appendToTimeline("u1", "p1", OffsetDateTime.now()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("cache unavailable");
    }
}
