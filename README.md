# porelo-contracts

<img src="doc/images/crazy-chicken.svg" width="350" alt="Crazy chicken - just hatched">

> **Crazy chicken - just hatched.** Interfaces, formats and even the purpose may change any day. Use it only to try ideas, never to build on.

`porelo-contracts` holds every interface Porelo defines, each written once and ready to use from Java, Dart and other
languages.

**The documentation:** [what the contracts are, with an example](doc/index.md), [how to use them](doc/using.md) and
[which there are](doc/contracts.md).

## How it is built

A contract is written in [TypeSpec](https://typespec.io) under [spec](spec/README.md), and what is made from it is
checked in under `generated/`. [Changing a contract](doc/changing-a-contract.md) has the steps, the tools and the
checks, and [the decisions](doc/decisions.md) say why it is so.

The Java modules, each published as an artifact of its own:

- [base](base/README.md) and [http](http/README.md), what the generated code stands on, and
  [http-stand-in](http-stand-in/README.md) for tests;
- [daemon](daemon/README.md), [adapter](adapter/README.md), [messaging](messaging/README.md) and
  [planner](planner/README.md), the contracts.

```
./mvnw -B -s settings.xml verify
```

How a change is proposed is in [CONTRIBUTING](CONTRIBUTING.md).

## License

LGPL-3.0-or-later, see [LICENSE](LICENSE), but for [what others build on](doc/using.md#the-licenses), which is
Apache-2.0.
