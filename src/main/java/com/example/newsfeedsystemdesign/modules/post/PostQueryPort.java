package com.example.newsfeedsystemdesign.modules.post;

import com.example.newsfeed.contracts.model.Post;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

public interface PostQueryPort {
    List<Post> findPostsByIds(List<String> postIds);
    List<Post> findRecentPostsByAuthors(List<String> authorIds, int limit);
    List<Post> findRecentPostsByAuthors(
            List<String> authorIds, Instant cursorTime, Pageable pageable);

    @Service
    @RequiredArgsConstructor
    class PostQueryService implements PostQueryPort {
        private final PostRepository postRepository;

        @Override
        public List<Post> findPostsByIds(List<String> postIds) {
            if (postIds.isEmpty()) {
                return List.of();
            }
            return postRepository.findAllById(postIds).stream()
                    .map(PostQueryService::toContract)
                    .toList();
        }

        @Override
        public List<Post> findRecentPostsByAuthors(List<String> authorIds, int limit) {
            if (authorIds.isEmpty() || limit <= 0) {
                return List.of();
            }
            return postRepository.findByAuthorIdInOrderByCreatedAtDesc(authorIds, PageRequest.of(0, limit)).stream()
                    .map(PostQueryService::toContract)
                    .toList();
        }

        @Override
        public List<Post> findRecentPostsByAuthors(
                List<String> authorIds, Instant cursorTime, Pageable pageable) {
            if (authorIds.isEmpty() || pageable.getPageSize() <= 0) {
                return List.of();
            }
            List<PostEntity> posts = cursorTime == null
                    ? postRepository.findByAuthorIdInOrderByCreatedAtDesc(authorIds, pageable)
                    : postRepository.findByAuthorIdInAndCreatedAtLessThanOrderByCreatedAtDesc(
                            authorIds, cursorTime, pageable);
            return posts.stream()
                    .map(PostQueryService::toContract)
                    .toList();
        }

        private static Post toContract(PostEntity e) {
            return new Post(
                    e.getId(),
                    e.getAuthorId(),
                    e.getContent(),
                    e.getMediaUrls().stream().map(URI::create).toList(),
                    OffsetDateTime.ofInstant(e.getCreatedAt(), ZoneOffset.UTC)
            );
        }
    }
}
