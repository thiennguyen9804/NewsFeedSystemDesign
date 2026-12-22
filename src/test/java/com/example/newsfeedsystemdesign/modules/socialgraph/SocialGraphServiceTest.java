package com.example.newsfeedsystemdesign.modules.socialgraph;

import com.example.newsfeedsystemdesign.shared.NewsFeedProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SocialGraphServiceTest {

    @Mock RelationshipRepository repository;

    @Test
    void isCelebrity_respectsConfiguredThreshold() {
        NewsFeedProperties props = new NewsFeedProperties();
        props.getFanout().setCelebrityThreshold(5000);
        var service = new SocialGraphPort.SocialGraphService(repository, props);

        when(repository.countByFolloweeId("celeb")).thenReturn(5000L);
        when(repository.countByFolloweeId("normal")).thenReturn(4999L);

        assertThat(service.isCelebrity("celeb")).isTrue();
        assertThat(service.isCelebrity("normal")).isFalse();
    }

    @Test
    void getFollowedCelebrityIds_filtersOnlyCelebrities() {
        NewsFeedProperties props = new NewsFeedProperties();
        props.getFanout().setCelebrityThreshold(100);
        var service = new SocialGraphPort.SocialGraphService(repository, props);

        when(repository.findByFollowerId("u1")).thenReturn(List.of(
                new RelationshipEntity("1", "u1", "celeb", OffsetDateTime.now()),
                new RelationshipEntity("2", "u1", "normal", OffsetDateTime.now())));
        when(repository.countByFolloweeId("celeb")).thenReturn(150L);
        when(repository.countByFolloweeId("normal")).thenReturn(10L);

        assertThat(service.getFollowedCelebrityIds("u1")).containsExactly("celeb");
    }
}
