# How a contract is written here

One folder per contract, `spec/<contract>/main.tsp`, in lower case with hyphens (`task-control`), with one namespace
`Porelo.<Contract>` and one `@service`. Models two contracts share stand in `spec/common/`.

- **A call**: `@post @route("/<Contract>/<Method>") op <Method>(@body request: <Method>Request): <Method>Answer | <errors>`.
  The operationId is the method's bare name. A request and an answer are always models of their own, also when they
  have no member. The planner alone keeps its own paths, methods and errors.
- **Which function it belongs to**: `@extension("x-porelo-function", "<name>")`; `@extension("x-porelo-since", <minor>)`
  when a later minor added it. The contract itself carries `@extension("x-porelo-contract", #{ service: "<name in a
  describe>", contract: "<Contract>", functions: #[#{ name: "...", mandatory: true, since: 0 }] })`.
- **A stream**: `@extension("x-porelo-stream", "asked")` when the caller may ask for it, `"only"` when the call answers
  nothing else; the answer is then `<Method>Answer | SSEStream<<Method>Events>` with
  `@events union <Method>Events { more: <Method>Answer, last: <Method>Answer }`.
- **An error**: `@error model <Name> { @statusCode _: <status>; error: "<Name>"; parameters: { ... } }` with
  `@extension("x-porelo-kind", "<kind>")`: refused 403, unknown 404, conflict 409, invalid 422, failed 500,
  not-supported 501, unavailable 503. A contract's errors are one union that every call answers.
- **Members**: `name?: T` is left out when it has no value; `name: T | null` is always there and may be null;
  `name?: T | null` tells the two apart and is `Given` in Java and Dart, but for one with
  `@extension("x-porelo-null", "left-out")`, whose reader takes null as left out. A whole number is `int64`, a fraction
  `float64`, a time a `string`, a free object `Record<unknown>`, a map `Record<T>`. The order is the order on the wire.
- **A list of words**: closed, it is an `enum` named for what it is, never an inline union; a member that is always one
  word may hold it as a literal, which Java and Dart read as text. In an answer of the daemon's
  parts and of the planner it is a `string` with `@extension("x-porelo-words", #["a", "b"])`, since a reader passes over
  a word it does not know. A model a request holds too keeps the enum, and says so.
- **What a reader leaves out when it cannot read it**: `@extension("x-porelo-unreadable", "leave-out")`.
- **What a task is not offered**: `@extension("x-porelo-task", "false <reason>")` on the member.
- **For MCP**, on every call of the daemon: `@extension("x-mcp", true)` or `"false <reason>"`.
- **Words**: every comment of today's contract becomes the `/** */` of what it describes, unshortened. A sentence about
  varlink itself is left out or written for HTTP.
- **Names** stay as on the wire, reserved words too, escaped with backticks where TypeSpec needs it.
