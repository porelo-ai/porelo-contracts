# Porelo Contracts HTTP

This published library, `porelo-contracts-http`, is the server and the client the generated contracts run on: HTTP/1.1
on a Unix socket only its owner can reach. It is no general HTTP library, and it knows no contract.

- It must never depend on a module that holds a contract, nor on any library but `porelo-contracts-base` and JSpecify.
- `HttpServer` checks the socket's directory before it serves and gives each connection a thread; `HttpClient` gives
  each call a time limit.
- It serves on Linux, macOS and Windows and refuses every other system. What keeps others out on each is in
  [the decisions](../doc/decisions.md#http11-on-an-owner-only-unix-socket).
- A program that serves on Windows allows native access: `--enable-native-access=ALL-UNNAMED` for the JVM and for
  `native-image`. The library brings what a native image has to know of the calls.
- `HttpClient.upload` and `download` pass a file through as a stream, one small piece in memory at a time; a transfer
  gets a client of its own, since one client runs one call at a time.
- On Windows a server's answer to an upload it has not read to its end is lost when it then closes the connection: the
  caller sees the connection end instead of the reason. `HttpServer` itself reads a request it refuses to its end there.
- On Windows `HttpServer` waits on a connection by a selector, never in a read that blocks: such a read of a Unix socket
  is now and then never told that the other side closed. A program that reads or writes the channel of a connection
  itself finds it non-blocking there.
- A call can carry a trace: a `ClientTracer` given to `HttpClient.of` gives it for each call of a contract, and
  `Call.trace()` hands it to the handler. The library knows the two headers of the W3C Trace Context and no tracing
  system.
- Why it is our own is in [the decisions](../doc/decisions.md#the-http-library-is-our-own).
