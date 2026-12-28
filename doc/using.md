# Using the contracts

## You want to call or serve a contract in Java

Take the artifact that holds the contracts you need. Each has the group `org.fuin.porelo` and brings no third party's
jar but JSpecify.

| Artifact | What it holds |
|---|---|
| `porelo-contracts-daemon` | The daemon's contracts, `Clearance` and `Setup`: records, clients and server interfaces |
| `porelo-contracts-adapter` | The adapters' contracts: the same |
| `porelo-contracts-planner` | The planner's records; no client and no server interface |
| `porelo-contracts-messaging` | The documents of `Transport` and `Filter`; nothing of HTTP |
| `porelo-contracts-http` | The server and the client over a Unix socket, which the first two stand on |
| `porelo-contracts-http-stand-in` | A stand-in server for the tests of a program that calls a contract |
| `porelo-contracts-base` | Json and the types every generated record stands on |

```xml
<dependency>
    <groupId>org.fuin.porelo</groupId>
    <artifactId>porelo-contracts-daemon</artifactId>
    <version>0.1.0-SNAPSHOT</version>
</dependency>
```

A snapshot comes from Central's snapshot repository, `https://central.sonatype.com/repository/maven-snapshots/`.

Each contract has a package of its own, such as `org.fuin.porelo.contracts.daemon.taskcontrol`, with:

- **a record for each model**, and `<Method>Request` and `<Method>Answer` for each call;
- **what a record checks**: that each member is there and of its type, and a closed list's words. A bound such as
  `maxLength` or `pattern` is in the contract's file alone; who serves the contract holds a request to it;
- **`<Contract>Client`**, with a method for each call, on an `HttpClient`;
- **`<Contract>Server`**, the interface a program implements to serve it, and `<Contract>Routes`, which gives it to the
  HTTP server;
- **`<Contract>Contract`**, with its name, version and functions.

## You want to call a contract in Dart

Add the package by the commit you build against; none of them is on pub.dev.

```yaml
dependencies:
  porelo_contracts_daemon:
    git:
      url: https://github.com/porelo-ai/porelo-contracts.git
      path: generated/dart/porelo_contracts_daemon
      ref: <commit>
```

| Package | What it holds |
|---|---|
| `porelo_contracts_daemon` | The daemon's contracts, `Clearance` and `Setup`, a library for each |
| `porelo_contracts_planner` | The planner's models and client |
| `porelo_contracts_wire` | What both stand on; it comes with either, and each library exports it |

A program that takes both names the same commit in both pins, since each brings `porelo_contracts_wire` from its own.
The packages open no socket: a program gives them a `Transport` of its own.

## You use another language

| File | For |
|---|---|
| `generated/openapi/3.2/<contract>.yaml` | The whole description, the events of each stream included |
| `generated/openapi/3.1/<contract>.yaml`, `.json` | A tool that does not read 3.2; a stream is plain text there |
| `generated/openapi/daemon.json`, `daemon-task.json` | The daemon's contracts in one document, for a person's program and for a task's |
| `generated/json-schema/transport/`, `filter/`, `setup/` | The documents a transport, a filter or the setup script prints, and the lines of the setup's record |
| `spec/review/review-profile-<n>.schema.json` | The review documents that `Review` carries. They are kept as JSON Schema, not generated, since TypeSpec cannot say what they hold |

A Java artifact carries the 3.1 files of its contracts too, as `porelo-contracts/<contract>.json`.

## You want to know whether a newer version breaks you

Each contract has a version of its own, MAJOR.MINOR. Until the first release a contract may still change in place; from
then on:

- **The same major** goes on working, since a minor only adds. Pass over a member, or a word of an open list, that you
  do not know.
- **A new major** changed something you may stand on; compare the contract's file with the one you used.

`Info` of `TaskControl` answers the version of each contract a daemon serves, and an adapter's `Describe` that of each
of its services.

## The licenses

- **Apache-2.0**: the seven Java artifacts and the three Dart packages, each with its own LICENSE.
- **LGPL-3.0-or-later**: everything else in the repository.

In detail: [how a contract is changed](changing-a-contract.md), and [every contract](contracts.md).
