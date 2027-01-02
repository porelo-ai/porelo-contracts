# Planner

The planning board of a project: its stories and issues, what is planned next, and the work agents do on it.

**Served by** porelo-planner. **Called by** the planner's screen in the window, porelo-mcp.

For example, `PUT /projects/shop/issues/web%2312/fields` with

```json
{
  "priority": "High",
  "seen": {
    "web#12": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
  }
}
```

is answered with

```json
{
  "revision": "r-108",
  "versions": {
    "web#12": "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb"
  }
}
```

## What it does

- **The board**: `/projects/{project}/outline` answers it in short, `/events` follows it, and `/search` and `/query`
  look for something in it.
- **Changes**: `/moves` moves items to another state, `/changes` applies many changes at once, and an issue or a story
  has a path for each part a person edits.
- **Attachments**: `/items/{item}/attachments` attaches a file to an issue or a story, answers one and takes one out
  again, a file always as its bytes and never inside JSON. The board says which types and sizes it takes. A task may
  fetch and remove one, never attach one.
- **Plans**: `/plans` holds drafts and running plans, `/analyses` the agents that look at stories before the work.
- **Picking**: `/plan-candidates` says of each issue of the board whether a draft can release it, and if not, why.
- **Variants**: `/plans/{plan}/variants` keeps named inputs of a running plan with the ends they gave, and takes one
  over.
- **Report**: `/plans/{plan}/report` tells what happened under a plan from a revision
  on, for the person without one since they last marked it as read.
- **A plan's deputy**: `/plans/{plan}/work` and `/plans/{plan}/watch` show a task what waits and what runs in its plan;
  `/plans/{plan}/issues/{issue}/needs-you` takes its answer, and `/plans/{plan}/tasks/{task}/report` its finding.
  It runs only while the person has it switched on: at the release, or by `PUT /plans/{plan}/deputy`.
- **A plan's assistant**: `POST /plans/{plan}/inputs` changes one input of its running plan, and
  `/plans/{plan}/stories/{story}/split` makes new issues of a story. Both need the right `plan`.
- **The person's assistant**: `POST /assistant` starts a task that talks with the person and changes the board for them.
  `GET /assistant` says before that which lines `project.yml` still lacks for it.
- **Work**: `/stories/{story}/work` starts, shows and stops the tasks that work on a story.
- **Saves**: `/saves` holds the changes the tracker refused and those that wait for the person to decide.

## What becomes of a save

A change that is queued is written later, and may be held back. `/saves/{save}` says where it stands:

```mermaid
stateDiagram-v2
    [*] --> QUEUED : a change is taken
    QUEUED --> SAVING : its turn
    SAVING --> SAVED : written whole
    SAVING --> HELD : refused, or it may stand in part
    HELD --> QUEUED : a person sends it again
    HELD --> SAVED : the planner finds it written
    HELD --> [*] : dropped
    SAVED --> [*]
```

While it is `HELD`, `ending` says what to do:

- **`REFUSED`**: nothing of what was refused was written. An agent reads the board, corrects the change and sends it
  with a new `requestKey`; a person decides about their own.
- **`UNKNOWN`**: it may have been written, and the planner looks. Do not send it again.
- **`HELD`**: a person has to decide. Do not send it again.
- **None**: a part of it stands or may stand. Read the board first.

## What to know

- **`weaker`, `runtime` and `lacks` of a task are the words of Porelo's record.** An absent `weaker` reads as true, and an
  absent `runtime` or `lacks` as not known, never as protected. An agent of an analysis without a `task` has not started,
  and its absent members say nothing.
- **A plan never waits for its deputy.** `deputy.state` says whether it is switched on and runs, and `why` what it waits
  for. After a switch-off its task may stand for a while: the last of `ran` then has no `until`, and every write of it is
  refused, on the board too.
- **A change says what the person saw.** `seen` carries the version of each item it touches. If one has changed since,
  the answer is `ItemChanged`; read again and ask the person.
- **An id has the form its tracker gives it**, such as `web#12` or `NOMBA-123456`. Compare it as a whole and take
  nothing out of it: `sortKey` gives the order, `shortName` the short form to show, and `issue` of a placement the
  issue its group belongs to.
- **A task goes no further than the first reading state.** It names no closed state and none later in the workflow's
  order than the first state a work rule reads in, neither as the destination nor on the way, or the answer is
  `PersonOnly`. It does not matter where the item stands, so leave the state out of a change that moves nothing.
