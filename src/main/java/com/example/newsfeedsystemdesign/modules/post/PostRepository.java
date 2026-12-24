package com.example.newsfeedsystemdesign.modules.post;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;

public interface PostRepository extends JpaRepository<PostEntity, String> {
    List<PostEntity> findByAuthorIdInOrderByCreatedAtDesc(List<String> authorIds, Pageable pageable);
    List<PostEntity> findByAuthorIdInAndCreatedAtLessThanOrderByCreatedAtDesc(
            List<String> authorIds, OffsetDateTime cursor, Pageable pageable);
}
