/// What the generated clients stand on: the transport a program gives them, and how an answer is read.
library;

import 'dart:async';
import 'dart:convert';
import 'dart:typed_data';

/// One call as the transport gets it.
final class WireRequest {
  const WireRequest({
    required this.method,
    required this.contract,
    required this.call,
    required this.target,
    required this.headers,
    required this.body,
    required this.streaming,
    required this.left,
  });

  /// The contract's name and the call's, so that no program cuts them out of a path.
  final String contract, call;

  /// GET, POST, PUT, PATCH or DELETE.
  final String method;

  /// The HTTP target: the path, each segment escaped, and the query.
  final String target;

  /// Accept, Content-Type when there is a body, and what the call itself sends; the transport adds Host, and the
  /// body's length.
  final Map<String, String> headers;

  /// Null when the call sends none, as a GET.
  final Uint8List? body;
  final bool streaming;

  /// Completes when the caller has left; the transport then ends the connection.
  final Future<void> left;

  /// The same request with the headers of the W3C Trace Context, for a [Transport] that opens a span for each call.
  /// [traceparent] has the form of the standard's version 00, no id of zeros; [tracestate] is 1 to 512 printable ASCII
  /// characters with no space at either end, or null for none. Any other value throws an [ArgumentError] without it.
  WireRequest traced(String traceparent, String? tracestate) {
    if (!_parent.hasMatch(traceparent)) throw ArgumentError('The traceparent is not in the standard\'s form');
    if (tracestate != null && !_state.hasMatch(tracestate)) {
      throw ArgumentError('The tracestate is no printable text of 1 to 512 characters');
    }
    // A state belongs to its own trace, so one of a trace given before goes.
    final traced = {...headers, 'traceparent': traceparent}..remove('tracestate');
    return WireRequest(
      method: method,
      contract: contract,
      call: call,
      target: target,
      headers: {...traced, 'tracestate': ?tracestate},
      body: body,
      streaming: streaming,
      left: left,
    );
  }

  static final _parent = RegExp(r'^00-(?!0{32})[0-9a-f]{32}-(?!0{16})[0-9a-f]{16}-[0-9a-f]{2}$');
  static final _state = RegExp(r'^[!-~](?:[ -~]{0,510}[!-~])?$');

  @override
  String toString() => 'WireRequest($contract/$call)';
}

/// An answer as it comes.
final class WireResponse {
  const WireResponse(this.status, this.headers, this.body);
  final int status;

  /// By name in lower case.
  final Map<String, String> headers;
  final Stream<List<int>> body;
}

/// Carries calls; the program implements it once. An error it throws reaches the caller unchanged.
/// It bounds every answer that is no event stream, in bytes, one to a stream call included.
abstract interface class Transport {
  Future<WireResponse> send(WireRequest request);
}

/// How a call answers: once, as a stream too when the caller asks for one, or as a stream alone.
enum Streams { once, asked, only }

/// One call as its contract lists it.
final class ContractCall {
  const ContractCall(this.name, this.target, {this.method = 'POST', this.streams = Streams.once});

  final String name, method;

  /// The path, a segment the caller fills in as `{name}`.
  final String target;
  final Streams streams;

  @override
  String toString() => 'ContractCall($name)';
}

/// One error as its contract lists it.
final class ListedError {
  const ListedError(this.name, this.status);
  final String name;
  final int status;

  @override
  String toString() => 'ListedError($name $status)';
}

/// An error a contract names, for a name this code does not know too.
class ContractError implements Exception {
  ContractError(this.name, this.status, Map<String, Object?> parameters) : parameters = Map.unmodifiable(parameters);
  final String name;
  final int status;
  final Map<String, Object?> parameters;

  @override
  String toString() => 'ContractError($name $status)';
}

/// A refusal of the planner; [name] is what follows `urn:porelo-planner:` in its type.
final class PlannerRefusal extends ContractError {
  PlannerRefusal(super.name, super.status, super.parameters, {required this.detail, this.retryAfter});

