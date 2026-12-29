# Agent

How a coding agent is put into a task, started, and read. An adapter with it makes its agent usable in Porelo.

**Served by** porelo-claude-code, porelo-pi, porelo-omp, porelo-codex, porelo-agy. **Called by** `porelod`.

For example, `POST /Agent/Headless` with

```json
{}
```

is answered with

```json
{"promptFlag": "--print", "modelFlag": "--model", "outputFormatFlags": ["--output-format", "json"]}
```

## What it does

- **`Definition`** describes the agent, and **`ImageLayer`** and **`ContainerSetup`** say what it needs in the task.
- **`BuildCommand`** gives the command that starts it, and **`Headless`** the flags of a run without a person.
- **`FormatLog`** and **`Format`** make its log readable; **`ToolEvents`** and **`Ended`** read from it what happened,
  and **`ReadUsage`** reads the usage from a provider's answer.
- **`Find`** and **`ExtractCredential`** find a sign-in the person already has.

## What to know

- **Only `definition` and `build-command` are mandatory.** Porelo does without what you leave out.
- **The adapter writes nothing itself**: it answers files and commands, and Porelo places and runs them.
- **`wakeCommand` hands your agent a line of Porelo's directly**, so nothing is typed into its console. Answer 0 only
  when the line was handed over; after any other exit Porelo tries it again later, so a line may come twice.
- **A tool event or a finding that cannot be read is left out alone**; the rest of the answer still counts.
- **`mcpServers` names the outside MCP servers the task reaches through Porelo**, each with the token the agent sends as
  `Authorization: Bearer <token>`.
- **`ExtractCredential` answers a secret, and `ContainerSetup` is given one.** Never log their requests and answers.

Every call, member and error: [the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/agent/main.tsp),
generated as [OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/agent.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/agent.yaml).
