package com.vural;

import com.vural.simplefactory.Circle;
import com.vural.simplefactory.Rectangle;
import com.vural.simplefactory.Shape;
import com.vural.simplefactory.ShapeFactory;
import com.vural.simplefactory.ShapeType;
import com.vural.simplefactory.Square;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class SimpleFactoryTest {
    private final ShapeFactory factory = new ShapeFactory();

    static Stream<Arguments> shapes() {
        return Stream.of(
                Arguments.of(" circle ", ShapeType.CIRCLE, Circle.class),
                Arguments.of("RECTANGLE", ShapeType.RECTANGLE, Rectangle.class),
                Arguments.of("\tSqUaRe\n", ShapeType.SQUARE, Square.class));
    }

    @ParameterizedTest
    @MethodSource("shapes")
    void textAndTypedInputsSelectTheSameProduct(String name, ShapeType type, Class<? extends Shape> product) {
        assertEquals(type, ShapeType.parse(name));
        assertInstanceOf(product, factory.getShape(name));
        assertInstanceOf(product, factory.create(type));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t\n", "TRIANGLE", "cir cle", "COLOR"})
    void rejectsInvalidShapeNamesAtTheBoundary(String name) {
        assertThrows(IllegalArgumentException.class, () -> factory.getShape(name));
    }

    @Test
    void rejectsMissingType() {
        assertThrows(IllegalArgumentException.class, () -> factory.create(null));
    }
}
