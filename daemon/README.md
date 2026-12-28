# Porelo Contracts Daemon

This published library, `porelo-contracts-daemon`, holds the contracts the daemon serves, `Clearance`, and
`Setup`: a record for each model, and a client and a server interface for each contract that has calls. It holds nothing
of the daemon itself.
[The contracts](../doc/contracts.md#what-the-daemon-serves) lists them.

- It must never depend on `porelo-contracts-adapter`: a client of the daemon knows no adapter. It needs
  `porelo-contracts-http` alone, and through it `porelo-contracts-base`.
- **The Java code is not in this folder**: it is generated and lies in
  [generated/java/daemon](../generated/java/daemon), made from the folders of
  [the daemon's contracts](../spec/README.md#what-the-daemon-serves) under `spec/`. It is never edited.
- By hand are only the tests, in [src/test/java](src/test/java).