- **The person's assistant alone may do more**: it may reject an item and move one past a reading state. It never
  completes one, and it makes no new issue in a closed state. It ends with the task: another task of the same name has
  none of it. While Porelo's list of tasks cannot be read, the answer is `TasksUnreadable`; send the call again later.
- **The first closed state completes, each later one rejects**, whatever their names.
- **The lines of `ProjectFileLacks` can be copied as they are.** One may replace a line that stands, such as the list
  of tools; it names again what that line holds. The planner checks them at every start.
- **A length or a number of entries this contract bounds is only a technical limit.** The tracker may take less, and
  what it takes less is refused by its name.
- **A plan's assistant stays within what the person set.** Past it the answer is `BoundReached`, which names the bound:
  for a split the issues and minutes of the story, for sub-agents and the WIP limit the most allowed. A story without a
  bound takes no new issue. Any other write of a task that holds `plan` answers `OperationNotGranted`.
- **The call of a plan's assistant whose answer was lost may be sent again as it was.** It counts once. A split answers
  what became of the first, a changed input the first one's revision with the placements as they stand now.
- **An end set anew is at most 168 hours after now**, at a release, in a plan's inputs, a preview and a variant; a later
  one is `InvalidSettings`. An end a plan has already stays valid, also a later one.
- **After a restart Porelo may hold the unattended starts**, until the person lifts it. That is one of the holds of
  `STARTS_HELD`, of the kind `restart`; show it like the others.
- **A block of answers may leave questions out.** `answeredAlready` names those that were answered already; tell the
  person that the answer given before stands.
- **`needsYou` of the project's work holds issues and analyses in one list.** An entry with `analysis` names no issue;
  its `standing` says what is wanted. Count the entries, whatever they stand for.
- **`standing` of an analysis is worked out by the planner alone.** Show it, and never work it out from `state`,
  `waiting` and `questions`.
- **`movesTo` of an analysis names the state its acceptance moves the issues to**, or moved them to. Where it is absent,
  name no state; never work it out from the work rules or a run.
- **A Start may make an analysis instead of tasks.** `analysis` of the proposal says so and names its agents; the order
  takes the person's choices for each by name, and its answer names the analysis, with no task. Which working states do
  so is said by `result` of their work rules, `ANALYSIS` or `ESTIMATE`, never by a state's name.
- **An accept names in `undecided` the points it takes along**, exactly those the person said yes to. Where others are
  undecided by then it is refused: read the analysis and ask again.
- **`changed` of an analysis names what a person changed in an issue since it began**, and an accept would write over.
  Show each entry, and send the keys of those the person said yes to in `changed` of the accept; one that is not named
  refuses it.
- **`notAnalyzed` names the open issues no agent was given.** They get no plan and keep their state; show them before the
  start and before the accept.
- **Offer to end an analysis only where `endable` is true.** One of a story's run ends with the stop of its work, one of a
  plan's draft with the draft.
- **`tasksWanted` of an analysis's release is how many unused keys the stock is to hold**, those it holds already
  included, not how many to add.
- **An accept that is refused says why in `reasons`**, one for each issue the board refused or point that cannot be
  applied. While an analysis is being accepted, `accepting` says how far it is; it can be read but not answered.
- **Porelo may refuse an agent of an analysis**: `AnalysisStartRefused` holds Porelo's refusal in `refusal`. Show its
  words, or its name where there are none; the planner stops the agents that call had started. `PoreloUnreachable` says that Porelo did not
  answer at all.
- **A window opened anew finds the assistant that is starting** by `last` of `getAssistantStart`: its `key` is the
  `callerKey` of the start in Porelo's list.
- **A story without issues, or only with issues closed as not planned, is accepted through a
  pre-analysis**: `POST /assistant` with `story` and `seen` moves it into the state marked `preAnalysis` and starts the
  assistant for it. The story's own `preAnalysis` names that start.
- **A draft may lack its analysis**: the check `ANALYSIS_NOT_MADE` says why. The person's next read of the draft and its
  release try again; a task's read does not.
- **`BoardLoading` is no failure**: ask again after the seconds `Retry-After` names.
- **Errors are problem documents**, `application/problem+json`, unlike those of every other contract. A 401 may have an
  empty body.
- **A person's programs and tasks use two sockets.** On that of the tasks each call carries the task's signature, and
  only the calls marked for agents are served, without those `x-porelo-task` keeps from a task. Each says in
  `x-mcp-access` whether it reads or writes, and a call the task's grant does not cover answers `OperationNotGranted`.
- **An event stream has no last event.** Open it again when it ends or breaks.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/planner/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/planner.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/planner.yaml).
