# Transport

A transport carries signed messages between Porelo installations. It is a program, not a server: Porelo runs it with a
verb, such as `send` or `poll`, and reads what it prints.

**Served by** porelo-message-matrix. **Run by** `porelod`.

For example, fetching what arrived into a directory, which prints nothing and exits 0:

```
$ adapter --limits services=1.0 poll --into incoming
```

Every document and member:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/transport/main.tsp), generated as
[JSON Schema](https://github.com/porelo-ai/porelo-contracts/tree/main/generated/json-schema/transport). Every answer
below names the model that describes it.

## Where Porelo finds it

A transport is one directory, `adapters/<name>/adapter`, under `$XDG_DATA_HOME/porelo` for one account or
`/usr/libexec/porelo` for a package. Its describe offers a service named `transport`, of the contract `Transport`, and
the directory's name equals the describe's `adapter`. Porelo runs only `adapter` and reads nothing else in the
directory.

## What holds for every verb

- **The time limits come before the verb**: `adapter --limits <line> <verb> ...`, with
  `services=<f>,machines=<f>,polling=<f>,retries=<f>` as the line. Each value is a decimal from 0.1 to 100 with at most
  two digits after the dot; the names come in any order, each at most once, and one left out is 1.0. A line that cannot
  be read exits 64 with `--limits: <what is wrong>` before anything is done.
- **The environment is chosen**: the search path, the account, its home, shell and temporary directory, its locale, time
  zone, XDG directories and user bus, the telemetry settings `OTEL_EXPORTER_OTLP_ENDPOINT` and `OTEL_SDK_DISABLED`, and
  nothing else of the caller's. Porelo adds `OTEL_SERVICE_NAME` and, while a trace runs, `TRACEPARENT`. Where the
  account sets none of `LANG`, `LC_ALL` and `LC_CTYPE`, `LANG` is `C.UTF-8`.
- **Standard output is one JSON object**, or nothing where the verb prints nothing.
- **Standard error reaches a person**, line by line as it comes, without control characters and without the secrets that
  were handed over. A secret made while the verb runs, or one written in two pieces, must never be written there. The
  last line that is not empty, cut to 300 characters, is shown as the cause when `setup` or `enroll` fails.
- **An option the describe does not announce is never passed**, a function it does not name is never called, and a
  lifecycle verb it does not list is never run.
- **A transport never changes a message's bytes**, never decides whether a message may be sent, never reads another
  transport's queue and never creates a directory: it delivers into the directory it is given by writing beside and
  renaming, and refuses or defers when something is missing.

### Standard input

A transport whose describe says `"secrets": "input"` is handed the model `Input` as one JSON object, and standard input
is closed after it. `settings` is there for a lifecycle verb and `settings`, `{}` when there are none; `secrets`
wherever Porelo kept some, for `poll`, `send`, `read` and `receipt` too, as the whole map the transport printed, key for
key. Once its input holds `secrets`, the transport reads no secret from its environment.

A transport that does not say so gets the bare settings on standard input and its secrets as environment variables.
Nothing else is ever written to standard input.

A setting named `*_file` is a path, never a value; one that carries its value inline has another name. No secret is ever
an argument.

### Exit codes

| Code | Meaning |
|---|---|
| 0 | done |
| 64 | usage: the command line is wrong, and nothing was done |
| 65 | the message cannot be carried |
| 69 | a feature the transport needs is not installed on this machine, or cannot be checked |
| 75 | temporary: the message is kept and tried again |
| 76 | the server's answer was not understood |
| 77 | refused by the server |
| 78 | configuration missing or not usable |

Every code but 0 and 75 is a refusal, said once.

Functions `admit` and `dismiss` may be announced and have no command line yet.

## Describe

`describe` reads nothing and prints `DescribeAnswer`. With anything more on its command line it exits 64.

## Carrying messages

| Verb | What it does | Prints |
|---|---|---|
| `send <file> <sig> --to <rest> [--shown <file>] [--mention <account>]` | Hands one message and its detached signature over. `<rest>` is the peer's address after its first colon | `SendAnswer` |
| `poll --into <dir> [--persons] [--wait <seconds>]` | Writes what arrived into the directory | nothing |
| `read <reference>` | Marks a message read, with the reading task's secrets; repeating it exits 0 | nothing |
| `receipt <reference> --by <address>` | Says how far a message came with one recipient; exits 0 for every state | `ReceiptAnswer` |

- **`--shown <file>`**, for a transport that announces `shown`: a file beside the message, written by the host from the
  checked message, holding the line a person is shown for it.
- **`--mention <account>`**, for one that announces `mention`: the account of the task or person the message is for.
- **`--persons`**, for one that announces `persons` or lists it under `takes`: hand over what people say in the
  conversation as well. It has no value.
- **`--wait <seconds>`**, a whole number from 1, for one that announces `waits`: the server may hold its answer open
  that long until something arrives. Porelo passes 30 times its services factor, rounded up.

`poll` writes into the directory:

- a message as `<name>.json`, exactly the bytes that were sent, with its signature as `<name>.json.sig`; one that came
  without a signature gets none and is held;
- the account that sent it, as the server names it, as `<name>.json.sender`, where the transport knows it;
- with `--persons`, a person's words as `<time>--<transport>-person-<id>.json`, which holds `PersonsWords` and has no
  signature.

An event the polling account sent itself is never handed over.

## Keeping a conversation

| Verb | Handed | Prints |
|---|---|---|
| `setup --project P --conversation N [--login L]` | settings, the account's and the conversation's secrets | `SetupAnswer` |
| `enroll --project P --conversation N --task T [--display S] [--login L]` | settings, the account's and the conversation's secrets | `EnrollAnswer` |
| `retire --project P --conversation N --task T [--login L]` | settings, the account's, the conversation's and the task's secrets | `RetireAnswer` |
| `join --project P --conversation N --person X [--login L]` | settings, the account's and the conversation's secrets | `JoinAnswer` |
| `part --project P --conversation N --person X` | settings, the account's and the conversation's secrets | `PartAnswer` |
| `members --project P --conversation N [--login L]` | settings, the account's and the conversation's secrets | `MembersAnswer` |
| `close --project P --conversation N [--login L]` | settings and the account's secrets alone | `CloseAnswer` |
| `clear --project P [--login L]` | settings and the account's secrets | `ClearAnswer` |
| `settings` | settings alone; no secrets, no network but to the telemetry's collector | `SettingsAnswer` |

- **`--conversation N`** stands right after `--project P`. A name is `[a-z][a-z0-9-]{0,47}`, and the same name in two
  projects is two conversations. `poll`, `send`, `read` and `receipt` take none, since the secrets they are handed say
  whose they are.
- **`--task T`** is `porelo-<P>-<task>`; `retire` gets the name `enroll` got.
- **`--display S`**, for a transport that announces `display`, is the nickname the task is shown under.
- **`--person X`** is a login of this host.
- **`--login L`**, for a transport that lists `login` under `takes`, is the person's login on this host,
  `[a-z][a-z0-9-]{0,31}`; for `close`, the login whose `setup` made the conversation. `part` never gets it.
- **`setup` is run again and again** and keeps what exists; one runs at a time for a transport's account.
- **`"admitted": false`** exits 0, with the `account` secrets, so that they are kept while a person lets this machine
  in.
- **`retire`, `part`, `clear` and `close` run again change nothing** and exit 0.
- **`close` leaves the room to be read** and takes no task out: one that still holds a task is refused with 78.
- **`members` changes nothing.** It is only run for a transport that takes its secrets on its standard input. Exit 75
  means the server cannot be reached, 78 that settings or secrets are missing.
- **Every map of secrets is complete** for the verbs that use it, and is never shown, logged or put into a task.
- **A credential the transport borrows** comes among the `secrets` of `setup` and `enroll`, under the name its describe
  gives. It is not kept: a value printed back under `secrets` or `account` is dropped.
- **Every verb but `setup` is fenced** to the hosts `reaches` named.
