package com.vural;

import com.vural.payment.CedarBankFactory;
import com.vural.payment.Payment;
import com.vural.payment.PaymentClient;
import com.vural.payment.PaymentProtocolException;
import com.vural.payment.WillowBankFactory;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertThrows;

class PaymentResponseTest {
    private static final Payment ORDER = new Payment("order-1", 1);

    static Stream<Map<String, String>> invalidCedarReplies() {
        var nullCode = new HashMap<String, String>();
        nullCode.put("order", "order-1");
        nullCode.put("code", null);
        return Stream.of(
                Map.of("order", "order-1"),
                Map.of("code", "00"),
                Map.of("order", "order-2", "code", "00"),
                Map.of("order", "order-1", "code", "00", "extra", "1"),
                Map.of("order", "order-1", "code", "ACCEPT"),
                Map.of("order", "order-1", "code", "99"),
                nullCode);
    }

    @ParameterizedTest
    @NullSource
    @MethodSource("invalidCedarReplies")
    void cedarRejectsInvalidOrUnrelatedReplies(Map<String, String> reply) {
        var client = new PaymentClient<>(new CedarBankFactory(), request -> reply);
        assertThrows(PaymentProtocolException.class, () -> client.pay(ORDER));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "RESULT|order-1", "RESULT|order-1|ACCEPT|", "PAY|order-1|ACCEPT",
            "RESULT|order-2|ACCEPT", "RESULT|order-1|00", "RESULT|order-1|", "RESULT|order-1|PENDING"
    })
    void willowRejectsInvalidOrUnrelatedReplies(String reply) {
        var client = new PaymentClient<>(new WillowBankFactory(), request -> reply);
        assertThrows(PaymentProtocolException.class, () -> client.pay(ORDER));
    }
}
