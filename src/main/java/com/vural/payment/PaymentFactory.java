package com.vural.payment;

/** Both products use the same bank's message format. */
public interface PaymentFactory<M> {
    RequestBuilder<M> createRequestBuilder();

    ResponseParser<M> createResponseParser();

    @FunctionalInterface
    interface RequestBuilder<M> {
        M build(Payment payment);
    }

    @FunctionalInterface
    interface ResponseParser<M> {
        PaymentStatus parse(String expectedReference, M response);
    }
}
