# Porelo contracts: the wire

What the generated Dart clients stand on: the transport a program gives them, how an answer, an error and an event
stream are read, and how a member is read. The window and the planner's screen take it once, through
`porelo_contracts_daemon` and `porelo_contracts_planner`, so both share one `Transport` and one `Given`.

`lib/wire.dart` is written by hand; nothing in this package is generated. It opens no socket and depends on nothing but
Dart itself.
