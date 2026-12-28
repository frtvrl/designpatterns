package com.vural.abstractfactory.factories;

import com.vural.abstractfactory.buttons.Button;
import com.vural.abstractfactory.checkboxes.Checkbox;

public interface GUIFactory {
    Button createButton();

    Checkbox createCheckbox();
}
