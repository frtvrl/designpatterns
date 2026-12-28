# One payment client, two fictional banks

A checkout wants to submit the same order to either provider. Cedar accepts
a map of named fields and reports two-digit codes. Willow accepts a line
of text and replies with a word. Both need a request builder and a parser
that agree on the protocol.

## Run the simulation with JDK 25

```sh
./mvnw -Djava.awt.headless=true clean verify
java -cp target/classes com.vural.payment.PaymentDemo
```

[PaymentDemo](../src/main/java/com/vural/payment/PaymentDemo.java) passes
a local function to each client. Both use a sample order for 123.45 TRY.
The replies are scripted and no money moves.

```text
Cedar simulation: APPROVED
Willow simulation: DECLINED
```

## Follow one order

| Step | [Cedar](../src/main/java/com/vural/payment/CedarBankFactory.java) | [Willow](../src/main/java/com/vural/payment/WillowBankFactory.java) |
| --- | --- | --- |
| Input to both clients | `new Payment("demo-42", 12_345)` | `new Payment("demo-42", 12_345)` |
| Request | Map with `order=demo-42`, `minorUnits=12345`, `currency=TRY` | `PAY\|demo-42\|TRY\|123.45` |
| Sample reply | Map with `order=demo-42`, `code=00` | `RESULT\|demo-42\|REJECT` |
| Approved / declined | `00` / `05` | `ACCEPT` / `REJECT` |

[Payment](../src/main/java/com/vural/payment/Payment.java) stores a positive
number of kuruş as a long. Willow uses a scale of two to preserve amounts
such as 0.01 and 1.00 without floating-point rounding. References use 1–40
ASCII letters, digits, hyphens or underscores so they cannot inject a field
separator or a newline.

## Payment classes

```mermaid
classDiagram
    direction LR
    class PaymentFactory~M~ {
        <<interface>>
        +createRequestBuilder() RequestBuilder
        +createResponseParser() ResponseParser
    }
    class PaymentClient~M~ {
        +pay(payment) PaymentStatus
    }
    class RequestBuilder~M~ {
        <<interface>>
        +build(payment) M
    }
    class ResponseParser~M~ {
        <<interface>>
        +parse(reference, reply) PaymentStatus
    }
    class Transport~M~ {
        <<interface>>
        +exchange(request) M
    }
    CedarBankFactory ..|> PaymentFactory
    WillowBankFactory ..|> PaymentFactory
    PaymentClient ..> PaymentFactory : constructor
    PaymentClient --> RequestBuilder
    PaymentClient --> ResponseParser
    PaymentClient --> Transport
```

`M` is the message type for one provider. Cedar uses `Map<String, String>`
and Willow uses `String`. The builder and parser are nested interfaces of
`PaymentFactory`. The caller supplies `PaymentClient.Transport` separately,
so a test can replace the exchange with a local function.

[See the order of calls](../README.md#one-client-two-protocols)

## Why Abstract Factory?

[PaymentClient](../src/main/java/com/vural/payment/PaymentClient.java) obtains
both products from a single [PaymentFactory](../src/main/java/com/vural/payment/PaymentFactory.java).
It builds a request, calls the supplied transport once and parses the reply
against the submitted reference. Adding a bank requires a factory and a
matching transport. The checkout workflow stays the same.

The type parameter connects the builder, transport and parser. A Cedar
factory expects a map, so passing a Willow string transport fails at compile
time. Two banks sharing the same Java representation would need distinct
message types for that same compile-time protection.

Use a single adapter when encoding and parsing always change together and
only one consumer needs them. Separate products help here because each
format can be tested independently and the client can reuse both products.

## What happens when a reply is wrong?

A well-formed rejection returns `DECLINED`. A missing, malformed or
unrecognized reply, or a reply for another order, raises
[PaymentProtocolException](../src/main/java/com/vural/payment/PaymentProtocolException.java).
The transport is responsible for timeouts. Its exceptions propagate unchanged
and the client never retries automatically. A lost reply leaves the outcome unknown.

This exercise models only message conversion and correlation. A real
integration would also need authentication, idempotency, durable state and
reconciliation. The reference check alone cannot prevent duplicate payments.

## Tests worth reading

- [PaymentClientTest](../src/test/java/com/vural/PaymentClientTest.java) checks amounts, both outcomes, transport failure and a third test-only family that uses the existing client.
- [PaymentResponseTest](../src/test/java/com/vural/PaymentResponseTest.java) rejects a different order's approval, missing fields, extra delimiters and codes from the other bank.
- [FactoryDemoTest](../src/test/java/com/vural/FactoryDemoTest.java) checks the two console results.
