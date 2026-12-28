package com.vural.payment;

/** The bank reply is malformed, unrecognized or belongs to another payment. */
public final class PaymentProtocolException extends IllegalStateException {
    public PaymentProtocolException(String message) {
        super(message);
    }
}
