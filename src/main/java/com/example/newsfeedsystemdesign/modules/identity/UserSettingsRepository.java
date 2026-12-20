package com.example.newsfeedsystemdesign.modules.identity;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserSettingsRepository extends JpaRepository<UserSettingsEntity, String> {
}
