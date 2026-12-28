package com.vural.simplefactory;

import java.util.Locale;

public enum ShapeType {
    CIRCLE, RECTANGLE, SQUARE;

    public static ShapeType parse(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("A shape name is required");
        }
        try {
            return valueOf(input.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Expected circle, rectangle or square, got " + input, ex);
        }
    }
}
