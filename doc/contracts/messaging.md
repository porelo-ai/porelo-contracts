# Messaging

The conversations between tasks and people, and the messages that wait for a person's decision.

**Served by** `porelod`. **Called by** [the daemon's clients](../contracts.md#what-the-daemon-serves).

For example, `POST /Messaging/Release` with

```json
{"task": "fix-login", "id": "m-17"}
```

is answered with

```json
{"outcome": "RELEASED", "message": "m-17.json", "id": "m-17", "detail": ""}
```

## What it does

- **`Held`** lists what waits, **`ReadHeld`** shows one message whole, and **`Release`** lets it go or refuses it.
- **`Talk`** streams what happens in every mailbox.
- **`Say`** writes to a peer as the person; **`Tell`** writes to the task itself.
- **`Peers`** says whom a task may address, and **`Moderate`** holds one of them back.
- **`RoomMembers`** and **`JoinMessages`** show who is in a conversation and let a person in.

## What to know

- **A message is released or refused, never changed.** A person may also release one the filter refused; it then goes
  out past the filter.
- **Why a message waits stands in `explanations`**: the filter's rule, its short sentence and its reason for each
  finding that has a sentence, or a single one of Porelo's. Show them as they stand, an equal sentence once. `cause`
  says by a word what holds the message.
- **`ReadHeld` shows what the filter caught, secrets included.** Never log its answer.
- **What `Say` writes goes through the filter** like any other message; what `Tell` writes never leaves the machine.
- **Start with `Held`, then follow `Talk`**: the stream does not repeat what was held before.
- **`JoinMessages` answers the login once** and keeps it nowhere. Show it, never log it.

Every call, member and error:
[the source](https://github.com/porelo-ai/porelo-contracts/blob/main/spec/messaging/main.tsp), generated as
[OpenAPI 3.2](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.2/messaging.yaml) and
[3.1](https://github.com/porelo-ai/porelo-contracts/blob/main/generated/openapi/3.1/messaging.yaml).
