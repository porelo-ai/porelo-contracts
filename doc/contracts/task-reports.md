# TaskReports

What a task tells whoever started it: short reports, pictures, and how its work ended.

**Served by** `porelod`. **Called by** [the daemon's clients](../contracts.md#what-the-daemon-serves).

For example, `POST /TaskReports/Reports` with

```json
{"task": "fix-login", "after": 4}
```

is answered with

```json
{
  "reports": [
    {
      "seq": 5,
      "kind": "progress",
      "text": "The tests pass; the change is pushed.",
      "at": "2026-05-04T09:40:02Z"
    }
  ],
  "last": 5,
  "more": false
}
```

## What it does

- **`Report`** and **`Done`** are the task's own calls: a report, and its word that it is finished or cannot go on.
- **`Reports`** reads the reports after the one you know.
- **`Shown`** lists the pictures a task shows and goes on with new ones; **`ShownContent`** reads the bytes of one.

## What to know

- **Porelo does not keep who read what.** Keep the number of the last report you took and ask for those after it.
- **`Done` counts only on the task's own socket**, and only where the project allows it. It neither stops nor removes
  the task.
- **The kind of a report is the task's own word**; Porelo passes it on unread.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/task-reports/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/task-reports.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/task-reports.yaml).
