package com.example.newsfeedsystemdesign.edge;

import com.example.newsfeed.contracts.model.CreatePostRequest;
import com.example.newsfeed.contracts.model.CreatePostResponse;
import com.example.newsfeed.contracts.model.ErrorResponse;
import com.example.newsfeed.contracts.model.FeedPageResponse;
import com.example.newsfeedsystemdesign.modules.feed.FeedQueryPort;
import com.example.newsfeedsystemdesign.modules.post.PostCommandPort;
import com.example.newsfeedsystemdesign.shared.NewsFeedProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@RestController
@RequestMapping("/v1/me/feed")
@RequiredArgsConstructor
public class FeedController {

    private final PostCommandPort postCommandPort;
    private final FeedQueryPort feedQueryPort;
    private final NewsFeedProperties properties;
    private final Map<String, WindowCounter> rateLimits = new ConcurrentHashMap<>();

    @GetMapping
    public ResponseEntity<FeedPageResponse> getFeed(
            Authentication authentication,
            @RequestParam(required = false) String cursor,
            @RequestParam(required = false) Integer limit) {
        return ResponseEntity.ok(feedQueryPort.getHydratedFeed(authentication.getName(), cursor, limit));
    }

    @PostMapping
    public ResponseEntity<CreatePostResponse> createPost(
            Authentication authentication,
            @RequestBody CreatePostRequest request) {
        String userId = authentication.getName();
        if (!allowRequest(userId)) {
            throw new RateLimitExceededException("Rate limit exceeded");
        }
        CreatePostResponse response = postCommandPort.createPost(userId, request.getContent(), request.getMediaUrls());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    private boolean allowRequest(String userId) {
        long currentMinute = Instant.now().getEpochSecond() / 60;
        WindowCounter counter = rateLimits.compute(userId, (_, existing) -> {
            if (existing == null || existing.minute != currentMinute) {
                return new WindowCounter(currentMinute, new AtomicInteger(0));
            }
            return existing;
        });
        return counter.count.incrementAndGet() <= properties.getEdge().getRateLimitPerMinute();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(new ErrorResponse("INVALID_REQUEST", ex.getMessage()));
    }

    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<ErrorResponse> handleRateLimit(RateLimitExceededException ex) {
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(new ErrorResponse("RATE_LIMIT_EXCEEDED", ex.getMessage()));
    }

    private record WindowCounter(long minute, AtomicInteger count) {}

    private static class RateLimitExceededException extends RuntimeException {
        RateLimitExceededException(String message) {
            super(message);
        }
    }
}
