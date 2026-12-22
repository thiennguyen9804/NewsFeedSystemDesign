package com.example.newsfeedsystemdesign.modules.fanout;

import com.example.newsfeed.contracts.model.FanoutPostToUser;
import com.example.newsfeed.contracts.model.PostPublished;
import com.example.newsfeedsystemdesign.modules.feed.FeedWritePort;
import com.example.newsfeedsystemdesign.modules.identity.UserQueryPort;
import com.example.newsfeedsystemdesign.modules.socialgraph.SocialGraphPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FanoutOrchestratorTest {

    @Mock SocialGraphPort socialGraphPort;
    @Mock UserQueryPort userQueryPort;
    @Mock ApplicationEventPublisher eventPublisher;
    @Mock FeedWritePort feedWritePort;

    @InjectMocks FanoutOrchestrator orchestrator;

    @Test
    void onPostPublished_skipsPushForCelebrity() {
        when(socialGraphPort.isCelebrity("celeb-1")).thenReturn(true);

        orchestrator.onPostPublished(new PostPublished("e1", "p1", "celeb-1", OffsetDateTime.now()));

        verify(eventPublisher, never()).publishEvent(any(FanoutPostToUser.class));
    }

    @Test
    void onPostPublished_enqueuesOnlyEligibleFollowers() {
        OffsetDateTime now = OffsetDateTime.now();
        when(socialGraphPort.isCelebrity("u1")).thenReturn(false);
        when(socialGraphPort.getFollowerIds("u1")).thenReturn(List.of("f1", "f2"));
        when(userQueryPort.filterEligibleRecipients(List.of("f1", "f2"), "u1")).thenReturn(List.of("f1"));

        orchestrator.onPostPublished(new PostPublished("e1", "p1", "u1", now));

        verify(eventPublisher).publishEvent(new FanoutPostToUser("p1", "f1", now));
    }
}
