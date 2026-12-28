package com.vural.shapeabstract;

import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class FactoryProducerTest {
    static Stream<Arguments> shapes() {
        return Stream.of(
                Arguments.of("CIRCLE", Circle.class),
                Arguments.of("rectangle", Rectangle.class),
                Arguments.of("Square", Square.class));
    }

    @ParameterizedTest
    @MethodSource("shapes")
    void createsShapesThroughTheSelectedFactory(String name, Class<? extends Shape> expected) {
        var factory = assertInstanceOf(ShapeFactory.class, FactoryProducer.getFactory("sHaPe"));
        assertInstanceOf(expected, factory.getShape(name));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"TRIANGLE", " circle "})
    void currentlyReturnsNullForUnsupportedShapes(String input) {
        assertNull(FactoryProducer.getFactory("SHAPE").getShape(input));
    }

    @Test
    void currentlyReturnsNullForUnknownFactory() {
        assertNull(FactoryProducer.getFactory("COLOR"));
    }

    @Test
    void currentlyRejectsNullFactoryNameWithNullPointerException() {
        assertThrows(NullPointerException.class, () -> FactoryProducer.getFactory(null));
    }
}
