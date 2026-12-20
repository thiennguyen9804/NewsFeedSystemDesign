package com.example.newsfeedsystemdesign.modules.identity;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user_settings")
public class UserSettingsEntity {

    @Id
    private String userId;

    @ElementCollection
    private Set<String> mutedUserIds = new HashSet<>();

    @ElementCollection
    private Set<String> blockedUserIds = new HashSet<>();

    private String visibility = "public";
}
