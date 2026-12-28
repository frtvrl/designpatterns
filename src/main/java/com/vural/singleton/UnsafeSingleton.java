package com.vural.singleton;

/** Counterexample only. Concurrent callers can both observe null and create separate instances. */
public final class UnsafeSingleton {
    private static UnsafeSingleton instance;

    private UnsafeSingleton() {}

    public static UnsafeSingleton getInstance() {
        var result = instance;
        if (result == null) {
            result = new UnsafeSingleton();
            instance = result;
        }
        return result;
    }
}
