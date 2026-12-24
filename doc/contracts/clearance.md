# Clearance

The blocked connections of one task to bare addresses, and the answers to them. It is what [Egress](egress.md) stands
on. A name the task may not reach is refused and logged, and never comes here.

**Served by** the watcher of the task's network block, on a socket of its own. **Called by** `porelod` and the command
line.

For example, `POST /Clearance/Verdict` with

```json
{"key": "q-3", "address": "192.0.2.10", "allow": true}
```

is answered with

```json
{"ok": true}
```

## What it does

- **`Subscribe`** streams each blocked connection to a bare address, and each answer to one.
- **`Verdict`** answers a question.
- **`Report`** brings a new question in; only the reader of the blocked packets calls it.

## What to know

- **Use `Egress` where you can**: one connection there covers every task, while each task has a `Clearance` socket of
  its own.
- **The first answer of a person stands.** An answer may also come after the question ran out.
- **`Subscribe` works only as a stream.**

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/clearance/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/clearance.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/clearance.yaml).
