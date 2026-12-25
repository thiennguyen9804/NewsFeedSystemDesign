package com.example.newsfeedsystemdesign.modules.notification;

import com.example.newsfeed.contracts.model.PostPublished;
import com.example.newsfeedsystemdesign.shared.Clock;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationListener {

    private final NotificationLogRepository repository;
    private final Clock.IdGenerator idGenerator;

    @Async
    @EventListener
    public void onPostPublished(PostPublished event) {
        repository.save(new NotificationLogEntity(
                idGenerator.nextId(),
                event.getPostId(),
                event.getAuthorId(),
                event.getCreatedAt().toInstant()
        ));
    }
}