  /// The planner's words for the refusal, empty when it gave none.
  final String detail;

  /// The seconds to wait before asking again, from the answer's Retry-After; null when it named none.
  final int? retryAfter;

  @override
  String toString() => 'PlannerRefusal($name $status)';
}

/// Why an answer is no answer of the contract.
enum NoAnswer { brokenOff, notJson, notTheContract, notAnError, noEventStream, tooLarge }

/// An answer that is neither what the contract says nor a refusal nor an end.
final class BrokenAnswer implements Exception {
  const BrokenAnswer(this.why, {this.place, this.status});
  final NoAnswer why;

  /// The member at fault, never what was read.
  final String? place;

  /// The HTTP status, where the answer's status is no success and its body no error of the contract.
  final int? status;

  @override
  String toString() {
    final at = switch (place) {
      null || '' => '',
      final place => ' at $place',
    };
    return 'BrokenAnswer(${why.name}$at${status == null ? '' : ', HTTP $status'})';
  }
}

/// A member that was given, where leaving it out and null differ.
final class Given<T> {
  const Given(this.value);
  final T? value;

  @override
  String toString() => value == null ? 'Given(null)' : 'Given(...)';
}

/// An answer with the tag the caller may name at its next call.
final class Tagged<T> {
  const Tagged(this.tag, this.value);

  /// The answer's ETag, or null when it carried none.
  final String? tag;

  /// Null when the answer is still the one whose tag the caller named.
  final T? value;

  @override
  String toString() => value == null ? 'Tagged(unchanged)' : 'Tagged(...)';
}

/// Reads one value, or throws a [BrokenAnswer] that names its place.
typedef Reader<T> = T Function(Object? value, String place);

/// The members of one object while a model reads them.
final class Members {
  Members._(this._sent, this._place);

  static Members of(Object? document, [String place = '']) =>
      document is Map<String, Object?> ? Members._(document, place) : throw _wrong(place);

  final Map<String, Object?> _sent;
  final String _place;

  String _at(String name) => _place.isEmpty ? name : '$_place.$name';

  /// A member that is always there and never null.
  T required<T>(String name, Reader<T> read) => read(_sent[name], _at(name));

  /// A member that is always there and may be null.
  T? nullable<T>(String name, Reader<T> read) =>
      _sent.containsKey(name) ? optional(name, read) : throw _wrong(_at(name));

  /// A member that may be left out; null reads as left out.
  T? optional<T>(String name, Reader<T> read) => _sent[name] == null ? null : required(name, read);

  /// A member whose null differs from its being left out.
  Given<T>? given<T>(String name, Reader<T> read) => _sent.containsKey(name) ? Given(optional(name, read)) : null;

  /// A member that reads as left out when it cannot be read.
  T? readable<T>(String name, Reader<T> read) {
    try {
      return optional(name, read);
    } on BrokenAnswer {
      return null;
    }
  }

  static BrokenAnswer _wrong(String place) => BrokenAnswer(NoAnswer.notTheContract, place: place);

  static String text(Object? value, String place) => value is String ? value : throw _wrong(place);

  static bool flag(Object? value, String place) => value is bool ? value : throw _wrong(place);

  static double fraction(Object? value, String place) => value is num ? value.toDouble() : throw _wrong(place);

  /// A whole number, 90.0 as 90; one that no int holds is refused, not cut.
  static int whole(Object? value, String place) => switch (value) {
    final int whole => whole,
    final double number when number.abs() < 9223372036854775808.0 && number == number.truncateToDouble() =>
      number.toInt(),
    _ => throw _wrong(place),
  };

  static Object? any(Object? value, String place) => value;

  static Map<String, Object?> object(Object? value, String place) =>
      value is Map<String, Object?> ? Map.unmodifiable(value) : throw _wrong(place);

  static Reader<T?> orNull<T>(Reader<T> entry) =>
      (value, place) => value == null ? null : entry(value, place);

