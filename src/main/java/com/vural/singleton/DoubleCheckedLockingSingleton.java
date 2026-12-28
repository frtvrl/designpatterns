package com.vural.singleton;

public final class DoubleCheckedLockingSingleton {
    // A reader on the fast path must see the fully constructed object without taking the lock.
    private static volatile DoubleCheckedLockingSingleton instance;

    private DoubleCheckedLockingSingleton() {}

    public static DoubleCheckedLockingSingleton getInstance() {
        var result = instance;
        if (result == null) {
            synchronized (DoubleCheckedLockingSingleton.class) {
                // Another caller may have initialized the instance while we waited.
                result = instance;
                if (result == null) {
                    result = new DoubleCheckedLockingSingleton();
                    instance = result;
                }
            }
        }
        return result;
    }
}
