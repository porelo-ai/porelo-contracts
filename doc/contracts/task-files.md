# TaskFiles

Files given to a task while it runs, by a person, by Porelo or by the task's own `porelo-mcp`. The agent reads them
under `/porelo/files/` and can neither change nor remove them.

**Served by** `porelod`. **Called by** [the daemon's clients](../contracts.md#what-the-daemon-serves).

For example, `POST /TaskFiles/TakeBack` with

```json
{"task": "fix-login", "name": "report.pdf"}
```

is answered with

```json
{
  "file": {
    "name": "report.pdf",
    "bytes": 48213,
    "sha256": "9f86d081884c7d659a2feaa0c55ad015a3bf4f1b2b0b822cd15d6c15b0f00a08",
    "at": "2026-05-04T09:12:33Z",
    "by": "alex",
    "run": "1"
  }
}
```

## What it does

- **`HandIn`** gives a file, in parts.
- **`HandIns`** lists what was given, replaced and taken back, also after the task is gone.
- **`HandInFetched`** gives a file the task's own `porelo-mcp` fetched, and names the address it came from. Only the
  task's own socket has it, one file at a time, and it never holds a `HandIn` back.
- **`TakeBack`** takes a file out of the task again.

## What to know

- **A file appears whole or not at all**: only when the last part is there and its SHA-256 is the one you named.
- **Keep a part at 2 MiB or less**; a whole request may have 8 MiB.
- **After a lost connection, go on where the daemon stands**: `PartOutOfOrder` names the place. A file nobody continues
  for ten minutes is dropped.
- **`from` is what `porelo-mcp` said**: nobody checked that the file came from that address. A file a person or Porelo
  gave has none.
- **The task must be running** for a file to be given or taken back.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/task-files/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/task-files.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/task-files.yaml).
