# TaskFiles

Files given to a task while it runs, by a person, by Porelo or by the task's own `porelo-mcp`, and files a person takes
out of a task. The agent reads what was given under `/porelo/files/` and can neither change nor remove it.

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
- **`TakeBack`** takes a file that was handed in away from the task again.
- **`TakeOut`** takes one file out of a task to the person, in parts, once they accepted the reminder.
- **`FilesOf`** lists one folder of a task, to choose a file from.

## What to know

- **A file handed in appears whole or not at all**: only when the last part is there and its SHA-256 is the one you named.
- **Keep a part at 2 MiB or less**; a whole request may have 8 MiB.
- **After a lost connection, go on handing in where the daemon stands**: `PartOutOfOrder` names the place. A file nobody
  continues for ten minutes is dropped.
- **`from` is what `porelo-mcp` said**: nobody checked that the file came from that address. A file a person or Porelo
  gave has none.
- **The task must be running** for a file to be given or taken back. `TakeOut` and `FilesOf` serve a stopped one too,
  which stays stopped.
- **`Describe` names `TakeOut` where a daemon has both calls.** Offer neither without it. A task's own socket has
  neither: only a person takes a file out.
- **Remind the person for each file** that it comes from an agent and may do harm when it is opened or run, and send
  `accepted` only then. Without it nothing is read.
- **Every part comes from one copy**: send the `copy` of the first answer with each further part, and check the SHA-256 at
  the end. After a lost connection, ask again with the same `copy` and `offset`; `CopyGone` says to begin anew. A copy waits ten minutes for the next call; one with `offset` equal to `bytes`
  says that you are done.
- **Names in a task are the agent's**: show them as text, and let the person choose where a file goes. An entry without
  `path` is shown, not chosen.
- **`takeOutLimit` of a task says how large a file may be**, as `handInLimit` does for the other direction.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/task-files/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/task-files.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/task-files.yaml).
