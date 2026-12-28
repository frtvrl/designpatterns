package com.vural;

import com.vural.singletonmultisafe.Singleton;
import java.util.ArrayList;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.*;

class SingletonTest {
    @Test
    void sequentialCallsReuseTheFirstInstance() {
        var first = com.vural.singleton.Singleton.getInstance("first");
        var second = com.vural.singleton.Singleton.getInstance("second");
        assertSame(first, second);
        assertEquals("first", second.value);
    }

    @Test
    @Timeout(20)
    void concurrentCallersShareOneDoubleCheckedInstance() throws Exception {
        int callers = 8;
        var start = new CyclicBarrier(callers);
        var results = new ArrayList<Future<Singleton>>();
        try (var executor = Executors.newFixedThreadPool(callers)) {
            for (int i = 0; i < callers; i++) {
                String value = "caller-" + i;
                results.add(executor.submit(() -> {
                    start.await(5, TimeUnit.SECONDS);
                    return Singleton.getInstance(value);
                }));
            }
            var first = results.getFirst().get(5, TimeUnit.SECONDS);
            assertNotNull(first);
            for (var result : results) {
                assertSame(first, result.get(5, TimeUnit.SECONDS));
            }
        }
    }
}
