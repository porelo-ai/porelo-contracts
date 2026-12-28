# Porelo Contracts

> **Just hatched.** Interfaces, formats and even the purpose may change any day. Use it only to try ideas, never to
> build on.

The contracts are the interfaces of Porelo, ready to use from Java and any other language, those of the daemon and the
planner from Dart too, so that your program speaks to Porelo exactly as Porelo's own parts do.

- **Start and follow tasks**: list the tasks of this machine, start one, watch what it does, end it.
- **Decide what a task may do**: answer its questions about the network, review what it pushed.
- **Add a part of your own**: a coding agent, a build tool, a forge, a message transport or a message filter that Porelo
  finds and uses like the ones it ships with.
- **Versioned**: each contract has a version of its own. Until the first release a contract may still change without a
  new first number; from then on a change that would break your program raises it.

[Every contract](contracts.md) is listed with who serves it and who calls it. An interface Porelo does not define, such
as a forge's or Matrix's, is not among them.

For example, asking the daemon in Java what it is and which contracts it serves:

```java
try (var http = HttpClient.of(settings).connect()) {
    var info = new TaskControlClient(http).info(new InfoRequest(), Limits.within(Duration.ofSeconds(5)));
    info.contracts().forEach(each -> System.out.println(each.contract() + " " + each.version()));
}
```

It prints one line for each contract, such as `TaskControl 1.0`.

## How to use them

- **[In Java](using.md#you-want-to-call-or-serve-a-contract-in-java)**: a Maven dependency on the side you speak to,
  such as `porelo-contracts-daemon`. It needs Java 25.
- **[In Dart](using.md#you-want-to-call-a-contract-in-dart)**: a package by a git pin, such as
  `porelo_contracts_daemon`.
- **[In another language](using.md#you-use-another-language)**: the contract's OpenAPI or JSON Schema file.

## A short technical overview

```
spec/ (TypeSpec) ──▶ OpenAPI 3.2 and 3.1, JSON Schema ──▶ Java records, clients and servers
                                                     └──▶ Dart models and clients
```

- **One source**: each contract is written once, in [TypeSpec](https://typespec.io), a language to describe interfaces
  in, and every other form is generated from it and checked in. See [Changing a contract](changing-a-contract.md).
- **HTTP on a local socket**: a call is a `POST` with a JSON document, but for the planner's, on a Unix socket only its
  owner can reach; what goes on for longer answers as a stream of events.
- **Three contracts are command lines**: Porelo runs a [transport](transport.md) and a [filter](filter.md) as programs and
  reads the JSON documents they print, and its own [setup script](setup.md) prepares a machine.
- **Why it is built this way** is in the [decisions](decisions.md).
