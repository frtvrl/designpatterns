package com.vural.abstractfactory;

import com.vural.abstractfactory.buttons.Button;
import com.vural.abstractfactory.checkboxes.Checkbox;
import com.vural.abstractfactory.factories.GUIFactory;

public final class Application {
    private final Button button;
    private final Checkbox checkbox;

    public Application(GUIFactory factory) {
        button = factory.createButton();
        checkbox = factory.createCheckbox();
    }

    public void paint() {
        button.paint();
        checkbox.paint();
    }
}
