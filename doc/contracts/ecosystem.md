# Ecosystem

What a build tool's project needs in a task: the tool versions it asks for, and the settings that let it reach its
repositories.

**Served by** porelo-ecosystems. **Called by** `porelod`.

For example, `POST /Ecosystem/Configure` with

```json
{"repositories": [{"name": "central", "url": "https://repo.example.org/maven2/"}]}
```

is answered with

```json
{"files": [{"path": ".m2/settings.xml", "content": "<settings>...</settings>", "ownerOnly": true}]}
```

## What it does

- **`Detect`** says what the adapter recognizes in a directory: the kind of project, its tools, and each finding with its
  file and line.
- **`Resolve`** looks up the exact versions of what was found, and answers the findings and the tools anew.
- **`Configure`** answers the settings files for the task.
- **`OfferedCredentials`** and **`OfferedSecret`** take over a credential the tool's own settings hold.

## What to know

- **The project's own code is never run.**
- **Only `Resolve` may look something up over the network**, and it is called when a project file is made, not at a
  start. In any call an adapter may also reach the telemetry's collector, and sends it telemetry alone.
- **A tool's `failure` says why it is not set up, or otherwise than asked.** Leave it empty for a remark: the person is
  warned of every failure before they say yes.
- **A finding of the part `VIEW` proposes a view of the task's virtual screen.** Its key is `browser`, its value `true` or
  `false`. Answer at most one, never an unknown one, and none where you recognize nothing to view. Of several adapters'
  answers `true` wins.
- **The adapter writes nothing itself**: it answers the files, and Porelo places them.
- **`OfferedSecret` answers a secret**, and only after the person said yes. Never log its answer.
- **`extension` belongs to the adapter alone**; Porelo passes it on unread.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/ecosystem/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/ecosystem.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/ecosystem.yaml).
