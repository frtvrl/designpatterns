package com.vural.payment;

import java.util.Objects;

public final class PaymentClient<M> {
    @FunctionalInterface
    public interface Transport<M> {
        M exchange(M request);
    }

    private final PaymentFactory.RequestBuilder<M> builder;
    private final PaymentFactory.ResponseParser<M> parser;
    private final Transport<M> transport;

    public PaymentClient(PaymentFactory<M> factory, Transport<M> transport) {
        this.builder = Objects.requireNonNull(factory.createRequestBuilder());
        this.parser = Objects.requireNonNull(factory.createResponseParser());
        this.transport = Objects.requireNonNull(transport);
    }

    public PaymentStatus pay(Payment payment) {
        Objects.requireNonNull(payment, "payment");
        M request = builder.build(payment);
        M response = transport.exchange(request);
        return parser.parse(payment.reference(), response);
    }
}
