package com.vural;

import com.vural.abstrac.Application;
import com.vural.abstrac.buttons.MacOSButton;
import com.vural.abstrac.buttons.WindowsButton;
import com.vural.abstrac.checkboxes.MacOSCheckbox;
import com.vural.abstrac.checkboxes.WindowsCheckbox;
import com.vural.abstrac.factories.GUIFactory;
import com.vural.abstrac.factories.MacOSFactory;
import com.vural.abstrac.factories.WindowsFactory;
import com.vural.factory.button.Button;
import com.vural.factory.button.HtmlButton;
import com.vural.factory.dialog.Dialog;
import com.vural.factory.dialog.HtmlDialog;
import com.vural.shapefactory.Circle;
import com.vural.shapefactory.Rectangle;
import com.vural.shapefactory.Shape;
import com.vural.shapefactory.ShapeFactory;
import com.vural.shapefactory.Square;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class FactoryTest {
    static Stream<Arguments> shapes() {
        return Stream.of(
                Arguments.of("circle", Circle.class),
                Arguments.of("RECTANGLE", Rectangle.class),
                Arguments.of("Square", Square.class));
    }

    @ParameterizedTest
    @MethodSource("shapes")
    void selectsShapeIgnoringCase(String input, Class<? extends Shape> expected) {
        assertInstanceOf(expected, new ShapeFactory().getShape(input));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"TRIANGLE", " circle "})
    void currentlyReturnsNullForUnsupportedShapes(String input) {
        assertNull(new ShapeFactory().getShape(input));
    }

    @Test
    void htmlDialogCreatesAnHtmlButton() {
        assertInstanceOf(HtmlButton.class, new HtmlDialog().createButton());
    }

    @Test
    void dialogCreatesAndRendersOneButton() {
        var events = new ArrayList<String>();
        Dialog dialog = new Dialog() {
            @Override
            public Button createButton() {
                events.add("create");
                return new Button() {
                    @Override public void render() { events.add("render"); }
                    @Override public void onClick() { fail("Dialog must delegate rendering"); }
                };
            }
        };

        dialog.renderWindow();

        assertEquals(List.of("create", "render"), events);
    }

    @Test
    void macFactoryCreatesMatchingProducts() {
        var factory = new MacOSFactory();
        assertInstanceOf(MacOSButton.class, factory.createButton());
        assertInstanceOf(MacOSCheckbox.class, factory.createCheckbox());
    }

    @Test
    void windowsFactoryCreatesMatchingProducts() {
        var factory = new WindowsFactory();
        assertInstanceOf(WindowsButton.class, factory.createButton());
        assertInstanceOf(WindowsCheckbox.class, factory.createCheckbox());
    }

    @Test
    void applicationPaintsBothProductsFromTheInjectedFactory() {
        var events = new ArrayList<String>();
        var app = new Application(new GUIFactory() {
            @Override
            public com.vural.abstrac.buttons.Button createButton() {
                return () -> events.add("button");
            }

            @Override
            public com.vural.abstrac.checkboxes.Checkbox createCheckbox() {
                return () -> events.add("checkbox");
            }
        });

        app.paint();

        assertEquals(List.of("button", "checkbox"), events);
    }
}
