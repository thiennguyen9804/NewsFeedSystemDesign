package com.example.newsfeedsystemdesign;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class NewsFeedSystemDesignApplication {

    public static void main(String[] args) {
        SpringApplication.run(NewsFeedSystemDesignApplication.class, args);
    }

}
