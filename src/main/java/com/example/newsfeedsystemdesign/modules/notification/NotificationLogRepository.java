package com.example.newsfeedsystemdesign.modules.notification;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationLogRepository extends JpaRepository<NotificationLogEntity, String> {
}
