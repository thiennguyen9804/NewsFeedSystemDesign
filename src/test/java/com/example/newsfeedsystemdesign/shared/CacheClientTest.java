package com.example.newsfeedsystemdesign.shared;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

class CacheClientTest {

    @Test
    void update_appliesConcurrentMutationsAtomicallyForSameKey() {
        CacheClient cacheClient = new CacheClient.InMemoryCacheClient();
        int workers = 8;
        int incrementsPerWorker = 1000;

        CompletableFuture<?>[] updates = IntStream.range(0, workers)
                .mapToObj(worker -> CompletableFuture.runAsync(() -> {
                    for (int increment = 0; increment < incrementsPerWorker; increment++) {
                        cacheClient.update(
                                "counter",
                                Counter.class,
                                () -> new Counter(0),
                                current -> new Counter(current.value() + 1)
                        );
                    }
                }))
                .toArray(CompletableFuture[]::new);

        CompletableFuture.allOf(updates).join();

        assertThat(cacheClient.get("counter", Counter.class))
                .contains(new Counter(workers * incrementsPerWorker));
    }

    private record Counter(int value) {
    }
}
