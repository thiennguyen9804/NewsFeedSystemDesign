package com.example.newsfeedsystemdesign.modules.feed;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface TimelineEntryRepository extends JpaRepository<TimelineEntryEntity, String> {
    List<TimelineEntryEntity> findByOwnerIdOrderByCreatedAtDesc(String ownerId);
    List<TimelineEntryEntity> findByOwnerIdOrderByCreatedAtDesc(String ownerId, Pageable pageable);
    List<TimelineEntryEntity> findByOwnerIdAndCreatedAtLessThanOrderByCreatedAtDesc(
            String ownerId, Instant cursor, Pageable pageable);
}
