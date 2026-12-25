package com.example.newsfeedsystemdesign;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class NewsFeedSystemDesignApplicationTests {

    @Autowired JdbcTemplate jdbcTemplate;

    @Test
    void contextLoads() {
    }

    @Test
    void timelineTableIsNotPresent() {
        Integer tableCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'TIMELINE_ENTRIES'",
                Integer.class);

        assertThat(tableCount).isZero();
    }
}
