# Issues

The issues of a tracker, read as a board and changed in batches. The planner stands on it.

**Served by** porelo-adapters. **Called by** the planner.

For example, `POST /Issues/Labels` with

```json
{"access": {"token": "<token>"}, "board": "shop/1", "scope": "shop/web"}
```

is answered with

```json
{"labels": [{"name": "bug", "color": "d73a4a"}]}
```

## What it does

- **`WholeBoard`** answers the board, **`ChangedSince`** what moved since you last asked, and **`Reload`** reads
  everything anew.
- **`Issues`**, **`Comments`** and **`Unlisted`** read single issues, comments, and issues that are not on the board.
- **`Schema`** and **`Labels`** say what the board can hold.
- **`Execute`** makes changes, in batches of commands.
- **`Attach`** gives a file to the tracker as an attachment, and **`Fetch`** writes an attachment into a file. An adapter
  may not have them.

## What `Execute` is sent and answers

```mermaid
classDiagram
    direction TB

    class ExecuteRequest {
        board
        withinMillis
    }
    class Batch {
        id
    }
    class Expectation {
        issue
        seen
    }
    class Command {
        id
        kind
    }
    class ExecuteAnswer
    class BatchResult {
        batch
        kind: written, conflict, notWritten
    }
    class CommandResult {
        command
        kind: done, unchanged, partly, failed, unknown, notSent
    }

    ExecuteRequest *-- "*" Batch : batches
    Batch *-- "*" Expectation : checked first
    Batch *-- "*" Command : then in order
    Expectation --> "*" Part : relies on

    ExecuteAnswer *-- "*" BatchResult : results
    BatchResult *-- "*" CommandResult : if written
    BatchResult --> "*" Issue : as it stands now
    BatchResult --> "0..1" Failure : why
    CommandResult --> "0..1" Failure : why

    BatchResult ..> Batch : by id
    CommandResult ..> Command : by id
```

A batch is carried out only if every expectation holds: the issue is still at the version you saw, in the parts you rely
on. Otherwise its result is `conflict`, and nothing of it is sent.

## What to know

- **An issue has one name, its `ref`**: the id people see, such as `web#12`. The adapter alone knows its form, so
  compare it as a whole and never take it apart or make one yourself.
- **Beside it stand three texts for one use each**: sort by `sortKey`, show `shortName`, and write `mention` into a
  commit message. None of them names an issue in a call.
- **Keep the `token` of an answer** and give it to `ChangedSince`. It is not yours to read, and one from before the last
  `Reload` is answered with the whole board.
- **`Reload` is for a person who asks for it**: it throws the adapter's copy away.
- **`Execute` does not fail for what the tracker says**: read the result of each command. `unknown` means it may have
  been written.
- **`Schema` names the tracker's own limits, the labels a new repository comes with, and which option stands for which
  priority.** A number it leaves out is the tracker's to refuse.
- **A file goes by its path, never inside a call.** `Attach` writes nothing into the issue: put the address it answers
  into the text with `Execute`. `Fetch` takes only an address the issue's text links now, and makes the file itself.
- **`Schema` says which types and sizes a board takes** in `limits.attachment`; without it the board takes none.
- **`continues` says that more follows**; the last answer has it false.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/issues/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/issues.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/issues.yaml).
