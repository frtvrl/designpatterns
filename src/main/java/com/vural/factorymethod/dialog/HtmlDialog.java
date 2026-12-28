package com.vural.factorymethod.dialog;

import com.vural.factorymethod.button.Button;
import com.vural.factorymethod.button.HtmlButton;

public final class HtmlDialog extends Dialog {
    @Override
    public Button createButton() {
        return new HtmlButton();
    }
}