  static Reader<List<T>> listOf<T>(Reader<T> entry) =>
      (value, place) => value is List<Object?>
      ? List.unmodifiable([for (var i = 0; i < value.length; i++) entry(value[i], '$place[$i]')])
      : throw _wrong(place);

  /// A list without the entries that cannot be read.
  static Reader<List<T>> readableListOf<T>(Reader<T> entry) => (value, place) {
    if (value is! List<Object?>) throw _wrong(place);
    final entries = <T>[];
    for (final each in value) {
      try {
        entries.add(entry(each, place));
      } on BrokenAnswer {
        continue;
      }
    }
    return List.unmodifiable(entries);
  };

  /// A map; an entry at fault is named by the map's place, since its key is the sender's text.
  static Reader<Map<String, T>> mapOf<T>(Reader<T> entry) =>
      (value, place) => value is Map<String, Object?>
      ? Map.unmodifiable({for (final MapEntry(:key, :value) in value.entries) key: entry(value, place)})
      : throw _wrong(place);
}

/// The most bytes of one answer or one event, as the daemon bounds them.
const largestAnswer = 8 * 1024 * 1024;

/// Cuts an event stream into its events, counting raw bytes before anything is decoded.
final class _Events {
  _Events(this._largest, this._event);
  final int _largest;
  final void Function(String name, List<int> data) _event;
  final _line = BytesBuilder();
  final _data = BytesBuilder();
  String _name = 'message';
  int _size = 0;
  bool _hasData = false, _afterReturn = false;

  void add(List<int> bytes) {
    for (final byte in bytes) {
      if (_afterReturn && byte == 0x0A) {
        _afterReturn = false;
        continue;
      }
      _afterReturn = byte == 0x0D;
      if (byte == 0x0A || byte == 0x0D) {
        _ended(_line.takeBytes());
        continue;
      }
      if (++_size > _largest) throw const BrokenAnswer(NoAnswer.tooLarge);
      _line.addByte(byte);
    }
  }

  void _ended(Uint8List line) {
    if (line.isEmpty) {
      final name = _name, data = _data.takeBytes(), whole = _hasData;
      _name = 'message';
      _size = 0;
      _hasData = false;
      if (whole) _event(name, data);
      return;
    }
    final colon = line.indexOf(0x3A);
    if (colon == 0) {
      // A comment belongs to no event, so a stream kept alive by comments alone never reaches the bound.
      _size -= line.length;
      return;
    }
    final field = String.fromCharCodes(line, 0, colon < 0 ? line.length : colon);
    var from = colon < 0 ? line.length : colon + 1;
    if (from < line.length && line[from] == 0x20) from++;
    final value = Uint8List.sublistView(line, from);
    if (field == 'event') _name = String.fromCharCodes(value);
    if (field == 'data') {
      if (_hasData) _data.addByte(0x0A);
      _data.add(value);
      _hasData = true;
    }
  }
}

/// Makes the calls of the generated clients over a [Transport].
final class Caller {
  const Caller(this.transport);
  final Transport transport;

  /// A call answered once. Its time limit and its size are the transport's.
  Future<A> once<A>(String contract, String call, Map<String, Object?> request, Reader<A> read) async {
    final response = await transport.send(_request(contract, call, request, false, Completer()));
    final bytes = await _whole(response);
    if (response.status != 200) throw _refusal(response.status, bytes);
    return read(_json(bytes), '');
  }

