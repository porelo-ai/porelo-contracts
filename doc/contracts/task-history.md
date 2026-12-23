# TaskHistory

What a task wrote and used: its logs, its terminal, its usage and the record of its work.

**Served by** `porelod`. **Called by** [the daemon's clients](../contracts.md#what-the-daemon-serves).

For example, `POST /TaskHistory/Logs` with

```json
{"task": "fix-login"}
```

is answered with

```json
{"logs": [{"name": "task.log", "bytes": 91233, "at": "2026-05-04T09:41:10Z"}]}
```

## What it does

- **`Logs`** says which logs there are; **`LogBefore`** and **`ScreenBefore`** page back in a log or a terminal.
- **`LogArchive`** packs the logs of a task into one file on this machine.
- **`Usage`** says what a task used, and **`Records`** what the tasks of a project did.

## What to know

- **Ask for the logs, do not assume them**: which there are depends on how the task was started.
- **To follow a log while it grows**, use `Tail` of [TaskControl](task-control.md).
- **A work record keeps the tools its task was granted**, as `toolGrants`; an older record has an empty list.
- **After a removal**, usage and work records stay for as long as the account keeps records; the list of logs is empty.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/task-history/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/task-history.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/task-history.yaml).
