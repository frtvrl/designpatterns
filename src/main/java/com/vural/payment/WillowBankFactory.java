package com.vural.payment;

import java.math.BigDecimal;

/** Fictional line protocol using decimal major units. */
public final class WillowBankFactory implements PaymentFactory<String> {
    @Override
    public RequestBuilder<String> createRequestBuilder() {
        return payment -> {
            var amount = BigDecimal.valueOf(payment.amountInKurus(), 2);
            return "PAY|" + payment.reference() + "|TRY|" + amount.toPlainString();
        };
    }

    @Override
    public ResponseParser<String> createResponseParser() {
        return (expectedReference, response) -> {
            if (response == null) {
                throw new PaymentProtocolException("Missing Willow response");
            }
            String[] fields = response.split("\\|", -1);
            if (fields.length != 3 || !"RESULT".equals(fields[0])) {
                throw new PaymentProtocolException("Invalid Willow response format");
            }
            if (!expectedReference.equals(fields[1])) {
                throw new PaymentProtocolException("Willow order mismatch");
            }
            return switch (fields[2]) {
                case "ACCEPT" -> PaymentStatus.APPROVED;
                case "REJECT" -> PaymentStatus.DECLINED;
                default -> throw new PaymentProtocolException("Unknown Willow result");
            };
        };
    }
}
