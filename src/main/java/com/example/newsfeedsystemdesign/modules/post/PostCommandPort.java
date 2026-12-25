package com.example.newsfeedsystemdesign.modules.post;

import com.example.newsfeed.contracts.model.CreatePostResponse;
import com.example.newsfeed.contracts.model.PostPublished;
import com.example.newsfeedsystemdesign.shared.CacheClient;
import com.example.newsfeedsystemdesign.shared.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.modulith.NamedInterface;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;

@NamedInterface
public interface PostCommandPort {
    CreatePostResponse createPost(String userId, String content, List<URI> mediaUrls);

    @Service
    @RequiredArgsConstructor
    class PostService implements PostCommandPort {
        private final PostRepository postRepository;
        private final CacheClient cacheClient;
        private final ApplicationEventPublisher eventPublisher;
        private final Clock clock;
        private final Clock.IdGenerator idGenerator;

        @Override
        public CreatePostResponse createPost(String userId, String content, List<URI> mediaUrls) {
            if (content == null || content.isBlank()) {
                throw new IllegalArgumentException("Post content must not be blank");
            }
            String postId = idGenerator.nextId();
            OffsetDateTime now = clock.now();
            List<String> urls = mediaUrls == null ? List.of() : mediaUrls.stream().map(URI::toString).toList();

            PostEntity entity = new PostEntity(postId, userId, content, urls, now.toInstant());
            postRepository.save(entity);
            cacheClient.put("post:" + postId, entity);

            PostPublished event = new PostPublished(idGenerator.nextId(), postId, userId, now);
            eventPublisher.publishEvent(event);

            return new CreatePostResponse(postId, now);
        }
    }
}
