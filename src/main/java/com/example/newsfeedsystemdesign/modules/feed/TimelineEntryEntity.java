package com.example.newsfeedsystemdesign.modules.feed;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "timeline_entries")
public class TimelineEntryEntity {

    @Id
    private String id;
    private String ownerId;
    private String postId;
    private OffsetDateTime createdAt;
}
