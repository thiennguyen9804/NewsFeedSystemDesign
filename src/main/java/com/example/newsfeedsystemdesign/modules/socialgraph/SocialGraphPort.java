package com.example.newsfeedsystemdesign.modules.socialgraph;

import com.example.newsfeedsystemdesign.shared.NewsFeedProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

public interface SocialGraphPort {
    boolean isCelebrity(String userId);
    List<String> getFollowerIds(String userId);
    List<String> getFollowedCelebrityIds(String userId);

    @Service
    @RequiredArgsConstructor
    class SocialGraphService implements SocialGraphPort {
        private final RelationshipRepository repository;
        private final NewsFeedProperties properties;

        @Override
        public boolean isCelebrity(String userId) {
            return repository.countByFolloweeId(userId) >= properties.getFanout().getCelebrityThreshold();
        }

        @Override
        public List<String> getFollowerIds(String userId) {
            return repository.findByFolloweeId(userId).stream()
                    .map(RelationshipEntity::getFollowerId)
                    .toList();
        }

        @Override
        public List<String> getFollowedCelebrityIds(String userId) {
            return repository.findByFollowerId(userId).stream()
                    .map(RelationshipEntity::getFolloweeId)
                    .filter(this::isCelebrity)
                    .toList();
        }
    }
}
