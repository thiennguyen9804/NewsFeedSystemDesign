package com.example.newsfeedsystemdesign.modules.post;

import com.example.newsfeed.contracts.model.CreatePostResponse;
import com.example.newsfeed.contracts.model.PostPublished;
import com.example.newsfeedsystemdesign.shared.CacheClient;
import com.example.newsfeedsystemdesign.shared.Clock;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.net.URI;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock PostRepository postRepository;
    @Mock CacheClient cacheClient;
    @Mock ApplicationEventPublisher eventPublisher;
    @Mock Clock clock;
    @Mock Clock.IdGenerator idGenerator;

    @InjectMocks PostCommandPort.PostService service;

    @Test
    void createPost_persistsCachesAndPublishesEvent() {
        OffsetDateTime now = OffsetDateTime.of(2026, 12, 22, 10, 0, 0, 0, ZoneOffset.UTC);
        when(idGenerator.nextId()).thenReturn("post-1", "evt-1");
        when(clock.now()).thenReturn(now);

        CreatePostResponse res = service.createPost("user-1", "Hello", List.of(URI.create("https://cdn.example/1.png")));

        assertThat(res.getPostId()).isEqualTo("post-1");
        assertThat(res.getCreatedAt()).isEqualTo(now);
        verify(postRepository).save(any(PostEntity.class));
        verify(cacheClient).put(eq("post:post-1"), any(PostEntity.class));
        verify(eventPublisher).publishEvent(any(PostPublished.class));
    }

    @Test
    void createPost_rejectsBlankContent() {
        assertThatThrownBy(() -> service.createPost("user-1", "   ", List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        verifyNoInteractions(postRepository, cacheClient, eventPublisher);
    }
}
