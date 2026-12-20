package com.example.newsfeedsystemdesign.modules.post;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "posts")
public class PostEntity {

    @Id
    private String id;
    private String authorId;
    private String content;

    @ElementCollection
    private List<String> mediaUrls = new ArrayList<>();

    private OffsetDateTime createdAt;
}
