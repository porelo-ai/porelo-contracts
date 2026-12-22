import 'dart:async';
import 'dart:convert';

import 'package:porelo_contracts_wire/wire.dart';

/// Answers every call by [answer] and keeps what was sent.
final class FakeTransport implements Transport {
  FakeTransport(this.answer);

  FakeTransport.text(
    int status,
    String body, {
    String type = 'application/json',
    Map<String, String> headers = const {},
  }) : answer = ((_) async =>
           WireResponse(status, {'content-type': type, ...headers}, Stream.value(utf8.encode(body))));

  final Future<WireResponse> Function(WireRequest request) answer;
  final sent = <WireRequest>[];

  @override
  Future<WireResponse> send(WireRequest request) {
    sent.add(request);
    return answer(request);
  }
}
