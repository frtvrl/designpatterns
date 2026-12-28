# Design Patterns in Java 25

[![Java 25 CI on gh-08/java25-build](https://github.com/frtvrl/designpatterns/actions/workflows/java-ci.yml/badge.svg?branch=gh-08%2Fjava25-build&event=push)](https://github.com/frtvrl/designpatterns/actions/workflows/java-ci.yml?query=branch%3Agh-08%2Fjava25-build)

How can a checkout support two banks without knowing either bank's message format?
This project uses a payment simulation to explore Abstract Factory, then compares
three ways to create products and five ways to initialize a Singleton.

[Run the example](#run-the-example) · [Explore the patterns](#explore-the-patterns) · [Tests and coverage](#tests-and-coverage)

## Run the example

Use JDK 25. The Maven Wrapper downloads Maven and the build dependencies on the first run.

```sh
git clone --branch gh-08/java25-build https://github.com/frtvrl/designpatterns.git
cd designpatterns
./mvnw -Djava.awt.headless=true clean verify
java -cp target/classes com.vural.payment.PaymentDemo
```

On Windows, use `mvnw.cmd` in Command Prompt or `.\mvnw.cmd` in PowerShell.
In PowerShell, quote the option `"-Djava.awt.headless=true"`.

```text
Cedar simulation: APPROVED
Willow simulation: DECLINED
```

Both fictional banks receive the same order for **123.45 TRY**. Cedar expects
`12345` in a map of fields. Willow expects `123.45` in a delimited string.
The [demo](src/main/java/com/vural/payment/PaymentDemo.java) supplies scripted
replies in memory. It sends no network requests and moves no money.

## One client, two protocols

At construction, [PaymentClient](src/main/java/com/vural/payment/PaymentClient.java)
asks one factory for a matching request builder and response parser. The caller
supplies the transport. Each payment then follows the same path.

```mermaid
sequenceDiagram
    participant C as PaymentClient
    participant B as RequestBuilder
    participant T as Transport
    participant P as ResponseParser
    C->>B: build(payment)
    B-->>C: request
    C->>T: exchange(request)
    T-->>C: response
    C->>P: parse(reference, response)
    alt Matching reference and known result
        P-->>C: APPROVED or DECLINED
    else Invalid reply or different order
        P-->>C: throws IllegalStateException
    end
```

**What if the bank never replies?** The client propagates the transport error.
A timeout leaves the outcome unknown. Automatically resending the request
could submit the payment twice. The [tests](src/test/java/com/vural/PaymentClientTest.java)
check that the transport is called once and show how to add a third provider
without editing the client.

[Payment class diagram](docs/payments.md#payment-classes) · [Protocol examples](docs/payments.md#follow-one-order) · [Invalid reply tests](src/test/java/com/vural/PaymentResponseTest.java)

## Explore the patterns

| Design question | Implementation and UML | Test to read |
| --- | --- | --- |
| How can two threads both see an empty instance? | [Singleton and the second check](docs/singleton.md#two-callers-one-instance) | [Concurrent first access](src/test/java/com/vural/SingletonTest.java) |
| When do an enum and a switch suffice? | [Simple Factory](docs/factories.md#simple-factory) | [Shape names and invalid input](src/test/java/com/vural/SimpleFactoryTest.java) |
| Which part of rendering should a subclass control? | [Factory Method](docs/factories.md#factory-method) | [One button per render](src/test/java/com/vural/FactoryMethodTest.java) |
| How do a button and checkbox stay in the same family? | [Abstract Factory](docs/factories.md#abstract-factory) | [Product selection and reuse](src/test/java/com/vural/AbstractFactoryTest.java) |

Try the other examples after the build. The Singleton demo deliberately includes
an unsafe implementation. Observing one instance in a run cannot establish thread safety.

```sh
java -cp target/classes com.vural.Main
java -cp target/classes com.vural.simplefactory.SimpleFactoryDemo
java -cp target/classes com.vural.factorymethod.FactoryMethodDemo html
java -cp target/classes com.vural.abstractfactory.AbstractFactoryDemo macos
```

## Tests and coverage

The [Java 25 workflow](.github/workflows/java-ci.yml) runs on pushes to
`gh-08/java25-build` and pull requests targeting that branch or `main`.
JUnit Jupiter runs **85 headless tests** and **1 Swing integration test**.
The Swing test opens a window, clicks its button and verifies that the window
is disposed.

To reproduce both stages on Linux with Xvfb and xauth installed, run these
commands in order. The second stage keeps the first stage's coverage data.

```sh
./mvnw -B -ntp -Djava.awt.headless=true clean verify
xvfb-run -a ./mvnw -B -ntp -Djava.awt.headless=false -Dtest=SwingWindowIT -Djacoco.append=true verify
```

Open `target/site/jacoco/index.html` locally. On GitHub, open a successful
[workflow run](https://github.com/frtvrl/designpatterns/actions/workflows/java-ci.yml?query=branch%3Agh-08%2Fjava25-build)
and download `jacoco-java-25` for HTML, XML and CSV reports. GitHub retains
each archive for 14 days.

| [Reference run #1](https://github.com/frtvrl/designpatterns/actions/runs/52345396216) | Covered | Total | JaCoCo |
| --- | ---: | ---: | ---: |
| Lines | 172 | 193 | 89.12% |
| Branches | 60 | 64 | 93.75% |

The badge tracks the latest branch push. The table records one verified run.
The uncovered lines belong to the [Singleton console demo](src/main/java/com/vural/Main.java).
