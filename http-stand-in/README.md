# Porelo Contracts HTTP Stand-In

A scripted server for the tests of a program that calls a contract, in test scope: it answers each call as the test
says, also with what no sound server sends, and keeps every request as it came.

```java
try (HttpStandIn daemon = HttpStandIn.at(directory.resolve("d.sock"))) {
    daemon.on(Operation.EVENTS, (received, answering) -> answering.document(answer.toDocument()));
    // ... the program under test calls ...
    assertThat(daemon.received()).hasSize(1);
}
```
