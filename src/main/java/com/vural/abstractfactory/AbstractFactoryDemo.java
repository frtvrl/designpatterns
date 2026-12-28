package com.vural.abstractfactory;

import com.vural.abstractfactory.factories.GUIFactory;
import com.vural.abstractfactory.factories.MacOSFactory;
import com.vural.abstractfactory.factories.WindowsFactory;
import java.util.Locale;

public final class AbstractFactoryDemo {
    private AbstractFactoryDemo() {}

    public static GUIFactory selectFactory(String platform) {
        String name = platform == null ? "" : platform.strip().toLowerCase(Locale.ROOT);
        return switch (name) {
            case "macos" -> new MacOSFactory();
            case "windows" -> new WindowsFactory();
            default -> throw new IllegalArgumentException("Expected macos or windows");
        };
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            throw new IllegalArgumentException("Usage: AbstractFactoryDemo <macos|windows>");
        }
        new Application(selectFactory(args[0])).paint();
    }
}
