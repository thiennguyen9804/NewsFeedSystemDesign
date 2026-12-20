package com.example.newsfeedsystemdesign.modules.identity;

import com.example.newsfeed.contracts.model.AuthorSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public interface UserQueryPort {
    boolean canReceivePostFrom(String recipientId, String authorId);
    Map<String, AuthorSummary> findAuthorSummaries(List<String> userIds);

    default List<String> filterEligibleRecipients(List<String> recipientIds, String authorId) {
        return recipientIds.stream()
                .filter(id -> canReceivePostFrom(id, authorId))
                .toList();
    }

    @Service
    @RequiredArgsConstructor
    class UserQueryService implements UserQueryPort {
        private final UserSettingsRepository settingsRepository;
        private final UserRepository userRepository;

        @Override
        public Map<String, AuthorSummary> findAuthorSummaries(List<String> userIds) {
            return userRepository.findAllById(userIds).stream()
                    .collect(Collectors.toMap(
                            UserEntity::getId,
                            u -> new AuthorSummary(
                                    u.getId(),
                                    u.getUsername(),
                                    u.getAvatarUrl() == null ? null : URI.create(u.getAvatarUrl())
                            )
                    ));
        }

        @Override
        public boolean canReceivePostFrom(String recipientId, String authorId) {
            return settingsRepository.findById(recipientId)
                    .map(s -> !s.getMutedUserIds().contains(authorId)
                            && !s.getBlockedUserIds().contains(authorId)
                            && !"private".equalsIgnoreCase(s.getVisibility()))
                    .orElse(true);
        }
    }
}
