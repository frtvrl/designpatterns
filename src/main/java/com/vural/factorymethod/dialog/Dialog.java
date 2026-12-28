package com.vural.factorymethod.dialog;

import com.vural.factorymethod.button.Button;

public abstract class Dialog {
    public final void renderWindow() {
        Button button = createButton();
        button.render();
    }

    public abstract Button createButton();
}
