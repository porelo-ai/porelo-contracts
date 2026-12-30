# TaskCertificates

The certificates that prove which task wrote something, for a person who issues them and for a service that has to know
its caller.

**Served by** `porelod`. **Called by** [the daemon's clients](../contracts.md#what-the-daemon-serves).

For example, `POST /TaskCertificates/VerifySignature` with

```json
{
  "service": "planner",
  "project": "shop",
  "operation": "getStory",
  "access": "read",
  "bytes": "<the signed request, base64>",
  "signature": "<the SSH signature, base64>"
}
```

is answered with

```json
{"principal": "task:shop:fix-login", "project": "shop", "task": "fix-login"}
```

## What it does

- **`Certify`** answers a start that waits for its certificate.
- **`KeyStock`**, **`CertifyStock`**, **`StockLeft`** and **`EndStock`** keep certified keys ready, for tasks that start
  while nobody is there.
- **`SignFor`** signs a task's request to a service, and **`VerifySignature`** tells that service whose task it was
  and refuses an operation the task was not granted.
- **`ToolsGranted`** says which of a service's operations the task may call now, for listing them.

## What to know

- **Porelo does not issue a certificate itself**: it makes the key, and the person's own program certifies it.
- **Who certifies depends on the project.** The keys an organization names for its project certify its tasks; in a project
  of no organization, on the person's own machine, the key of the person's own identity card does.
    - A project an organization names is always the organization's, also when it names no key for it.
    - Without a card, or with one that has ended, is not signed as it must be or whose key is revoked, nobody certifies,
      and `certifiers` is empty.
- **`SignFor` works only on a task's own socket**, and only for a service the project file names as signed.
- **A service names the operation at each `VerifySignature`**, or the kind `sampling`, which has no name, or the kind
  `none` for a request that is no operation. A request with none of them is refused. Only this answer counts, never the list of `ToolsGranted`.
- **A daemon older than 1.2 judges no operation.** Ask `Info` before you rely on it.
- **A stock belongs to one project and one purpose**, a text you choose; Porelo reads nothing from it.
- **Certify each key of `KeyStock` with an end no later than its own `until`**, whatever end you asked for: a key kept
  from an earlier call keeps that call's end, and `CertifyStock` refuses a certificate that ends later, with all others
  of the call.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/task-certificates/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/task-certificates.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/task-certificates.yaml).
