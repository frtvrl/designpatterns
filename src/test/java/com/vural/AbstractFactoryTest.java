package com.vural;

import com.vural.abstractfactory.AbstractFactoryDemo;
import com.vural.abstractfactory.Application;
import com.vural.abstractfactory.buttons.Button;
import com.vural.abstractfactory.buttons.MacOSButton;
import com.vural.abstractfactory.buttons.WindowsButton;
import com.vural.abstractfactory.checkboxes.Checkbox;
import com.vural.abstractfactory.checkboxes.MacOSCheckbox;
import com.vural.abstractfactory.checkboxes.WindowsCheckbox;
import com.vural.abstractfactory.factories.GUIFactory;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class AbstractFactoryTest {
    @Test
    void macFactoryCreatesMatchingProducts() {
        var factory = AbstractFactoryDemo.selectFactory(" macOS ");
        assertInstanceOf(MacOSButton.class, factory.createButton());
        assertInstanceOf(MacOSCheckbox.class, factory.createCheckbox());
    }

    @Test
    void windowsFactoryCreatesMatchingProducts() {
        var factory = AbstractFactoryDemo.selectFactory("WINDOWS");
        assertInstanceOf(WindowsButton.class, factory.createButton());
        assertInstanceOf(WindowsCheckbox.class, factory.createCheckbox());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "linux", "windows 11"})
    void unsupportedPlatformsNeverFallBackToWindows(String platform) {
        assertThrows(IllegalArgumentException.class, () -> AbstractFactoryDemo.selectFactory(platform));
    }

    @Test
    void applicationCreatesBothProductsOnceAndReusesThemOnRepaint() {
        var events = new ArrayList<String>();
        var app = new Application(new GUIFactory() {
            @Override
            public Button createButton() {
                events.add("create button");
                return () -> events.add("paint button");
            }

            @Override
            public Checkbox createCheckbox() {
                events.add("create checkbox");
                return () -> events.add("paint checkbox");
            }
        });

        app.paint();
        app.paint();

        assertEquals(List.of("create button", "create checkbox",
                "paint button", "paint checkbox", "paint button", "paint checkbox"), events);
    }
}
