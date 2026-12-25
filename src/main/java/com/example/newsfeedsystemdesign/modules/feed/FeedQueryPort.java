package com.example.newsfeedsystemdesign.modules.feed;

import com.example.newsfeed.contracts.model.AuthorSummary;
import com.example.newsfeed.contracts.model.FeedActions;
import com.example.newsfeed.contracts.model.FeedCounters;
import com.example.newsfeed.contracts.model.FeedPageResponse;
import com.example.newsfeed.contracts.model.HydratedFeedItem;
import com.example.newsfeed.contracts.model.Post;
import com.example.newsfeedsystemdesign.modules.identity.UserQueryPort;
import com.example.newsfeedsystemdesign.modules.post.PostQueryPort;
import com.example.newsfeedsystemdesign.modules.socialgraph.SocialGraphPort;
import com.example.newsfeedsystemdesign.shared.CacheClient;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.modulith.NamedInterface;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@NamedInterface
public interface FeedQueryPort {
    FeedPageResponse getHydratedFeed(String userId, String cursor, Integer limit);

    @Service
    @RequiredArgsConstructor
    class FeedQueryService implements FeedQueryPort {
        private final CacheClient cacheClient;
        private final SocialGraphPort socialGraphPort;
        private final PostQueryPort postQueryPort;
        private final UserQueryPort userQueryPort;

        @Override
        public FeedPageResponse getHydratedFeed(String userId, String cursor, Integer limit) {
            int pageSize = (limit == null || limit < 1) ? 20 : Math.min(limit, 100);
            Instant cursorTime = (cursor == null || cursor.isBlank()) ? null : Instant.parse(cursor);
            PageRequest boundedPage = PageRequest.of(0, pageSize + 1);

            List<String> timelinePostIds = cacheClient.get(
                            CachedTimeline.cacheKeyForOwner(userId), CachedTimeline.class)
                    .orElseGet(() -> new CachedTimeline(userId, List.of()))
                    .entries().stream()
                    .filter(entry -> cursorTime == null || entry.createdAt().isBefore(cursorTime))
                    .limit(boundedPage.getPageSize())
                    .map(TimelineEntry::postId)
                    .toList();
            List<Post> timelinePosts = postQueryPort.findPostsByIds(timelinePostIds);

            List<String> celebrityIds = socialGraphPort.getFollowedCelebrityIds(userId);
            List<Post> celebrityPosts = postQueryPort.findRecentPostsByAuthors(
                    celebrityIds, cursorTime, boundedPage);

            Map<String, Post> merged = new LinkedHashMap<>();
            timelinePosts.forEach(p -> merged.put(p.getId(), p));
            celebrityPosts.forEach(p -> merged.putIfAbsent(p.getId(), p));

            List<Post> filtered = merged.values().stream()
                    .filter(p -> cursorTime == null || p.getCreatedAt().toInstant().isBefore(cursorTime))
                    .filter(p -> userQueryPort.canReceivePostFrom(userId, p.getAuthorId()))
                    .sorted(Comparator.comparing(Post::getCreatedAt).reversed())
                    .toList();

            boolean hasMore = filtered.size() > pageSize;
            List<Post> pagePosts = hasMore ? filtered.subList(0, pageSize) : filtered;

            List<String> authorIds = pagePosts.stream().map(Post::getAuthorId).distinct().toList();
            Map<String, AuthorSummary> authors = userQueryPort.findAuthorSummaries(authorIds);

            List<HydratedFeedItem> items = pagePosts.stream()
                    .map(p -> new HydratedFeedItem(
                            p.getId(),
                            authors.getOrDefault(p.getAuthorId(), new AuthorSummary(p.getAuthorId(), "unknown", null)),
                            p.getContent(),
                            p.getMediaUrls(),
                            p.getCreatedAt(),
                            new FeedActions(false, false),
                            new FeedCounters(0, 0)
                    ))
                    .toList();

            String nextCursor = hasMore && !pagePosts.isEmpty()
                    ? pagePosts.getLast().getCreatedAt().toString()
                    : null;

            return new FeedPageResponse(items, nextCursor);
        }
    }
}
