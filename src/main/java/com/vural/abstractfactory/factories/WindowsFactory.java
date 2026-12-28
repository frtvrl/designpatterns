package com.vural.abstractfactory.factories;

import com.vural.abstractfactory.buttons.Button;
import com.vural.abstractfactory.buttons.WindowsButton;
import com.vural.abstractfactory.checkboxes.Checkbox;
import com.vural.abstractfactory.checkboxes.WindowsCheckbox;

public final class WindowsFactory implements GUIFactory {

    @Override
    public Button createButton() {
        return new WindowsButton();
    }

    @Override
    public Checkbox createCheckbox() {
        return new WindowsCheckbox();
    }
}
