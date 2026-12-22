# TaskCare

Looking after tasks: what one still holds, its caption, its image, and the emergency stop for all of them.

**Served by** `porelod`. **Called by** [the daemon's clients](../contracts.md#what-the-daemon-serves).

For example, `POST /TaskCare/WorkHeld` with

```json
{"task": "fix-login"}
```

is answered with

```json
{"readable": true, "changedFiles": 2, "unpushedCommits": 1}
```

## What it does

- **`WorkHeld`** says what a task holds that never reached the gate.
- **`Panic`** stops every task at once and keeps new ones from starting unattended; **`LiftStartsHold`** lets them start
  again.
- **`Label`** gives a task a caption, **`RefreshTask`** brings its repository at the gate up to date and tells its
  agent.
- **`Prepare`** builds a project's image ahead of the first start; **`ImageSettings`** says what an image was built
  with.

## What to know

- **`readable: false` does not mean that nothing is held.** It means nobody could look.
- **`Panic` removes nothing.** Every workspace and every commit stays, and `Start` brings a task back.
- **A caption is not a new name**: the task keeps its name everywhere else.
- **Ask `WorkHeld` for one task**, not for each row of a list: it looks inside the container.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/task-care/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/task-care.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/task-care.yaml).
