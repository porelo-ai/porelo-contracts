# Filter

A filter judges each message before it goes on, and each file before a task gets it. It is a program, not a server:
Porelo runs it over a mailbox or over named files, and reads its answers and its exit code.

**Served by** porelo-message-sluice. **Run by** `porelod`.

For example, judging one file, which passes:

```
$ adapter --limits services=1.0 --screen reply.json
reply.json	ACCEPTED
```

Every document and member: [the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/filter/main.tsp),
generated as [JSON Schema](https://github.com/porelo-ai/porelo-contracts/tree/main/generated/json-schema/filter).

Porelo finds the filter as the one installed adapter, `adapters/<name>/adapter`, whose describe offers a service named
`filter`, of the contract `Filter`. All three functions are mandatory: a filter that lacks one is not used.

## The command lines

| Function | Command line |
|---|---|
| | `adapter describe` |
| `mailbox` | `adapter --limits <line> --mail <dir> [--blocking] [--stabilityDelayMillis <n>] [--receiptOnApproval <true\|false>]` |
| `inbound` | the same with `--inbound` |
| `screen` | `adapter --limits <line> --screen <file> [--screen <file> ...]` |

- **`describe`** stands alone, reads nothing, prints `DescribeAnswer` on one line and exits 0. With anything more it
  exits 64.
- **`--limits <line>`** is `services=<f>,machines=<f>,polling=<f>,retries=<f>`. Each value is a decimal from 0.1 to 100
  with at most two digits after the dot; a name left out is 1.0. A line that cannot be used exits 64 with
  `--limits: <what is wrong>` before anything is read.
- **`--mail <dir>`** names the mailbox whose directories are below.
- **`--blocking`** lets the verdict refuse. Without it the filter only reports: the envelope alone refuses, and each
  answer says with `wouldReject` what blocking would have refused.
- **`--inbound`** says the messages come from a peer the host does not vouch for; without it they are what a task sends.
- **`--stabilityDelayMillis <n>`** is how long a file must have stood unchanged before it is read; 0 for none.
- **`--receiptOnApproval <true|false>`** says whether a message that passed is answered too. One that blocking would
  have refused is always answered.
- **`--screen <file>`**, 1 to 16 times, names a file to judge, with none of the mailbox's options beside it.

## Exit codes

| Code | Meaning |
|---|---|
| 0 | everything passed |
| 1 | something was refused |
| 2 | a technical error, or a configuration or any other command line that cannot be used |
| 64 | the `--limits` line cannot be used, or `describe` was given anything more; nothing was read |

Whatever the code, `filter/accepted/` holds only what was checked and passed.

## The mailbox

```
<dir>/
├─ incoming/            messages to check, each signed one with its signature beside it
├─ filter/
│   ├─ accepted/        what passed, with its signature
│   ├─ feedback/        one answer for each message
│   ├─ rejected/        the refused originals - 0700
│   └─ error/           files that are no message, with the reason beside them - 0700
└─ sent/                what was sent before, where a repeated message id is looked up
```

- **The host makes the directories.** The filter creates none and does not start when one is missing.
- **A message is a file `*.json`**; its signature has the whole file name and `.sig`, as `a.json.sig`. What is filed is
  exactly the bytes that were checked, and a message and its signature move together.
- **In `error/` the reason lies beside the file**, under its whole name and `.error.txt`.
- **One instance runs for a mailbox**, held by `filter/.lock`; a second exits 2.
- **Every message is answered before it is filed.**

## An answer

Each file in `feedback/` is an A2A 1.0 `Message`, which is A2A's and not described in this repository. Porelo reads of
it:

- `role` is `ROLE_AGENT`; `messageId` is the answer's own; `contextId` and `taskId` are there when the message had them.
- `metadata.inReplyToMessageId` is the id of the message it answers, there only when that message had a usable one.
  Without it the answer belongs to no message.
- `parts` holds a text part for a person, listing every finding, and then a part whose `data` is one of two documents:
  the `Verdict` on a message that was judged, or the `Refusal` of a file that could not be. Only the `Refusal` has
  `rejectionKind`, `unprocessable`.
- Each finding has its `ruleId` and its `reason`, and one that counted against the message also a `summary`, one short
  sentence. A person reads them as they stand, so none holds a part of the message in clear text.

Nothing a rule matched stands in clear text in an answer, a log line or a file name.

## Screening

`--screen` prints one line for each file, in the order given, and moves nothing:

- `<name>`, a tab and `ACCEPTED`; or
- `<name>`, a tab, `REJECTED`, a tab and the number of findings, then each finding on a line of its own that begins with
  two blanks.

`<name>` is the file's name without its directory. A refused file whose name cannot be shown is named `sha256-` and 12
hexadecimal digits. When any file cannot be read, nothing is printed for any file and the exit is 2.
