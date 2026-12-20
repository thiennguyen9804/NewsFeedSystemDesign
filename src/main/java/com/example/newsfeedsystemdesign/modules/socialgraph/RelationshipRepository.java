package com.example.newsfeedsystemdesign.modules.socialgraph;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RelationshipRepository extends JpaRepository<RelationshipEntity, String> {
    List<RelationshipEntity> findByFolloweeId(String followeeId);
    List<RelationshipEntity> findByFollowerId(String followerId);
    long countByFolloweeId(String followeeId);
}
