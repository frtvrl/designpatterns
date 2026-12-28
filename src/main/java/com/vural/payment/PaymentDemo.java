package com.vural.payment;

import java.util.Map;

public final class PaymentDemo {
    private PaymentDemo() {}

    public static void main(String[] args) {
        var payment = new Payment("demo-42", 12_345);
        var cedar = new PaymentClient<>(new CedarBankFactory(), request ->
                Map.of("order", request.get("order"), "code", "00"));
        var willow = new PaymentClient<>(new WillowBankFactory(), request ->
                "RESULT|" + request.split("\\|")[1] + "|REJECT");

        System.out.println("Cedar simulation: " + cedar.pay(payment));
        System.out.println("Willow simulation: " + willow.pay(payment));
    }
}
