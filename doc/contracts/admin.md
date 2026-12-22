# Admin

What Porelo sets up at a forge beyond a review: a repository, and the keys that may reach it.

**Served by** porelo-adapters. **Called by** `porelod`, the command line, the gate, the planner.

For example, `POST /Admin/AddDeployKey` with

```json
{
  "api": "https://git.example.org/",
  "token": "<token>",
  "repository": "https://git.example.org/shop/web",
  "title": "porelo",
  "key": "ssh-ed25519 <base64>",
  "readOnly": true
}
```

is answered with

```json
{"id": "31", "added": true}
```

## What it does

- **`CreateRepository`** makes an empty repository in an organization.
- **`DeployKeys`**, **`AddDeployKey`** and **`RemoveDeployKey`** keep the deploy keys of one.

## What to know

- **Asking twice does no harm**: a repository or a key already there is answered as it is, and a key already gone is
  done.
- **`WriteOutcomeUnknown` means it may have happened.** Read before you write again.
- **Every function is optional.**

Every call, member and error: [the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/admin/main.tsp),
generated as [OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/admin.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/admin.yaml).
