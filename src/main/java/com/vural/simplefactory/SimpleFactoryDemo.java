package com.vural.simplefactory;

public final class SimpleFactoryDemo {
    private SimpleFactoryDemo() {}

    public static void main(String[] args) {
        var factory = new ShapeFactory();
        for (var type : ShapeType.values()) {
            factory.create(type).draw();
        }
    }
}
