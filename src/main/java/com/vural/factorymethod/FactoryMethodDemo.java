package com.vural.factorymethod;

import com.vural.factorymethod.dialog.Dialog;
import com.vural.factorymethod.dialog.HtmlDialog;
import com.vural.factorymethod.dialog.SwingDialog;
import java.util.Locale;

public final class FactoryMethodDemo {
    private FactoryMethodDemo() {}

    public static Dialog selectDialog(String target) {
        String name = target == null ? "" : target.strip().toLowerCase(Locale.ROOT);
        return switch (name) {
            case "html" -> new HtmlDialog();
            case "swing" -> new SwingDialog();
            default -> throw new IllegalArgumentException("Expected html or swing");
        };
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            throw new IllegalArgumentException("Usage: FactoryMethodDemo <html|swing>");
        }
        selectDialog(args[0]).renderWindow();
    }
}
