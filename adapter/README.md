# Porelo Contracts Adapter

This published library, `porelo-contracts-adapter`, holds the contracts between the daemon and its adapters: a record
for each model, and a client and a server interface for each contract. It holds no adapter.
[The contracts](../doc/contracts.md#between-the-daemon-and-its-adapters) lists them.

- It must never depend on `porelo-contracts-daemon`: an adapter does not call the daemon. It needs
  `porelo-contracts-http` alone, and through it `porelo-contracts-base`.
- **The Java code is not in this folder**: it is generated and lies in
  [generated/java/adapter](../generated/java/adapter), made from the folders of
  [the adapters' contracts](../spec/README.md#the-daemon-and-its-adapters) under `spec/`. It is never edited.
- By hand are only the tests, in [src/test/java](src/test/java).
