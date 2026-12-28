package com.vural.simplefactory;

public final class ShapeFactory {
    public Shape getShape(String name) {
        return create(ShapeType.parse(name));
    }

    public Shape create(ShapeType type) {
        return switch (type) {
            case CIRCLE -> new Circle();
            case RECTANGLE -> new Rectangle();
            case SQUARE -> new Square();
            case null -> throw new IllegalArgumentException("A shape type is required");
        };
    }
}
