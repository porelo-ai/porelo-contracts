# porelo-contracts

<img src="doc/images/crazy-chicken.svg" width="350" alt="Crazy chicken - just hatched">

> **Crazy chicken - just hatched.** Interfaces, formats and even the purpose may change any day. Use it only to try ideas, never to build on.

`porelo-contracts` holds every interface Porelo defines, each written once and ready to use from Java and Dart, so that
a program built on it speaks to Porelo exactly as Porelo's own parts do.

- **Every contract in one place**: what the daemon serves, what an adapter answers, the documents of a message transport
  and a message filter, and the planner's interface. [All of them](doc/contracts.md), with who serves and who calls each.
- **Ready to use**: Java artifacts and Dart packages with models, clients and, in Java, server interfaces, and OpenAPI
  and JSON Schema files for everything else.
- **Safe to build on**: each contract has a version, and a change that would break a caller cannot pass the build without
  a new major.

What this daemon is and which contracts it serves, asked in Java:

```java
try (var http = HttpClient.of(settings).connect()) {
    var info = new TaskControlClient(http).info(new InfoRequest(), Limits.within(Duration.ofSeconds(5)));
    info.contracts().forEach(each -> System.out.println(each.contract() + " " + each.version()));
}
```

Interfaces Porelo does not define, such as a forge's or Matrix's API, are not here.

## Using it

- **In Java**: add the artifact of the side you speak to, such as `org.fuin.porelo:porelo-contracts-daemon`.
- **In Dart**: add the package by a git pin, such as `porelo_contracts_daemon`.
- **In another language**: take the contract's file from [generated/openapi](generated/openapi) or
  [generated/json-schema](generated/json-schema).

In detail: [Using the contracts](doc/using.md).

## How it is built

Each contract is written in [TypeSpec](https://typespec.io) under [spec](spec/README.md); one script generates every
format from it, and the result is checked in under `generated/`, so nobody who uses a contract needs the generators. By
hand are only Json, the HTTP library with its stand-in for tests, and the same for Dart. In detail:
[Changing a contract](doc/changing-a-contract.md).

| Module | What it is |
|---|---|
| [base](base/README.md) | Json and what every generated contract stands on |
| [http](http/README.md) | A server and a client over HTTP/1.1 on an owner-only Unix socket |
| [http-stand-in](http-stand-in/README.md) | A scripted server for the tests of a program that calls a contract |
| [adapter](adapter/README.md) | The contracts between the daemon and its adapters |
| [messaging](messaging/README.md) | The documents of a message transport and a message filter |
| [daemon](daemon/README.md) | The contracts the daemon serves |
| [planner](planner/README.md) | The records of the planner's contract |

How a change is proposed is in [CONTRIBUTING](CONTRIBUTING.md).

## License

What others build on is Apache-2.0: the seven published Java artifacts and the three Dart packages, each with its own
LICENSE. Everything else, the TypeSpec sources, the tools and the templates among it, is LGPL-3.0-or-later, see
[LICENSE](LICENSE).
