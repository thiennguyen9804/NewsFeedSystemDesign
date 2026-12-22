package com.example.newsfeedsystemdesign.modules.identity;

import com.example.newsfeed.contracts.model.AuthorSummary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserQueryServiceTest {

    @Mock UserSettingsRepository settingsRepository;
    @Mock UserRepository userRepository;

    @InjectMocks UserQueryPort.UserQueryService service;

    @Test
    void canReceivePostFrom_blocksMutedBlockedAndPrivate() {
        when(settingsRepository.findById("r1")).thenReturn(Optional.of(
                new UserSettingsEntity("r1", Set.of("muted-1"), Set.of("blocked-1"), "public")));
        when(settingsRepository.findById("r2")).thenReturn(Optional.of(
                new UserSettingsEntity("r2", Set.of(), Set.of(), "private")));
        when(settingsRepository.findById("r3")).thenReturn(Optional.empty());

        assertThat(service.canReceivePostFrom("r1", "muted-1")).isFalse();
        assertThat(service.canReceivePostFrom("r1", "blocked-1")).isFalse();
        assertThat(service.canReceivePostFrom("r1", "ok-author")).isTrue();
        assertThat(service.canReceivePostFrom("r2", "ok-author")).isFalse();
        assertThat(service.canReceivePostFrom("r3", "ok-author")).isTrue();
    }

    @Test
    void findAuthorSummaries_mapsBatchResults() {
        when(userRepository.findAllById(List.of("u1"))).thenReturn(List.of(
                new UserEntity("u1", "alice", "https://cdn.example/a.png")));

        Map<String, AuthorSummary> map = service.findAuthorSummaries(List.of("u1"));
        assertThat(map).containsKey("u1");
        assertThat(map.get("u1").getUsername()).isEqualTo("alice");
    }
}
