# Egress

What a task may reach on the network, and the questions a person answers when it wants to reach more.

**Served by** `porelod`. **Called by** [the daemon's clients](../contracts.md#what-the-daemon-serves).

For example, `POST /Egress/WidenTask` with

```json
{"task": "fix-login", "domains": ["docs.example.org"], "scope": "RUN"}
```

is answered with

```json
{"outcome": "WIDENED", "opens": ["docs.example.org"], "persisted": false, "detail": ""}
```

## What it does

- **`Prompts`** streams each blocked connection to a bare address, of every task, and **`Decide`** answers one.
- **`WidenTask`** and **`NarrowTask`** change what a running task may reach; **`SetClearance`** says whether
  a blocked connection to a bare address asks a person.
- **`Egress`** says what a project may reach and why, **`SetEgress`** what a change to it would open, and **`Sets`**
  which ready-made lists there are.
- **`Reach`** shows everything a task can get at.

## What to know

- **Questions are about bare addresses alone.** A name the task may not reach is refused and logged, and asks nobody.
- **One `Prompts` stream covers every task**, also those started later. It works only as a stream.
- **A connection that was refused is not tried again** when you allow it; whether the agent does so is its own business.
- **`NarrowTask` stops new connections** to a name unless another granted name covers it, and none already open.
- **`SetClearance` opens nothing by itself**: the block stays, and only the questions change.
- **`SetEgress` changes no file.** Call it with `dryRun`: it answers the lines a person writes into the project file.
  Without it the change is refused.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/egress/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/egress.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/egress.yaml).
