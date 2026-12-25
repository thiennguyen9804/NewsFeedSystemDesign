package com.example.newsfeedsystemdesign.shared;

import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public interface CacheClient {
    <T> void put(String key, T value);
    <T> Optional<T> get(String key, Class<T> type);
    <T> T update(String key, Class<T> type, Supplier<T> initialValue, UnaryOperator<T> mutation);

    @Component
    class InMemoryCacheClient implements CacheClient {
        private final ConcurrentHashMap<String, Object> store = new ConcurrentHashMap<>();

        @Override
        public <T> void put(String key, T value) {
            store.put(key, value);
        }

        @Override
        public <T> Optional<T> get(String key, Class<T> type) {
            return Optional.ofNullable(type.cast(store.get(key)));
        }

        @Override
        public <T> T update(String key, Class<T> type, Supplier<T> initialValue, UnaryOperator<T> mutation) {
            Objects.requireNonNull(type, "type must not be null");
            Objects.requireNonNull(initialValue, "initialValue must not be null");
            Objects.requireNonNull(mutation, "mutation must not be null");
            return type.cast(store.compute(key, (ignored, existing) -> {
                T current = existing == null ? initialValue.get() : type.cast(existing);
                return Objects.requireNonNull(mutation.apply(current), "mutation result must not be null");
            }));
        }
    }
}
