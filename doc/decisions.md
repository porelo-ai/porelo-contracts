# Decisions

What holds and why, grouped by what it covers: one row per decision, and its full text below. An accepted risk says what
the exposure is, why it stays and what would change the answer.

| Covers | Decision | What holds |
|---|---|---|
| The source | [One source for every interface](#one-source-for-every-interface) | Every interface Porelo defines is written here, in TypeSpec, and nowhere else |
| The source | [What is generated is checked in](#what-is-generated-is-checked-in) | No build of a Porelo part needs a generator |
| The source | [OpenAPI in two versions](#openapi-in-two-versions) | 3.2 is the whole description, 3.1 is for the tools |
| The source | [Each contract has its own version](#each-contract-has-its-own-version) | A change its version does not carry fails the build |
| The wire | [HTTP/1.1 on an owner-only Unix socket](#http11-on-an-owner-only-unix-socket) | No port is opened, and the account is the boundary |
| The wire | [The HTTP library is our own](#the-http-library-is-our-own) | Its artifacts bring no third party's jar but JSpecify |
| The wire | [Calls, not resources](#calls-not-resources) | Every call but the planner's is `POST /<Contract>/<Method>`; `GET /openapi` answers the description |
| The wire | [Events in one direction](#events-in-one-direction) | A stream ends with `last` or `error`, or it is broken |
| The wire | [A transport and a filter are command lines](#a-transport-and-a-filter-are-command-lines) | They have no socket and no calls |
| The code | [A record checks the form, not the bounds](#a-record-checks-the-form-not-the-bounds) | The server holds a request to its bounds |
| The code | [An error's text leaves its parameters out](#an-errors-text-leaves-its-parameters-out) | It says the name and the status |
| The code | [A handler's late failure is logged with its message](#a-handlers-late-failure-is-logged-with-its-message) | Accepted risk |
| The licenses | [What others build on is Apache-2.0](#what-others-build-on-is-apache-20) | The rest is LGPL-3.0-or-later |

## One source for every interface

The daemon, the command line, the window, the adapters and the planner live in repositories of their own and speak to
one another. An interface written down on both sides drifts apart, and the difference shows only when both run together.
So each is written once, and both sides build against what is generated from it.

The source is TypeSpec, since OpenAPI and JSON Schema both come from it by its own emitters, and since it is short
enough to be read and reviewed as text. What it has no word for, such as the function a call belongs to, is written as
an extension whose name begins with `x-porelo-`.

An interface Porelo does not define stays with the repository that uses it.

## What is generated is checked in

The generators need Node, Dart and two Java programs from outside. If a consumer generated the code itself, each of them
would need all of these, and two could generate differently. So the generated files are committed with their source, and
the Build refuses a file that differs from a fresh generation.

**What this gives up:** a small change to a contract is a large change in files. The source is what a reviewer reads.

## OpenAPI in two versions

Only OpenAPI 3.2 can say what the events of a stream hold; in 3.1 a stream is plain text. The openapi-generator, though,
does not read 3.2. So both are generated from the same source.

**What would change the answer:** a generator that reads 3.2.

## Each contract has its own version

One number for everything would break every caller with each break of any contract. So each contract counts for itself,
and a caller compares only those it uses.

The number is not left to judgment: the Build compares each contract with its earlier versions and names the change that
asks for a higher one. What it has no rule for asks for a new major, so that an unforeseen change is looked at rather
than passed over. The rules are in [Changing a contract](changing-a-contract.md#which-number-rises).

## HTTP/1.1 on an owner-only Unix socket

Every language has a client for HTTP, and OpenAPI describes it. A Unix socket opens no port, so nothing on the network
reaches it, and the file system says who may connect: the socket's directory is the account's alone, and a server
refuses to start below a directory another account could change.

**The exposure:** every program of the same account can call what is served there. That is accepted, since such a
program can already read and change the account's files. A server that has to tell its callers apart, as the daemon does
on the socket of a task, gives the library a check that runs before a call is answered.

**What guards it on each system:**

| | Linux and macOS | Windows |
|---|---|---|
| The socket's directory | mode 0700, this account's | an access list with this account alone, made with the directory; one that is there already with another list is refused, since who opened it before keeps the rights it gave |
| The directories above | this account's or root's, not writable by others | nobody but this account, the system, the administrators and Windows' installer may delete, rename or take one over; no link on the way |
| The socket's file | mode 0700 | an access list with this account alone; this one decides, since Windows lets an account pass a closed directory whose path it knows |
| Who calls | the kernel names the account | Windows does not say, so both lists are read again at each connection |

Accounts are told apart on Windows by their identifier, never by name, and lists are read by Windows' own calls: Java's
reader leaves out an entry with a condition, and such an entry can let everybody in.

**What it cannot keep out:** root, and on Windows the system and the administrators. On a Mac an extended access list is
not seen through the mode; who calls is judged there all the same.

**What would change the answer:** a contract served over a network. It needs encryption and proof of who calls.

## The HTTP library is our own

The JDK's HTTP server and client do not take a Unix socket. A server framework would, but it brings many jars into every
program that uses a contract, and Porelo needs a small part of HTTP. So `porelo-contracts-http` holds that part and
nothing more. It carries a call's trace as the two headers of the W3C Trace Context, checked for their form alone, so
that a program can trace its calls with whatever it likes and the library brings no tracing system's jar.

**What this gives up:** faults in reading HTTP are ours to find. The library therefore refuses what is ambiguous, such
as a request with two lengths, instead of interpreting it, and puts a bound on everything it reads.

## Calls, not resources

Most of what Porelo offers is an action, such as starting a task or releasing a held message, and does not fit reading
and changing a resource. So a call has a name, a request and an answer, and an error has a name and parameters. A caller
goes by the error's name; its status only says what kind it is.

`Planner` is the exception: a board, its stories and its issues are resources, and its contract treats them so.

## Events in one direction

What goes on for longer, such as watching the tasks, answers as server-sent events. One direction is enough, since an
answer to an event is a call of its own.

A stream says when it ends: with `last` or with `error`. If the connection closes without either, the call is broken and
what it did is unknown, so that a lost connection is never taken for a finished task. The planner's event streams send
no last event; a caller opens them again.

## A transport and a filter are command lines

Porelo runs both for one piece of work at a time, and reads what they print. A program that runs once needs no socket
and no running server, and can be written in any language. So only their documents are written in TypeSpec; how they are
called is in [the transport](transport.md) and [the filter](filter.md).

None of their lists of words is closed: a word that is not known is passed over and refuses nothing, so that a newer
program works with an older Porelo.

## A record checks the form, not the bounds

What a record checks is in [Using the contracts](using.md#you-want-to-call-or-serve-a-contract-in-java). A bound such as
`maxLength` is left out on purpose: whether a value is allowed is for the server to decide and to answer with an error
of the contract; a second check in the client could only disagree with it.

## An error's text leaves its parameters out

The sender chooses an error's parameters, their names included, and a program often logs an exception's text. So the
text holds the name and the status alone, and whoever needs the parameters asks the exception for them.

## A handler's late failure is logged with its message

If a server's own code fails after its answer is sent, nobody is left to be told, so the HTTP library logs the failure
with its message.

**The exposure:** code that puts a secret into an exception's message would write it into the log. That is accepted,
since without the message the cause of such a failure would be lost, and a secret does not belong into a message anyway.

**What would change the answer:** a failure whose message holds something secret that the code throwing it cannot avoid.

## What others build on is Apache-2.0

An adapter or a client of somebody else has to build on these contracts, whatever license it has itself. What stands
under which license is in [Using the contracts](using.md#the-licenses).
