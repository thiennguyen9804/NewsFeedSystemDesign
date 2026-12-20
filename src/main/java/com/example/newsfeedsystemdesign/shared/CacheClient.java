package com.example.newsfeedsystemdesign.shared;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public interface CacheClient {
    <T> void put(String key, T value);
    <T> Optional<T> get(String key, Class<T> type);

    @Component
    class InMemoryCacheClient implements CacheClient {
        private final Map<String, Object> store = new ConcurrentHashMap<>();

        @Override
        public <T> void put(String key, T value) {
            store.put(key, value);
        }

        @Override
        public <T> Optional<T> get(String key, Class<T> type) {
            return Optional.ofNullable(type.cast(store.get(key)));
        }
    }
}
