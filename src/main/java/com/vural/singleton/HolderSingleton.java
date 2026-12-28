package com.vural.singleton;

public final class HolderSingleton {
    private HolderSingleton() {}

    // The JVM initializes this class on first use of Holder.INSTANCE.
    private static class Holder {
        private static final HolderSingleton INSTANCE = new HolderSingleton();
    }

    public static HolderSingleton getInstance() {
        return Holder.INSTANCE;
    }
}
