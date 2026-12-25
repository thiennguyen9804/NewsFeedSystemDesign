package com.example.newsfeedsystemdesign.modules.feed;

import com.example.newsfeedsystemdesign.shared.Clock;
import com.example.newsfeedsystemdesign.shared.NewsFeedProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

public interface FeedWritePort {
    void appendToTimeline(String ownerId, String postId, OffsetDateTime createdAt);

    @Service
    @RequiredArgsConstructor
    class FeedWriteService implements FeedWritePort {
        private final TimelineEntryRepository repository;
        private final Clock.IdGenerator idGenerator;
        private final NewsFeedProperties properties;

        @Override
        @Transactional
        public void appendToTimeline(String ownerId, String postId, OffsetDateTime createdAt) {
            repository.save(new TimelineEntryEntity(idGenerator.nextId(), ownerId, postId, createdAt.toInstant()));
            int maxSize = properties.getFeed().getMaxTimelineSize();
            List<TimelineEntryEntity> entries = repository.findByOwnerIdOrderByCreatedAtDesc(ownerId);
            if (entries.size() > maxSize) {
                repository.deleteAll(entries.subList(maxSize, entries.size()));
            }
        }
    }
}
