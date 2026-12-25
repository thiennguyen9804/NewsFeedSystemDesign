package com.example.newsfeedsystemdesign.modules.feed;

import com.example.newsfeed.contracts.model.AuthorSummary;
import com.example.newsfeed.contracts.model.FeedPageResponse;
import com.example.newsfeed.contracts.model.Post;
import com.example.newsfeedsystemdesign.modules.identity.UserQueryPort;
import com.example.newsfeedsystemdesign.modules.post.PostQueryPort;
import com.example.newsfeedsystemdesign.modules.socialgraph.SocialGraphPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeedQueryServiceTest {

    @Mock TimelineEntryRepository timelineRepository;
    @Mock SocialGraphPort socialGraphPort;
    @Mock PostQueryPort postQueryPort;
    @Mock UserQueryPort userQueryPort;

    @InjectMocks FeedQueryPort.FeedQueryService service;

    @Test
    void getHydratedFeed_mergesCelebrityFiltersAndPaginates() {
        OffsetDateTime t1 = OffsetDateTime.of(2026, 12, 22, 10, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime t2 = t1.plusMinutes(1);
        OffsetDateTime t3 = t1.plusMinutes(2);

        Pageable boundedPage = PageRequest.of(0, 3);
        when(timelineRepository.findByOwnerIdOrderByCreatedAtDesc("u1", boundedPage))
                .thenReturn(List.of(new TimelineEntryEntity("1", "u1", "p1", t1.toInstant())));
        when(postQueryPort.findPostsByIds(List.of("p1")))
                .thenReturn(List.of(new Post("p1", "a1", "normal", List.of(), t1)));
        when(socialGraphPort.getFollowedCelebrityIds("u1")).thenReturn(List.of("c1"));
        when(postQueryPort.findRecentPostsByAuthors(List.of("c1"), null, boundedPage))
                .thenReturn(List.of(
                        new Post("p3", "c1", "celeb new", List.of(), t3),
                        new Post("p2", "muted", "hidden", List.of(), t2)
                ));
        when(userQueryPort.canReceivePostFrom("u1", "a1")).thenReturn(true);
        when(userQueryPort.canReceivePostFrom("u1", "c1")).thenReturn(true);
        when(userQueryPort.canReceivePostFrom("u1", "muted")).thenReturn(false);
        when(userQueryPort.findAuthorSummaries(anyList())).thenReturn(Map.of(
                "c1", new AuthorSummary("c1", "celeb", null),
                "a1", new AuthorSummary("a1", "alice", null)
        ));

        FeedPageResponse page = service.getHydratedFeed("u1", null, 2);

        assertThat(page.getItems()).extracting("postId").containsExactly("p3", "p1");
        assertThat(page.getNextCursor()).isNull();
    }

    @Test
    void getHydratedFeed_pushesCursorAndLimitToRepositories() {
        OffsetDateTime cursor = OffsetDateTime.of(2026, 12, 22, 12, 0, 0, 0, ZoneOffset.UTC);
        Pageable boundedPage = PageRequest.of(0, 3);

        when(timelineRepository.findByOwnerIdAndCreatedAtLessThanOrderByCreatedAtDesc(
                "u1", cursor.toInstant(), boundedPage))
                .thenReturn(List.of(
                        new TimelineEntryEntity("2", "u1", "p2", cursor.minusMinutes(1).toInstant()),
                        new TimelineEntryEntity("1", "u1", "p1", cursor.minusMinutes(2).toInstant()),
                        new TimelineEntryEntity("0", "u1", "p0", cursor.minusMinutes(3).toInstant())
                ));
        when(postQueryPort.findPostsByIds(List.of("p2", "p1", "p0")))
                .thenReturn(List.of(
                        new Post("p2", "a1", "two", List.of(), cursor.minusMinutes(1)),
                        new Post("p1", "a1", "one", List.of(), cursor.minusMinutes(2)),
                        new Post("p0", "a1", "zero", List.of(), cursor.minusMinutes(3))
                ));
        when(socialGraphPort.getFollowedCelebrityIds("u1")).thenReturn(List.of("c1"));
        when(postQueryPort.findRecentPostsByAuthors(List.of("c1"), cursor.toInstant(), boundedPage))
                .thenReturn(List.of(
                        new Post("p4", "c1", "four", List.of(), cursor.minusSeconds(30))
                ));
        when(userQueryPort.canReceivePostFrom("u1", "a1")).thenReturn(true);
        when(userQueryPort.canReceivePostFrom("u1", "c1")).thenReturn(true);
        when(userQueryPort.findAuthorSummaries(anyList())).thenReturn(Map.of(
                "c1", new AuthorSummary("c1", "celeb", null),
                "a1", new AuthorSummary("a1", "alice", null)
        ));

        FeedPageResponse page = service.getHydratedFeed("u1", cursor.toInstant().toString(), 2);

        assertThat(page.getItems()).extracting("postId").containsExactly("p4", "p2");
        assertThat(page.getNextCursor()).isEqualTo(cursor.minusMinutes(1).toString());
    }
}
