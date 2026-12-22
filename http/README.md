# Porelo Contracts HTTP

This published library, `porelo-contracts-http`, is the server and the client the generated contracts run on: HTTP/1.1
on a Unix socket only its owner can reach. It is no general HTTP library, and it knows no contract.

- It must never depend on a module that holds a contract, nor on any library but `porelo-contracts-base` and JSpecify.
- `HttpServer` checks the socket's directory before it serves and gives each connection a thread; `HttpClient` gives
  each call a time limit.
- Why it is our own is in [the decisions](../doc/decisions.md#the-http-library-is-our-own).
