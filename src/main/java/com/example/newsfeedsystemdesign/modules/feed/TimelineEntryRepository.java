package com.example.newsfeedsystemdesign.modules.feed;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TimelineEntryRepository extends JpaRepository<TimelineEntryEntity, String> {
    List<TimelineEntryEntity> findByOwnerIdOrderByCreatedAtDesc(String ownerId);
}
