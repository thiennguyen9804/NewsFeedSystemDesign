package com.example.newsfeedsystemdesign.shared;

import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public interface Clock {
    OffsetDateTime now();

    @Component
    class SystemClock implements Clock {
        @Override
        public OffsetDateTime now() {
            return OffsetDateTime.now(ZoneOffset.UTC);
        }
    }

    interface IdGenerator {
        String nextId();

        @Component
        class UuidGenerator implements IdGenerator {
            @Override
            public String nextId() {
                return UUID.randomUUID().toString();
            }
        }
    }
}
