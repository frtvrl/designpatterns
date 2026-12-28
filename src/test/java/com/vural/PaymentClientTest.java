package com.vural;

import com.vural.payment.CedarBankFactory;
import com.vural.payment.Payment;
import com.vural.payment.PaymentClient;
import com.vural.payment.PaymentFactory;
import com.vural.payment.PaymentStatus;
import com.vural.payment.WillowBankFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class PaymentClientTest {
    private static final Payment ORDER = new Payment("order_7", 12_345);

    @ParameterizedTest
    @CsvSource({"00, APPROVED", "05, DECLINED"})
    void cedarUsesMinorUnitsAndTwoDigitCodes(String code, PaymentStatus expected) {
        var client = new PaymentClient<>(new CedarBankFactory(), request -> {
            assertEquals(Map.of("order", "order_7", "minorUnits", "12345", "currency", "TRY"), request);
            return Map.of("order", "order_7", "code", code);
        });

        assertEquals(expected, client.pay(ORDER));
    }

    @ParameterizedTest
    @CsvSource({"ACCEPT, APPROVED", "REJECT, DECLINED"})
    void willowUsesDecimalAmountsAndNamedResults(String result, PaymentStatus expected) {
        var client = new PaymentClient<>(new WillowBankFactory(), request -> {
            assertEquals("PAY|order_7|TRY|123.45", request);
            return "RESULT|order_7|" + result;
        });

        assertEquals(expected, client.pay(ORDER));
    }

    @ParameterizedTest
    @CsvSource({"1, 0.01", "100, 1.00", "110, 1.10", "9223372036854775807, 92233720368547758.07"})
    void preservesExactAmountsAcrossFormats(long minorUnits, String decimal) {
        var payment = new Payment("p-1", minorUnits);
        var cedar = new CedarBankFactory().createRequestBuilder().build(payment);
        var willow = new WillowBankFactory().createRequestBuilder().build(payment);

        assertEquals(Long.toString(minorUnits), cedar.get("minorUnits"));
        assertEquals("PAY|p-1|TRY|" + decimal, willow);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "bad|field", "line\nbreak", "12345678901234567890123456789012345678901"})
    void rejectsInvalidReferences(String reference) {
        assertThrows(IllegalArgumentException.class, () -> new Payment(reference, 1));
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1, Long.MIN_VALUE})
    void rejectsNonPositiveAmounts(long amount) {
        assertThrows(IllegalArgumentException.class, () -> new Payment("id", amount));
    }

    @Test
    void addingAnotherFamilyRequiresNoClientChanges() {
        var events = new ArrayList<String>();
        var factory = new PaymentFactory<String>() {
            @Override
            public RequestBuilder<String> createRequestBuilder() {
                events.add("builder");
                return payment -> "send " + payment.reference();
            }

            @Override
            public ResponseParser<String> createResponseParser() {
                events.add("parser");
                return (reference, response) -> {
                    assertEquals("ack send " + reference, response);
                    return PaymentStatus.APPROVED;
                };
            }
        };
        var client = new PaymentClient<>(factory, request -> {
            events.add(request);
            return "ack " + request;
        });

        assertEquals(PaymentStatus.APPROVED, client.pay(ORDER));
        assertEquals(PaymentStatus.APPROVED, client.pay(new Payment("next", 1)));
        assertEquals(List.of("builder", "parser", "send order_7", "send next"), events);
    }

    @Test
    void transportFailurePropagatesWithoutRetryingOrReportingADecline() {
        var calls = new AtomicInteger();
        var failure = new IllegalStateException("Simulated connection loss");
        var client = new PaymentClient<>(new CedarBankFactory(), request -> {
            calls.incrementAndGet();
            throw failure;
        });

        assertSame(failure, assertThrows(IllegalStateException.class, () -> client.pay(ORDER)));
        assertEquals(1, calls.get());
    }
}
