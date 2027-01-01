# TaskControl

The tasks of this machine: which there are, starting one, following it and ending it. Every daemon serves it, and `Info`
names the other contracts it serves.

**Served by** `porelod`. **Called by** [the daemon's clients](../contracts.md#what-the-daemon-serves).

For example, `POST /TaskControl/Stop` with

```json
{"task": "fix-login"}
```

is answered with

```json
{"outcome": "STOPPED", "helpers": 3, "surviving": [], "detail": ""}
```

## What it does

- **`List`** answers every task, running or stopped; **`Watch`** does the same and goes on, with the whole list again at
  each change.
- **`CanStart`** says whether a start would work and what is missing; **`Start`** makes a task, or brings back one that
  is stopped, and shows each step as a stream.
- **`CheckoutPullRequests`** finds the pull requests open from a branch of a checkout, and **`StartReview`** has an agent
  review one of them.
- **`Tail`** follows one of a task's logs, **`Screen`** shows its terminal, and **`Result`** gives the file it hands
  back.
- **`CloseView`** closes the open view of a task's virtual screen, and nothing else of the task.
- **`StopStart`** ends a start under way, whoever began it.
- **`Stop`** ends a task and keeps its work; **`Remove`** takes it away with its workspace.
- **`Info`** and **`Describe`** say what this daemon is, what it offers and how it protects a task.

## What to know

- **`Remove` asks before it destroys.** While a task runs, holds work that never reached the gate, or cannot say what it
  holds, the outcome says so and nothing is removed. Show that as a question to the person.
- **Ask for `Start` as a stream**: building an image takes minutes.
- **`starts` of `List` and `Watch` shows every start, not only your own**, with its step, its `progress` and, where one
  was measured on this machine, the seconds left. One that succeeded goes once its task is in `tasks`; one that failed
  stays with `reason` and `detail`. Absent, the daemon is from before 1.14; a task is never told of a start.
- **A start and its task can both be there**: `container` of the start is then `name` of the task. Show them as one, with
  the start's step, or with why it failed.
- **`ALREADY_OVER` of `StopStart` is no fault.** The start may have succeeded, so look for its task; `Stop` ends that.
- **Send `Start` and `CanStart` only what the daemon offers.** Each input names its function by the mark
  `x-porelo-function`, one without it belongs to `TaskControl`. An input whose function is not in `Describe`'s answer is
  refused as `InvalidParameter` with its name, before anything is made; left out, `null` or `false` it asks for nothing,
  while an empty list does.
- **`display` of `Start` names the task for a person**, in one line of at most 100 characters. Its row and its running
  start give it back as `display`. It need not be unique, so never take it for the task: every call takes `name`.
- **`certificateMeantToEnd` of a task says not to offer another certificate**: its work is meant to end at
  `certifiedUntil`. Only the caller of `Start` can say so, beside `certifiedAhead`; a key certified ahead alone does not.
- **Send `noAgent` to `CanStart` too when the start will have no agent.** The answer then asks for no agent, provider,
  sign-in or model. What `Start` refuses beside it with `exitCode` 64, `CanStart` refuses as `InvalidParameter`.
  `UNKNOWN_PROVIDER` can still come, for a model the project file names.
- **`online` makes one task online**: its work goes to the central forge at once, with no approval. Without it a task of
  `default` is guarded. Show the person `target` of `CanStart` first, which names the address and the branch.
- **`CanStart` names what is missing for the forge.** `FORGE_CREDENTIAL_MISSING` and `SIGNING_KEY_MISSING` each carry the
  one command to run on that machine, as arguments.
- **`toolGrants` says which tools of which service a task gets.** Left out, the task gets what the project file releases,
  or what the starting task holds; an empty list grants nothing. At another task's unreviewed work, left out grants
  nothing too.
- **A daemon older than 1.3 does not judge `toolGrants`.** Ask `Info` before you rely on it.
- **`hostDirectory` of `Start` mounts a directory of the host into the task**, which the task can then read, change and
  delete in. Remind the person of the risk first and send `hostDirectoryAccepted` only when they go on. Offer it only
  where `Describe` names `HostDirectory`; no task can ask for it. `CanStart` does not judge it, so `Start` may refuse it
  after `READY`.
- **`hostDirectory` of a task names it, and an empty `path` says there is none.** Absent from a
  daemon that offers `HostDirectory`, it is not known: do not remove such a task to make it anew, or its directory is
  lost without a word.
- **`HostDirectoryRefused` also answers a start that brings a task back**, when the directory is gone or another one
  stands there.
- **`runtime` and `lacks` say what one task runs under and which protections it is without.** `Describe` speaks for the
  machine and its standard runtime; a task's own row is what its last start recorded.
    - `lacks` empty: the task lacks none.
    - Both absent: the runtime and the protections are not known. Say so, never that none is missing.
- **`weaker` says whether the task counts as weaker**, and absent it reads as true. Keep no rule of your own for it. The
  task's record, its waiting work and its messages say the same in the other contracts.
- **Show `runtimeNotice` of `CanStart` before the start, and pass its `id` as `runtimeNoticeShown`**, so that the person is
  told once. A start without it goes ahead too.
- **`heldRevision` of a task says when to read `HeldItems` of [Gate](gate.md) again**: whenever it differs from the last
  one seen. `held` can be the same although the list changed.
- **`view` of a task says whether it has a virtual screen to view, and `open` whether a view is open now**, whoever opened
  it. Absent, the task has none: offer nothing. No call opens a view; the person's command on the task's machine does.
- **`ViewNotClosed` says that the view may still be open.** Offer the person to try `CloseView` again.
- **`CheckoutPullRequests` answers in pages, and a page may be empty.** Ask on with `cursor` until it is absent; only then
  is it known that none is open.
- **Ask for `StartReview` as a stream, as for `Start`**: `start` in its answer is what `Start` answers. A refusal of the
  start itself stands there in `reason`; everything before is an error, with words to show where it has `detail`.
- **`online` of `StartReview` says the review's class, every time**: absent is guarded, also where the task that reviewed
  the pull request before is online. That task keeps its class, so the other one is answered with `ReviewKeepsClass`, and
  nothing is made. Tell the person that an online review's signed comments go out at once.
- **A call an older daemon does not have** answers `MethodNotFound`. Switch that one feature off and go on.
- **A word you do not know**, in an outcome for example, is shown as it is, never treated as a fault.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/task-control/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/task-control.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/task-control.yaml).
