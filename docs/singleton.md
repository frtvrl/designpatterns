# Five ways to access a Singleton in Java 25

Run these commands from the repository root with JDK 25.

```sh
./mvnw clean verify
java -cp target/classes com.vural.Main
```

Eight callers start together for each implementation. The demo counts distinct
references using an identity set. A count of two exposes a race. A count of one
only describes that run. Restart the JVM to try another first access.

| Implementation | What happens on first access | Trade-off |
| --- | --- | --- |
| [UnsafeSingleton](../src/main/java/com/vural/singleton/UnsafeSingleton.java) | Two callers can read null and construct different objects. | Teaching counterexample only. There is no synchronization for publication. |
| [SynchronizedSingleton](../src/main/java/com/vural/singleton/SynchronizedSingleton.java) | The static synchronized method holds the class monitor during initialization. | Easy to follow. Every call acquires the monitor. |
| [DoubleCheckedLockingSingleton](../src/main/java/com/vural/singleton/DoubleCheckedLockingSingleton.java) | After taking the lock, a caller checks again in case another thread already initialized the instance. | A volatile read suffices on the fast path. Omitting the second check or volatile breaks the protocol. |
| [HolderSingleton](../src/main/java/com/vural/singleton/HolderSingleton.java) | Reading the nested holder's field triggers JVM class initialization. | A compact choice for lazy construction with fixed inputs. |
| [EnumSingleton](../src/main/java/com/vural/singleton/EnumSingleton.java) | The JVM creates the sole constant when the enum initializes. | Direct access through `INSTANCE` also works. Java serialization preserves enum identity. |

## What does the guarantee cover?

Each safe implementation has its own instance per defining class loader. This
does not coordinate multiple JVMs or protect future mutations of shared state.
For a fixed, lazily created object, start with the holder. For a service that
needs environment-specific dependencies, construct it at startup and inject it
into its consumers. This makes configuration explicit and allows test doubles.

The former `singleton.Singleton` and `singletonmultisafe.Singleton` examples
accepted a string, so the first caller effectively selected the value for
everyone. All five examples now live in `com.vural.singleton` and expose
`getInstance()` without a writable `value` field. The old threaded demos are
combined in `com.vural.Main`.

## Two callers, one instance

Both callers can observe a null reference before either enters the synchronized
block. In this example A wins the monitor. B must read the volatile field again
after acquiring the same monitor.

```mermaid
sequenceDiagram
    participant A as Caller A
    participant L as Class monitor
    participant B as Caller B
    Note over A,B: Both read null on the fast path
    A->>L: Acquire
    B->>L: Request entry
    Note over B: Wait for A
    Note over A: Recheck, construct and publish
    A->>L: Release
    L-->>B: Acquire
    Note over B: Recheck and reuse the instance
    B->>L: Release
```

In [DoubleCheckedLockingSingleton](../src/main/java/com/vural/singleton/DoubleCheckedLockingSingleton.java),
the second read resolves this race. The volatile field also makes the published
object visible to later callers that skip the synchronized block.
[HolderSingleton](../src/main/java/com/vural/singleton/HolderSingleton.java)
delegates lazy initialization to the JVM and avoids this explicit protocol.

## How the tests distinguish identity from initialization

[SingletonTest](../src/test/java/com/vural/SingletonTest.java) checks reference
identity with `assertSame` and checks the parameterless API. For each safe
implementation a fresh class loader isolates first access from earlier tests.
A barrier coordinates eight callers and timed futures propagate worker errors.
The unsafe example has no concurrent pass criterion.

The double-checked locking test also forces a specific ordering. The test
holds the class monitor, waits for another thread to block on it, then
initializes the instance while still holding the monitor. When the waiting
thread enters, it must return the existing object. This tests the second
check. Visibility on the unlocked path follows from the volatile write and
subsequent read under the Java Memory Model. A separate test checks that
the field remains volatile. A passing concurrency test alone cannot establish
that guarantee.

## Further reading

- [JLS 25 §12.4.2 — Class initialization](https://docs.oracle.com/javase/specs/jls/se25/html/jls-12.html#jls-12.4.2)
- [JLS 25 §17.4.5 — Happens-before order](https://docs.oracle.com/javase/specs/jls/se25/html/jls-17.html#jls-17.4.5)
- [Refactoring.Guru — Java Singleton examples](https://refactoring.guru/design-patterns/singleton/java/example), for comparison with the original double-checked locking example.
