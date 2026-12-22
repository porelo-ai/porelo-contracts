# Porelo Contracts Messaging

This published library, `porelo-contracts-messaging`, holds the documents of a message transport and of a message
filter, with each contract's name, version and functions. It runs neither: both are programs, called as
[the transport](../doc/transport.md) and [the filter](../doc/filter.md) say.

- It must never depend on `porelo-contracts-http`; it needs `porelo-contracts-base` alone.
- **The Java code is not in this folder**: it is generated and lies in
  [generated/java/messaging](../generated/java/messaging), made from [spec/transport](../spec/transport/README.md) and
  [spec/filter](../spec/filter/README.md). It is never edited.
- By hand are only the tests, in [src/test/java](src/test/java).
