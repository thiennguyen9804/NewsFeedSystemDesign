package com.example.newsfeedsystemdesign.modules.feed;

import com.example.newsfeedsystemdesign.shared.Clock;
import com.example.newsfeedsystemdesign.shared.NewsFeedProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeedWriteServiceTest {

    @Mock TimelineEntryRepository repository;
    @Mock Clock.IdGenerator idGenerator;

    @Test
    void appendToTimeline_trimsOldestBeyondMaxSize() {
        NewsFeedProperties props = new NewsFeedProperties();
        props.getFeed().setMaxTimelineSize(2);
        var service = new FeedWritePort.FeedWriteService(repository, idGenerator, props);

        OffsetDateTime now = OffsetDateTime.now();
        TimelineEntryEntity e1 = new TimelineEntryEntity("1", "u1", "p3", now.toInstant());
        TimelineEntryEntity e2 = new TimelineEntryEntity("2", "u1", "p2", now.minusSeconds(1).toInstant());
        TimelineEntryEntity e3 = new TimelineEntryEntity("3", "u1", "p1", now.minusSeconds(2).toInstant());

        when(idGenerator.nextId()).thenReturn("1");
        when(repository.findByOwnerIdOrderByCreatedAtDesc("u1")).thenReturn(List.of(e1, e2, e3));

        service.appendToTimeline("u1", "p3", now);

        verify(repository).save(any(TimelineEntryEntity.class));
        verify(repository).deleteAll(List.of(e3));
    }
}
