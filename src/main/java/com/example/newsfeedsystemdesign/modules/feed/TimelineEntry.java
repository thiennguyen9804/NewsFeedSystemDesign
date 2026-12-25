package com.example.newsfeedsystemdesign.modules.feed;

import java.time.Instant;
import java.util.Objects;

public record TimelineEntry(String postId, Instant createdAt) {

    public TimelineEntry {
        Objects.requireNonNull(postId, "postId must not be null");
        Objects.requireNonNull(createdAt, "createdAt must not be null");
    }
}
