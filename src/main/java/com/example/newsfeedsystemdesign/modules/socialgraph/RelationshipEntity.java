package com.example.newsfeedsystemdesign.modules.socialgraph;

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
@Table(name = "relationships")
public class RelationshipEntity {

    @Id
    private String id;
    private String followerId;
    private String followeeId;
    private OffsetDateTime createdAt;
}
