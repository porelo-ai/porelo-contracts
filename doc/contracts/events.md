# Events

The log of what matters for security on this account, such as approvals, clearances, credentials given to a task and
emergency stops, and of each task's life: when it was made, stopped and removed, and when its runs began and ended, with
their numbers.

**Served by** `porelod`. **Called by** [the daemon's clients](../contracts.md#what-the-daemon-serves).

For example, `POST /Events/VerifyEvents` with

```json
{}
```

is answered with

```json
{
  "holds": true,
  "lines": 412,
  "firstBroken": 0,
  "notAnchored": [],
  "missing": [],
  "anchorRead": true,
  "beforeAnchor": 0
}
```

## What it does

- **`Events`** answers the log, or what came after a time.
- **`VerifyEvents`** checks that no line was changed or taken out.

## What to know

- **Show a `kind` you do not know as it is.** A further kind changes no version.
- **A run's numbers are in the log on the machine alone.** `Events` answers that they were recorded, not the numbers.
- **Each line holds the hash of the one before**, and each hash also stands in the user's system journal.
- **`holds: false` is no error of the call.** The other members say what does not fit.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/events/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/events.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/events.yaml).
