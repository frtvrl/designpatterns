package com.vural.factorymethod.dialog;

import com.vural.factorymethod.button.Button;
import com.vural.factorymethod.button.SwingButton;

public final class SwingDialog extends Dialog {
    @Override
    public Button createButton() {
        return new SwingButton();
    }
}
