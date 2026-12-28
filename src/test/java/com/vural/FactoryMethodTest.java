package com.vural;

import com.vural.factorymethod.FactoryMethodDemo;
import com.vural.factorymethod.button.Button;
import com.vural.factorymethod.button.HtmlButton;
import com.vural.factorymethod.button.SwingButton;
import com.vural.factorymethod.dialog.Dialog;
import com.vural.factorymethod.dialog.HtmlDialog;
import com.vural.factorymethod.dialog.SwingDialog;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class FactoryMethodTest {
    @Test
    void htmlDialogCreatesAnHtmlButton() {
        var dialog = assertInstanceOf(HtmlDialog.class, FactoryMethodDemo.selectDialog(" HTML "));
        assertInstanceOf(HtmlButton.class, dialog.createButton());
    }

    @Test
    void selectingSwingAndCreatingItsProductRequiresNoDisplay() {
        var dialog = assertInstanceOf(SwingDialog.class, FactoryMethodDemo.selectDialog("sWiNg"));
        assertInstanceOf(SwingButton.class, dialog.createButton());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "windows", "unknown"})
    void rejectsUnsupportedTargets(String target) {
        assertThrows(IllegalArgumentException.class, () -> FactoryMethodDemo.selectDialog(target));
    }

    @Test
    @EnabledIf("java.awt.GraphicsEnvironment#isHeadless")
    void headlessSwingFailsBeforeSchedulingWindowCreation() {
        var error = assertThrows(IllegalStateException.class,
                () -> FactoryMethodDemo.main(new String[]{"swing"}));
        assertTrue(error.getMessage().contains("html"));
    }

    @Test
    void dialogCreatesAndRendersExactlyOneButton() {
        var events = new ArrayList<String>();
        Dialog dialog = new Dialog() {
            @Override
            public Button createButton() {
                events.add("create");
                return () -> events.add("render");
            }
        };

        dialog.renderWindow();

        assertEquals(List.of("create", "render"), events);
    }
}
