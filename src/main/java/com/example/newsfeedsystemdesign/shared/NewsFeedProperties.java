package com.example.newsfeedsystemdesign.shared;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "newsfeed")
public class NewsFeedProperties {

    private Fanout fanout = new Fanout();
    private Feed feed = new Feed();
    private Edge edge = new Edge();

    @Data
    public static class Fanout {
        private int celebrityThreshold = 10000;
    }

    @Data
    public static class Feed {
        private int maxTimelineSize = 1000;
    }

    @Data
    public static class Edge {
        private int rateLimitPerMinute = 10;
    }
}
