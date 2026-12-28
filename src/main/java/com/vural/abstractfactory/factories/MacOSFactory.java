package com.vural.abstractfactory.factories;

import com.vural.abstractfactory.buttons.Button;
import com.vural.abstractfactory.buttons.MacOSButton;
import com.vural.abstractfactory.checkboxes.Checkbox;
import com.vural.abstractfactory.checkboxes.MacOSCheckbox;

public final class MacOSFactory implements GUIFactory {

    @Override
    public Button createButton() {
        return new MacOSButton();
    }

    @Override
    public Checkbox createCheckbox() {
        return new MacOSCheckbox();
    }
}