  /// A call answered as a stream: each `more`, then the `last` answer, then the end. It has no time
  /// limit. Canceling the subscription leaves the call at once, also before anything has come.
  Stream<A> stream<A>(
    String contract,
    String call,
    Map<String, Object?> request,
    Reader<A> read, {
    int largestEvent = largestAnswer,
  }) {
    final left = Completer<void>();
    late final StreamController<A> out;
    StreamSubscription<List<int>>? body;
    var done = false;
    void end([Object? error, StackTrace? trace]) {
      if (done) return;
      done = true;
      if (!left.isCompleted) left.complete();
      body?.cancel().ignore();
      if (error != null) out.addError(error, trace);
      unawaited(out.close());
    }

    Future<void> start() async {
      try {
        final response = await transport.send(_request(contract, call, request, true, left));
        if (done) {
          response.body.listen(null, onError: (_) {}).cancel().ignore();
          return;
        }
        if (response.status != 200 || !_isOf(response, 'text/event-stream')) {
          final bytes = BytesBuilder(copy: false);
          body = response.body.listen(
            bytes.add,
            onError: end,
            onDone: () => end(
              response.status == 200
                  ? const BrokenAnswer(NoAnswer.noEventStream)
                  : _refusal(response.status, bytes.takeBytes()),
            ),
          );
          return;
        }
        final events = _Events(largestEvent, (name, data) {
          if (done) return;
          switch (name) {
            case 'more':
              out.add(read(_json(data), ''));
            case 'last':
              out.add(read(_json(data), ''));
              end();
            case 'error':
              end(_refusal(200, data));
            default:
              throw const BrokenAnswer(NoAnswer.notTheContract);
          }
        });
        body = response.body.listen(
          (bytes) {
            try {
              events.add(bytes);
            } on Object catch (error, trace) {
              end(error, trace);
            }
          },
          onError: end,
          onDone: () => end(const BrokenAnswer(NoAnswer.brokenOff)),
        );
        if (out.isPaused) body?.pause();
      } on Object catch (error, trace) {
        end(error, trace);
      }
    }

    out = StreamController<A>(
      onListen: () => unawaited(start()),
      onPause: () => body?.pause(),
      onResume: () => body?.resume(),
      onCancel: end,
    );
    return out.stream;
  }

  WireRequest _request(
    String contract,
    String call,
    Map<String, Object?> request,
    bool streaming,
    Completer<void> left,
  ) => WireRequest(
    method: 'POST',
    contract: contract,
    call: call,
    target: '/$contract/$call',
    headers: {'accept': streaming ? 'text/event-stream' : 'application/json', 'content-type': 'application/json'},
    body: utf8.encode(jsonEncode(request)),
    streaming: streaming,
    left: left.future,
  );

  static Object _refusal(int status, List<int> bytes) => switch (_jsonOrNull(bytes)) {
    {'error': final String name, 'parameters': final Map<String, Object?> parameters} when _errorName.hasMatch(name) =>
      ContractError(name, status, parameters),
    _ => BrokenAnswer(NoAnswer.notAnError, status: status),
  };
}

/// Makes the planner's calls over a [Transport]: its own methods, paths and refusals.
final class PlannerCaller {
  const PlannerCaller(this.transport, this.contract);
  final Transport transport;
  final String contract;

  /// The target of [segments], each escaped, and of [query] without what is null; a list is repeated.
  static String target(List<String> segments, [Map<String, Object?> query = const {}]) {
    for (final segment in segments) {
      // A server takes these as steps in the path, also escaped, so the call would reach another one.
      if (const {'', '.', '..'}.contains(segment)) throw ArgumentError('A name in a path is empty or dots alone');
    }
    final pairs = [
      for (final MapEntry(:key, :value) in query.entries)
        for (final each in value is List<Object?> ? value : [?value])
          '${Uri.encodeComponent(key)}=${Uri.encodeComponent('$each')}',
    ];
    final path = '/${segments.map(Uri.encodeComponent).join('/')}';
    return pairs.isEmpty ? path : '$path?${pairs.join('&')}';
  }

  /// A call that answers JSON; it sends [body] as JSON, or [file] as its bytes.
  Future<A> json<A>(
    String call,
    String method,
    String target,
    Reader<A> read, {
    Object? body,
    Uint8List? file,
  }) async => read(_json(await _success(await _send(call, method, target, body, file: file))), '');

