package com.vural;

import com.vural.singleton.DoubleCheckedLockingSingleton;
import com.vural.singleton.EnumSingleton;
import com.vural.singleton.HolderSingleton;
import com.vural.singleton.SynchronizedSingleton;
import com.vural.singleton.UnsafeSingleton;
import java.lang.management.ManagementFactory;
import java.lang.reflect.Modifier;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.LockSupport;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

class SingletonTest {
    private static Stream<Class<?>> safeImplementations() {
        return Stream.of(SynchronizedSingleton.class, DoubleCheckedLockingSingleton.class,
                HolderSingleton.class, EnumSingleton.class);
    }

    private static Stream<Class<?>> allImplementations() {
        return Stream.concat(safeImplementations(), Stream.of(UnsafeSingleton.class));
    }

    @ParameterizedTest
    @MethodSource("allImplementations")
    void sequentialCallsReuseTheInstance(Class<?> type) throws Exception {
        var accessor = type.getMethod("getInstance");
        var first = accessor.invoke(null);
        assertInstanceOf(type, first);
        assertSame(first, accessor.invoke(null));
    }

    @ParameterizedTest
    @MethodSource("allImplementations")
    void callersCannotSupplyOrOverwriteConfiguration(Class<?> type) {
        for (var method : type.getMethods()) {
            if (method.getName().equals("getInstance")) {
                assertEquals(0, method.getParameterCount(), method::toString);
            }
        }
        for (var field : type.getFields()) {
            assertTrue(Modifier.isFinal(field.getModifiers()), field::toString);
        }
    }

    @Test
    void enumAccessorReturnsTheOnlyConstant() {
        assertEquals(1, EnumSingleton.values().length);
        assertSame(EnumSingleton.INSTANCE, EnumSingleton.getInstance());
    }

    @ParameterizedTest
    @MethodSource("safeImplementations")
    @Timeout(20)
    void concurrentFirstAccessReturnsOneInstance(Class<?> type) throws Exception {
        // Use fresh static state even if another test has already called getInstance().
        int callers = 8;
        var start = new CyclicBarrier(callers);
        var results = new ArrayList<Future<Object>>();
        try (var loader = isolatedLoader(type);
             var pool = Executors.newFixedThreadPool(callers)) {
            var freshType = loader.loadClass(type.getName());
            assertNotSame(type, freshType);
            var accessor = freshType.getMethod("getInstance");
            for (int i = 0; i < callers; i++) {
                results.add(pool.submit(() -> {
                    start.await(5, TimeUnit.SECONDS);
                    return accessor.invoke(null);
                }));
            }

            var first = results.getFirst().get(5, TimeUnit.SECONDS);
            assertInstanceOf(freshType, first);
            for (var result : results) {
                assertSame(first, result.get(5, TimeUnit.SECONDS));
            }
            assertSame(first, accessor.invoke(null));
        }
    }

    @Test
    void doubleCheckedLockingPublishesThroughAVolatileField() throws NoSuchFieldException {
        var instance = DoubleCheckedLockingSingleton.class.getDeclaredField("instance");
        assertTrue(Modifier.isVolatile(instance.getModifiers()),
                "Readers on the fast path rely on volatile publication");
    }

    @Test
    @Timeout(15)
    void doubleCheckedLockingRechecksAfterWaitingForTheMonitor() throws Exception {
        var type = DoubleCheckedLockingSingleton.class;
        try (var loader = isolatedLoader(type)) {
            var freshType = Class.forName(type.getName(), true, loader);
            var accessor = freshType.getMethod("getInstance");
            var contender = new FutureTask<>(() -> accessor.invoke(null));
            Object winner;
            synchronized (freshType) {
                // Force the contender past its first null check before we initialize reentrantly.
                var thread = Thread.ofPlatform().daemon().start(contender);
                awaitBlockedOnCurrentThread(thread);
                winner = accessor.invoke(null);
            }
            assertInstanceOf(freshType, winner);
            assertSame(winner, contender.get(5, TimeUnit.SECONDS));
        }
    }

    private static void awaitBlockedOnCurrentThread(Thread thread) {
        var threads = ManagementFactory.getThreadMXBean();
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (System.nanoTime() < deadline && thread.isAlive()) {
            var info = threads.getThreadInfo(thread.threadId());
            if (info != null && info.getThreadState() == Thread.State.BLOCKED
                    && info.getLockOwnerId() == Thread.currentThread().threadId()) {
                return;
            }
            LockSupport.parkNanos(TimeUnit.MILLISECONDS.toNanos(1));
        }
        fail("Contender did not wait for the class monitor");
    }

    private static URLClassLoader isolatedLoader(Class<?> type) {
        URL classes = type.getProtectionDomain().getCodeSource().getLocation();
        return new URLClassLoader(new URL[]{classes}, ClassLoader.getPlatformClassLoader());
    }
}
