# Common

What several contracts share, so that each of it is written once. It is no contract, and nothing serves it.

- [main.tsp](main.tsp): models of the daemon's contracts and `Clearance`, with what `errors.tsp` and `git.tsp` hold.
- [errors.tsp](errors.tsp): the errors every call may answer. Every contract but `Planner`, `Transport` and `Filter`
  uses it.
- [describe.tsp](describe.tsp): how an adapter, a transport or a filter says what it is, for `Adapter`, `Transport` and
  `Filter`.
- [git.tsp](git.tsp): where a forge hosts git, for a describe and for the daemon's contracts.

**Made from it**: a package `common` in each of
[the daemon's](../../generated/java/daemon/org/fuin/porelo/contracts/daemon/common),
[the adapters'](../../generated/java/adapter/org/fuin/porelo/contracts/adapter/common) and
[the messaging](../../generated/java/messaging/org/fuin/porelo/contracts/messaging/common) Java code, and
[common.dart](../../generated/dart/porelo_contracts_daemon/lib/common.dart).
