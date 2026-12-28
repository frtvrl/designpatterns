package com.vural;

import com.vural.factorymethod.FactoryMethodDemo;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.util.Arrays;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.junit.jupiter.api.Assertions.*;

/** Run separately on a desktop or virtual display with ./mvnw -Dtest=SwingWindowIT test. */
class SwingWindowIT {
    @Test
    @Timeout(15)
    void clickingTheOnlyButtonDisposesTheWindow() throws Exception {
        assertFalse(GraphicsEnvironment.isHeadless(), "This test needs a display");
        FactoryMethodDemo.main(new String[]{"swing"});

        // The render task was queued first. Inspect and click on the event dispatch thread.
        SwingUtilities.invokeAndWait(() -> {
            var frames = Arrays.stream(Window.getWindows())
                    .filter(JFrame.class::isInstance)
                    .map(JFrame.class::cast)
                    .filter(JFrame::isShowing)
                    .toList();
            try {
                assertEquals(1, frames.size());
                var frame = frames.getFirst();
                assertEquals(JFrame.DISPOSE_ON_CLOSE, frame.getDefaultCloseOperation());
                var buttons = Arrays.stream(frame.getContentPane().getComponents())
                        .filter(JButton.class::isInstance)
                        .map(JButton.class::cast)
                        .toList();
                assertEquals(1, buttons.size());
                var button = buttons.getFirst();
                assertTrue(button.isShowing());
                assertEquals(1, button.getActionListeners().length);
                button.doClick(0);
                assertFalse(frame.isDisplayable());
            } finally {
                frames.forEach(JFrame::dispose);
            }
        });
    }
}
