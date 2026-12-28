package com.vural;

import com.vural.abstractfactory.AbstractFactoryDemo;
import com.vural.factorymethod.FactoryMethodDemo;
import com.vural.payment.PaymentDemo;
import com.vural.simplefactory.SimpleFactoryDemo;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

import static org.junit.jupiter.api.Assertions.*;

@ResourceLock(Resources.SYSTEM_OUT)
class FactoryDemoTest {
    @Test
    void simpleFactoryPreservesTheOriginalDrawingOrder() {
        assertEquals(List.of("Inside Circle::draw() method.", "Inside Rectangle::draw() method.",
                "Inside Square::draw() method."), outputOf(() -> SimpleFactoryDemo.main(new String[0])));
    }

    @Test
    void renderingHtmlDoesNotSimulateAClick() {
        assertEquals(List.of("<button>Test Button</button>"),
                outputOf(() -> FactoryMethodDemo.main(new String[]{"html"})));
    }

    @Test
    void paintsBothProductsFromTheRequestedFamily() {
        assertEquals(List.of("You have created MacOSButton.", "You have created MacOSCheckbox."),
                outputOf(() -> AbstractFactoryDemo.main(new String[]{"macos"})));
        assertEquals(List.of("You have created WindowsButton.", "You have created WindowsCheckbox."),
                outputOf(() -> AbstractFactoryDemo.main(new String[]{"windows"})));
    }

    @Test
    void paymentDemoShowsBothSimulatedOutcomes() {
        assertEquals(List.of("Cedar simulation: APPROVED", "Willow simulation: DECLINED"),
                outputOf(() -> PaymentDemo.main(new String[0])));
    }

    @Test
    void selectionRequiresExactlyOneArgument() {
        for (String[] args : List.of(new String[0], new String[]{"first", "second"})) {
            assertThrows(IllegalArgumentException.class, () -> FactoryMethodDemo.main(args));
            assertThrows(IllegalArgumentException.class, () -> AbstractFactoryDemo.main(args));
        }
    }

    private static List<String> outputOf(Runnable demo) {
        var original = System.out;
        var buffer = new ByteArrayOutputStream();
        try (var capture = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            demo.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8).lines().toList();
    }
}