  /// A call that answers nothing; it sends [body] as JSON, or [file] as its bytes.
  Future<void> nothing(String call, String method, String target, {Object? body, Uint8List? file}) async {
    final response = await _send(call, method, target, body, file: file);
    await _success(response);
    if (response.status != 204) throw const BrokenAnswer(NoAnswer.notTheContract);
  }

  /// A call that answers bytes.
  Future<Uint8List> bytes(String call, String method, String target) async =>
      _success(await _send(call, method, target, null, accept: 'application/octet-stream'));

  /// A call that answers a file: a success as it comes, its headers and its body for the caller to read.
  Future<WireResponse> file(String call, String method, String target) async {
    final response = await _send(call, method, target, null, accept: '*/*');
    if (!_isSuccess(response)) throw _refusal(response, await _whole(response));
    return response;
  }

  /// A call whose answer has a tag; [seen] is the tag of the answer the caller holds.
  Future<Tagged<A>> tagged<A>(String call, String method, String target, Reader<A> read, {String? seen}) async {
    final response = await _send(call, method, target, null, headers: {'if-none-match': ?seen});
    final tag = response.headers['etag'];
    if (response.status == 304 && seen != null) {
      await _whole(response);
      return Tagged(tag, null);
    }
    return Tagged(tag, read(_json(await _success(response)), ''));
  }

  Future<WireResponse> _send(
    String call,
    String method,
    String target,
    Object? body, {
    Uint8List? file,
    String accept = 'application/json',
    Map<String, String> headers = const {},
  }) => transport.send(
    WireRequest(
      method: method,
      contract: contract,
      call: call,
      target: target,
      headers: {
        'accept': '$accept, application/problem+json',
        if (file != null)
          'content-type': 'application/octet-stream'
        else if (body != null)
          'content-type': 'application/json',
        ...headers,
      },
      body: file ?? (body == null ? null : utf8.encode(jsonEncode(body))),
      streaming: false,
      left: Completer<void>().future,
    ),
  );

  static Future<Uint8List> _success(WireResponse response) async {
    final bytes = await _whole(response);
    if (_isSuccess(response)) return bytes;
    throw _refusal(response, bytes);
  }

  static bool _isSuccess(WireResponse response) => response.status >= 200 && response.status < 300;

  static const _type = 'urn:porelo-planner:';

  static Object _refusal(WireResponse response, List<int> bytes) {
    if (_isOf(response, 'application/problem+json')) {
      if (_jsonOrNull(bytes) case {'type': final String type} && final Map<String, Object?> problem
          when type.startsWith(_type) && _errorName.hasMatch(type.substring(_type.length))) {
        final wait = int.tryParse(response.headers['retry-after'] ?? '');
        return PlannerRefusal(
          type.substring(_type.length),
          response.status,
          switch (problem['parameters']) {
            final Map<String, Object?> parameters => parameters,
            _ => const {},
          },
          detail: switch (problem['detail']) {
            final String detail => detail,
            _ => '',
          },
          retryAfter: wait != null && wait >= 0 ? wait : null,
        );
      }
    }
    return BrokenAnswer(NoAnswer.notAnError, status: response.status);
  }
}

/// What names an error, so that no text of an answer stands where its name does.
final _errorName = RegExp(r'^[A-Za-z][A-Za-z0-9]{0,63}$');

bool _isOf(WireResponse response, String type) =>
    response.headers['content-type']?.split(';').first.trim().toLowerCase() == type;

Future<Uint8List> _whole(WireResponse response) async {
  final bytes = BytesBuilder(copy: false);
  await response.body.forEach(bytes.add);
  return bytes.takeBytes();
}

Object? _json(List<int> bytes) {
  try {
    return jsonDecode(utf8.decode(bytes));
  } on FormatException {
    // Its own words would carry the text that was read.
    throw const BrokenAnswer(NoAnswer.notJson);
  }
}

Object? _jsonOrNull(List<int> bytes) {
  try {
    return _json(bytes);
  } on BrokenAnswer {
    return null;
  }
}
