package com.vural;

import com.vural.singleton.DoubleCheckedLockingSingleton;
import com.vural.singleton.EnumSingleton;
import com.vural.singleton.HolderSingleton;
import com.vural.singleton.SynchronizedSingleton;
import com.vural.singleton.UnsafeSingleton;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public class Main {
    private static final int CALLERS = 8;

    public static void main(String[] args) throws Exception {
        System.out.printf("Distinct instances observed by %d concurrent callers%n", CALLERS);
        compare("Unsafe (a race may go unobserved)", UnsafeSingleton::getInstance);
        compare("Synchronized", SynchronizedSingleton::getInstance);
        compare("Double-checked locking", DoubleCheckedLockingSingleton::getInstance);
        compare("Holder", HolderSingleton::getInstance);
        compare("Enum", EnumSingleton::getInstance);
    }

    private static void compare(String name, Supplier<?> accessor) throws Exception {
        var start = new CyclicBarrier(CALLERS);
        var results = new ArrayList<Future<Object>>();
        try (var pool = Executors.newFixedThreadPool(CALLERS)) {
            for (int i = 0; i < CALLERS; i++) {
                results.add(pool.submit(() -> {
                    start.await(5, TimeUnit.SECONDS);
                    return accessor.get();
                }));
            }
            var instances = Collections.newSetFromMap(new IdentityHashMap<>());
            for (var result : results) {
                instances.add(result.get(5, TimeUnit.SECONDS));
            }
            System.out.printf("%-35s %d%n", name, instances.size());
        }
    }
}
