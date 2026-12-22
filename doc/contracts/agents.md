# Agents

The coding agents, model providers and build tools of this machine, for whoever picks what a task starts with.

**Served by** `porelod`. **Called by** [the daemon's clients](../contracts.md#what-the-daemon-serves).

For example, `POST /Agents/Models` with

```json
{"provider": "example"}
```

is answered with

```json
{
  "models": [
    {
      "id": "example-large",
      "label": "Example Large",
      "efforts": [
        "low",
        "high"
      ]
    }
  ],
  "from": "provider",
  "readAt": "2026-05-04T09:00:00Z"
}
```

## What it does

- **`Providers`** says which model providers there are and which could be used now, and **`Models`** what models one
  offers.
- **`AgentSignIns`** says which agents are signed in; **`AgentSignInStart`** and **`AgentSignInWait`** sign one in.
- **`Ecosystems`** lists the build tools Porelo knows here, and **`Installable`** which agents, transports and
  homeservers its package source offers.

## What to know

- **`from` says where the list of models comes from**: the provider, the agent itself, or `none`. With `none`, let the
  person type the model.
- **A provider is asked at most once a minute**, and its list is kept for an hour.
- **Nothing here carries a secret.** Which agents are installed is answered by `Agents` of
  [TaskControl](task-control.md).

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/agents/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/agents.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/agents.yaml).
