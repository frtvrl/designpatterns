package com.vural.payment;

import java.util.Map;
import java.util.Set;

/** Fictional protocol using named fields and integer minor units. */
public final class CedarBankFactory implements PaymentFactory<Map<String, String>> {
    @Override
    public RequestBuilder<Map<String, String>> createRequestBuilder() {
        return payment -> Map.of(
                "order", payment.reference(),
                "minorUnits", Long.toString(payment.amountInKurus()),
                "currency", "TRY");
    }

    @Override
    public ResponseParser<Map<String, String>> createResponseParser() {
        return (expectedReference, response) -> {
            if (response == null || !response.keySet().equals(Set.of("order", "code"))) {
                throw new PaymentProtocolException("Invalid Cedar response fields");
            }
            if (!expectedReference.equals(response.get("order"))) {
                throw new PaymentProtocolException("Cedar order mismatch");
            }
            return switch (response.get("code")) {
                case "00" -> PaymentStatus.APPROVED;
                case "05" -> PaymentStatus.DECLINED;
                case null, default -> throw new PaymentProtocolException("Unknown Cedar code");
            };
        };
    }
}
