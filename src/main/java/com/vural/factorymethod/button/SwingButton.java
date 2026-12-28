package com.vural.factorymethod.button;

import java.awt.BorderLayout;
import java.awt.GraphicsEnvironment;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public final class SwingButton implements Button {
    @Override
    public void render() {
        if (GraphicsEnvironment.isHeadless()) {
            throw new IllegalStateException("Swing requires a display. Use html in a headless environment.");
        }
        SwingUtilities.invokeLater(SwingButton::showWindow);
    }

    private static void showWindow() {
        var frame = new JFrame("Factory Method");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        var close = new JButton("Close");
        close.addActionListener(event -> frame.dispose());
        frame.add(new JLabel("Hello World!", SwingConstants.CENTER), BorderLayout.CENTER);
        frame.add(close, BorderLayout.SOUTH);
        frame.setSize(320, 200);
        frame.setLocationByPlatform(true);
        frame.setVisible(true);
    }
}
