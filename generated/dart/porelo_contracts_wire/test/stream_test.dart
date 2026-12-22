import 'dart:async';
import 'dart:convert';

import 'package:porelo_contracts_wire/wire.dart';
import 'package:test/test.dart';

import 'fake_transport.dart';

const events = {'content-type': 'text/event-stream; charset=utf-8'};

/// The answers are read as the number in `n`.
int read(Object? document, String place) => Members.of(document, place).required('n', Members.whole);

Stream<int> follow(Transport transport, {int? bound}) => bound == null
    ? Caller(transport).stream('Sample', 'Follow', const {}, read)
    : Caller(transport).stream('Sample', 'Follow', const {}, read, largestEvent: bound);

Stream<int> over(List<List<int>> chunks, {int? bound}) =>
    follow(FakeTransport((_) async => WireResponse(200, events, Stream.fromIterable(chunks))), bound: bound);

Matcher broken(NoAnswer why) => isA<BrokenAnswer>().having((error) => error.why, 'why', why);

void main() {
  group('an event stream', () {
    const text = 'event: more\ndata: {"n":\ndata: 1}\n\n: kept alive\n\nevent:last\ndata:{"n":2,"ä":"€"}\n\n';

    for (final (name, end) in const [('LF', '\n'), ('CRLF', '\r\n'), ('CR', '\r')]) {
      test('reads the same however it is cut, its lines ended by $name', () async {
        final bytes = utf8.encode(text.replaceAll('\n', end));
        for (var cut = 0; cut <= bytes.length; cut++) {
          final chunks = [bytes.sublist(0, cut), bytes.sublist(cut)];
          expect(await over(chunks).toList(), [1, 2], reason: 'cut at $cut');
        }
        expect(
          await over([
            for (final byte in bytes) [byte],
          ]).toList(),
          [1, 2],
        );
      });
    }

    test('joins the data lines of an event by a line end', () {
      // Joined without one, the two lines would read as the number 12.
      expect(over([utf8.encode('event: last\ndata: {"n":1\ndata: 2}\n\n')]), emitsError(broken(NoAnswer.notJson)));
    });

    test('passes over comments, and over fields it does not know', () async {
      final answers = over([utf8.encode(': a\nid: 7\nretry: 5\nevent: last\n: b\ndata: {"n":3}\n\n')]);
      expect(await answers.toList(), [3]);
    });

    test('is not ended by comments that together pass the bound of one event', () async {
      final alive = [for (var i = 0; i < 50; i++) utf8.encode(': kept alive\n')];
      final answers = over([...alive, utf8.encode('event: last\ndata: {"n":3}\n\n')], bound: 40);
      expect(await answers.toList(), [3]);
    });

    test('ends at a line over the bound, though the line never ends', () async {
      final body = StreamController<List<int>>();
      addTearDown(body.close);
      final answers = follow(FakeTransport((_) async => WireResponse(200, events, body.stream)), bound: 100);
      final told = expectLater(answers, emitsInOrder([emitsError(broken(NoAnswer.tooLarge)), emitsDone]));
      body.add(utf8.encode('data: ${'x' * 200}'));
      await told;
      expect(body.hasListener, isFalse);
    });

    test('bounds each event, not the stream', () async {
      final more = utf8.encode('event: more\ndata: {"n":1}\n\n');
      final answers = over([
        for (var i = 0; i < 20; i++) more,
        utf8.encode('event: last\ndata: {"n":2}\n\n'),
      ], bound: 40);
      expect(await answers.length, 21);
    });

    test('that ends without last is broken off, after what came', () {
      expect(
        over([utf8.encode('event: more\ndata: {"n":1}\n\n')]),
        emitsInOrder([1, emitsError(broken(NoAnswer.brokenOff)), emitsDone]),
      );
    });

    test('gives an error after the first event as the contract names it', () {
      const error = '{"error":"NoSuchTask","parameters":{"task":"t1"}}';
      expect(
        over([utf8.encode('event: more\ndata: {"n":1}\n\nevent: error\ndata: $error\n\n')]),
        emitsInOrder([
          1,
          emitsError(
            isA<ContractError>().having((error) => error.name, 'name', 'NoSuchTask').having(
              (error) => error.parameters,
              'parameters',
              {'task': 't1'},
            ),
          ),
          emitsDone,
        ]),
      );
    });

    test('with an event the contract does not know is none of its answers', () {
      expect(
        over([utf8.encode('event: other\ndata: {"n":1}\n\n')]),
        emitsInOrder([emitsError(broken(NoAnswer.notTheContract)), emitsDone]),
      );
    });

    test('with an event that is no JSON says so without its text', () {
      expect(
        over([utf8.encode('event: more\ndata: secret-words\n\n')]),
        emitsError(isA<BrokenAnswer>().having((error) => '$error', 'words', isNot(contains('secret')))),
      );
    });

    test('hands on nothing after last', () async {
      final both = utf8.encode('event: last\ndata: {"n":1}\n\nevent: more\ndata: {"n":2}\n\n');
      expect(await over([both]).toList(), [1]);
    });
  });

  group('leaving a stream', () {
    test('while nothing comes ends the connection', () async {
      final body = StreamController<List<int>>();
      final transport = FakeTransport((_) async => WireResponse(200, events, body.stream));
      final reading = follow(transport).listen((_) => fail('nothing came'));
      await pumpEventQueue();
      expect(body.hasListener, isTrue);
      await reading.cancel();
      expect(body.hasListener, isFalse);
      await transport.sent.single.left.timeout(const Duration(seconds: 1));
    });

    test('while the transport still waits tells it, and drops the answer that comes after', () async {
      final answer = Completer<WireResponse>();
      final transport = FakeTransport((_) => answer.future);
      final reading = follow(transport).listen((_) => fail('nothing came'), onError: (Object _) => fail('no error'));
      await pumpEventQueue();
      await reading.cancel();
      await transport.sent.single.left.timeout(const Duration(seconds: 1));
      var ended = false;
      final body = StreamController<List<int>>(onCancel: () => ended = true);
      answer.complete(WireResponse(200, events, body.stream));
      await pumpEventQueue();
      expect(ended, isTrue);
    });

    test('while the transport still waits lets its late failure pass unseen', () async {
      final answer = Completer<WireResponse>();
      final reading = follow(FakeTransport((_) => answer.future)).listen(null, onError: (Object _) => fail('no error'));
      await pumpEventQueue();
      await reading.cancel();
      answer.completeError(StateError('late'));
      await pumpEventQueue();
    });
  });

  group('a call for a stream', () {
    test('answered 200 without an event stream is broken', () {
      expect(
        follow(FakeTransport.text(200, '{"n":1}')),
        emitsInOrder([emitsError(broken(NoAnswer.noEventStream)), emitsDone]),
      );
    });

    test('refused before its first event throws the contract\'s error', () {
      final transport = FakeTransport.text(404, '{"error":"NoSuchTask","parameters":{}}');
      expect(
        follow(transport),
        emitsInOrder([emitsError(isA<ContractError>().having((error) => error.status, 'status', 404)), emitsDone]),
      );
    });

    test('whose transport fails, before or in the stream, throws that error unchanged', () async {
      final failure = StateError('unreachable');
      expect(follow(FakeTransport((_) => Future.error(failure))), emitsInOrder([emitsError(same(failure)), emitsDone]));
      final body = Stream<List<int>>.error(failure);
      expect(
        follow(FakeTransport((_) async => WireResponse(200, events, body))),
        emitsInOrder([emitsError(same(failure)), emitsDone]),
      );
    });

    test('asks for an event stream', () async {
      final transport = FakeTransport.text(200, '{}');
      await expectLater(follow(transport), emitsError(anything));
      expect(transport.sent.single.headers['accept'], 'text/event-stream');
      expect(transport.sent.single.streaming, isTrue);
    });
  });
}
