# The source of the contracts

[TypeSpec](https://typespec.io) is a language to describe interfaces in; OpenAPI files and program code are generated
from it. Every contract of Porelo is written in it, in this folder.

The folder is for whoever changes a contract. Whoever uses one starts at [Using the contracts](../doc/using.md). What is
generated lies under `generated/`, and [Changing a contract](../doc/changing-a-contract.md) has the steps.

## The folders

One folder for each contract, `<contract>/main.tsp`. [The contracts](../doc/contracts.md) says which version each has,
and who serves and calls it.

### What the daemon serves

| Folder | What it describes | Its page |
|---|---|---|
| [task-control](task-control/README.md) | What tasks there are, how one starts, runs and ends, and what this daemon is; `Info` names the other contracts | [TaskControl](../doc/contracts/task-control.md) |
| [task-files](task-files/README.md) | Files handed to a running task, and files a person takes out of a task | [TaskFiles](../doc/contracts/task-files.md) |
| [task-reports](task-reports/README.md) | What a task reports and shows to whoever started it | [TaskReports](../doc/contracts/task-reports.md) |
| [task-history](task-history/README.md) | What a task wrote and used: logs, usage, work records | [TaskHistory](../doc/contracts/task-history.md) |
| [task-certificates](task-certificates/README.md) | The certificates of tasks, and what is signed and checked with them | [TaskCertificates](../doc/contracts/task-certificates.md) |
| [task-care](task-care/README.md) | Holds, the emergency stop, captions, images, and what a task still holds | [TaskCare](../doc/contracts/task-care.md) |
| [projects](projects/README.md) | The projects of this machine and their repositories | [Projects](../doc/contracts/projects.md) |
| [egress](egress/README.md) | What a task may reach, and the questions about what it may not | [Egress](../doc/contracts/egress.md) |
| [vault](vault/README.md) | The credentials of the account, never their values | [Vault](../doc/contracts/vault.md) |
| [gate](gate/README.md) | The review of what tasks pushed, and the way of approved work into its checkout or to its forge | [Gate](../doc/contracts/gate.md) |
| [agents](agents/README.md) | The model providers, models, agents and ecosystems of this machine | [Agents](../doc/contracts/agents.md) |
| [messaging](messaging/README.md) | The conversations of a project, and the messages held for a person | [Messaging](../doc/contracts/messaging.md) |
| [machine](machine/README.md) | This machine: its checks, limits, installation and folders | [Machine](../doc/contracts/machine.md) |
| [events](events/README.md) | The account's event log | [Events](../doc/contracts/events.md) |
| [clearance](clearance/README.md) | The blocked connections of one task, and the answers about them | [Clearance](../doc/contracts/clearance.md) |

### The daemon and its adapters

| Folder | What it describes | Its page |
|---|---|---|
| [adapter](adapter/README.md) | What an adapter is and which services it offers | [Adapter](../doc/contracts/adapter.md) |
| [agent](agent/README.md) | How a coding agent is set up, started and read | [Agent](../doc/contracts/agent.md) |
| [build](build/README.md) | Where a branch points, and what a commit's build did | [Build](../doc/contracts/build.md) |
| [review](review/README.md) | A pull request's review: its facts, its conversation, its merge | [Review](../doc/contracts/review.md) |
| [directory](directory/README.md) | The accounts, keys, organizations and repositories of a forge | [Directory](../doc/contracts/directory.md) |
| [admin](admin/README.md) | Deploy keys, and a repository created | [Admin](../doc/contracts/admin.md) |
| [ecosystem](ecosystem/README.md) | What a build tool's project needs in a task | [Ecosystem](../doc/contracts/ecosystem.md) |
| [issues](issues/README.md) | The issues of a tracker, read as views and changed by commands | [Issues](../doc/contracts/issues.md) |

### Programs, run by a command line

| Folder | What it describes | Its page |
|---|---|---|
| [transport](transport/README.md) | Carries signed messages between Porelo installations | [Transport](../doc/transport.md) |
| [filter](filter/README.md) | Judges a message before it goes on | [Filter](../doc/filter.md) |
| [setup](setup/README.md) | What the setup script says of a machine, and the record of what was added to it | [Setup](../doc/setup.md) |

### The planner

| Folder | What it describes | Its page |
|---|---|---|
| [planner](planner/README.md) | The planning board of a project and the work on it | [Planner](../doc/contracts/planner.md) |

### What is no contract

- [common](common/README.md) holds the models and errors several contracts share.
- [review](review/README.md) also holds the review profiles, `review-profile-<n>.schema.json`: JSON Schema written by
  hand for the documents `Review` carries.

## How a contract is written

A folder's name is in lower case with hyphens, such as `task-control`. Its `main.tsp` has one namespace,
`Porelo.<Contract>`, and one `@service`, which carries

```
@extension("x-porelo-contract", #{ service: "<name in a describe>", contract: "<Contract>",
    functions: #[#{ name: "...", mandatory: true, since: 0 }] })
```

One whole call, made up for this page, with its request, its answer and an error:

```
/** The request of Pause. */
model PauseRequest {
    /** The task's name. */
    task: string;
}

/** The answer of Pause. */
model PauseAnswer {
    /** Since when it stands still. */
    since: string;
}

/** The task stands still already. */
@error
@extension("x-porelo-kind", "conflict")
model AlreadyPaused {
    @statusCode _: 409;
    error: "AlreadyPaused";
    parameters: {
        task: string;
    };
}

alias Errors = CommonErrors | AlreadyPaused;

/** Lets a task stand still. */
@post
@route("/TaskControl/Pause")
@extension("x-porelo-function", "TaskControl")
@extension("x-mcp", true)
op Pause(@body request: PauseRequest): PauseAnswer | Errors;
```

### A call

- The route is `/<Contract>/<Method>`, and the operationId is the method's bare name.
- A request and an answer are always models of their own, `<Method>Request` and `<Method>Answer`, also when they have no
  member.
- Two exceptions: `Planner` keeps paths, methods and errors of its own, and `getDescription` of `TaskControl` is
  `GET /openapi`.

### A stream

- `@extension("x-porelo-stream", "asked")` when the caller may ask for it, `"only"` when the call answers nothing else.
- The answer is then `<Method>Answer | SSEStream<<Method>Events>`, with
  `@events union <Method>Events { more: <Method>Answer, last: <Method>Answer }`.

### An error

- It names its kind, and the kind fixes the status:

| Kind | Status |
|---|---|
| `refused` | 403 |
| `unknown` | 404 |
| `conflict` | 409 |
| `invalid` | 422 |
| `failed` | 500 |
| `not-supported` | 501 |
| `unavailable` | 503 |

- A contract's errors are one alias, `Errors`, that every call answers. `Adapter` has only the shared ones.

### Members

| Written | What it means |
|---|---|
| `name: T` | Always there |
| `name?: T` | Left out when it has no value |
| `name: T \| null` | Always there, and may be null |
| `name?: T \| null` | Left out and null mean different things; it is `Given` in Java and Dart |

- With `@extension("x-porelo-null", "left-out")` a reader takes null as left out.
- A whole number is `int64`, a fraction `float64`, a time a `string`, a free object `Record<unknown>`, a map
  `Record<T>`.
- The order of the members is their order on the wire.
- Names are those on the wire, reserved words too, escaped with backticks where TypeSpec needs it.

### Lists of words

- **A closed list** is an `enum` named for what it is, never an inline union. A member that is always one word may hold
  it as a literal, which Java and Dart read as text.
- **An open list** is a `string` with `@extension("x-porelo-words", #["a", "b"])`. Answers of the daemon and of the
  planner use it, since a reader passes over a word it does not know.
- **A model a request holds too** keeps the enum, and says so.

### The marks

| Mark | Where | What it says |
|---|---|---|
| `x-porelo-function` | every call of a contract with functions | The function it belongs to |
| `x-porelo-function` | a member of the requests of `Start` and `CanStart` | The function it belongs to; without the mark, `TaskControl` |
| `x-porelo-since` | a call added later | The minor that added it |
| `x-porelo-unreadable`, `"leave-out"` | a member | A reader leaves it out when it cannot read it |
| `x-porelo-absent`, `"default"` | an optional member that is true or false and has a default | A reader takes its default where it is absent or null, and refuses any other value that is not true or false; without the mark it reads as absent |
| `x-porelo-task`, `"false <reason>"` | a member, or a call of the planner with `x-mcp: true` | A task is not offered it, and the planner refuses a task's call of it |
| `x-mcp`, `true` or `"false <reason>"` | every call of the daemon and of the planner | Whether an agent may call it as a tool |
| `x-mcp-access`, `"read"` or `"write"` | every call of the planner with `x-mcp: true`, exactly once | Whether it writes to the tracker or to a plan; a grant by access is judged by it, and a `GET` is never `write` |
| `x-needs-right` | a call of the planner | The right of the planner's own that a task's role has to hold, such as `decide` |

### Words

What a call, a model or a member means stands in the `/** */` above it, and every generated format carries it.
