package com.example.newsfeedsystemdesign.modules.feed;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.time.OffsetDateTime;

public interface TimelineEntryRepository extends JpaRepository<TimelineEntryEntity, String> {
    List<TimelineEntryEntity> findByOwnerIdOrderByCreatedAtDesc(String ownerId);
    List<TimelineEntryEntity> findByOwnerIdOrderByCreatedAtDesc(String ownerId, Pageable pageable);
    List<TimelineEntryEntity> findByOwnerIdAndCreatedAtLessThanOrderByCreatedAtDesc(
            String ownerId, OffsetDateTime cursor, Pageable pageable);
}
