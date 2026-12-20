package com.example.newsfeedsystemdesign.modules.notification;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "notification_logs")
public class NotificationLogEntity {

    @Id
    private String id;
    private String postId;
    private String authorId;
    private OffsetDateTime createdAt;
}
