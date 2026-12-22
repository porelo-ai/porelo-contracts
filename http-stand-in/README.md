# Porelo Contracts HTTP Stand-In

This published library, `porelo-contracts-http-stand-in`, is a scripted server for the tests of a program that calls a
contract. It answers each call as the test says, also with what no sound server sends, and keeps every request as it
came. It is no server to run a program on.

```java
try (HttpStandIn daemon = HttpStandIn.at(directory.resolve("d.sock"))) {
    daemon.on(Operation.EVENTS, (received, answering) -> answering.document(answer.toDocument()));
    // ... the program under test calls ...
    assertThat(daemon.received()).hasSize(1);
}
```

- It is taken in test scope, and no module's main code may ever depend on it.
- It must never depend on a module that holds a contract; it needs `porelo-contracts-http` alone, and through it
  `porelo-contracts-base`.
