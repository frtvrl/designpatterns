package com.vural.payment;

/** A TRY payment expressed in whole kuruş. */
public record Payment(String reference, long amountInKurus) {
    public Payment {
        if (reference == null || !reference.matches("[A-Za-z0-9_-]{1,40}")) {
            throw new IllegalArgumentException("Expected 1-40 letters (ASCII), digits, hyphens or underscores");
        }
        if (amountInKurus <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive");
        }
    }
}
