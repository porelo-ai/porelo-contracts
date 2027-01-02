import 'dart:convert';
import 'dart:typed_data';

import 'package:porelo_contracts_planner/planner.dart';
import 'package:test/test.dart';

void main() {
  test('every call has a method and a path of its own, and only the two event streams stream', () {
    final targets = {for (final call in PlannerContract.calls) '${call.method} ${call.target}'};
    expect(targets, hasLength(PlannerContract.calls.length));
    expect([
      for (final call in PlannerContract.calls)
        if (call.streams != Streams.once) call.name,
    ], unorderedEquals(['getEvents', 'getPlansEvents']));
  });

  test('a story is read by its id, its number sign escaped', () async {
    final transport = _Transport(200, '{}');
    await expectLater(PlannerClient(transport).getStory('porelo', 'porelo#12'), throwsA(isA<BrokenAnswer>()));
    final sent = transport.sent!;
    expect((sent.method, sent.target, sent.call), ('GET', '/projects/porelo/stories/porelo%2312', 'getStory'));
    expect((sent.body, sent.headers['content-type']), (null, null));
  });

  test('a page of stories names its filters in the query', () async {
    final transport = _Transport(200, '{"revision":"r1","stories":[],"next":null}');
    await PlannerClient(transport).listStories('porelo', limit: 5, state: ['In work', 'Backlog']);
    expect(transport.sent!.target, '/projects/porelo/stories?limit=5&state=In%20work&state=Backlog');
  });

  test('the list of projects is read as rows, and as unchanged by its tag', () async {
    final fresh = _Transport(200, '[{"name":"porelo","state":"newState"}]', headers: {'etag': '"a"'});
    final answer = await PlannerClient(fresh).getProjects();
    expect((answer.tag, answer.value!.single.name, answer.value!.single.state), ('"a"', 'porelo', 'newState'));
    final held = await PlannerClient(_Transport(304, '')).getProjects(ifNoneMatch: '"a"');
    expect(held.value, isNull);
  });

  test('a save is dropped without a body, and its refusal carries the planner\'s words', () async {
    final dropped = _Transport(204, '');
    await PlannerClient(dropped).dropSave('porelo', 's1');
    expect((dropped.sent!.method, dropped.sent!.body), ('DELETE', null));
    const refusal =
        '{"type":"urn:porelo-planner:NoSuchProject","title":"t","status":404,"detail":"No such project.",'
        '"parameters":{"project":"x"}}';
    expect(
      PlannerClient(_Transport(404, refusal, type: 'application/problem+json')).dropSave('x', 's1'),
      throwsA(
        isA<PlannerRefusal>()
            .having((error) => error.name, 'name', 'NoSuchProject')
            .having((error) => error.detail, 'detail', 'No such project.'),
      ),
    );
  });

  test('work is stopped without a request where the caller gives none', () async {
    final transport = _Transport(200, '{}');
    await expectLater(PlannerClient(transport).stopStoryWork('p', 's', null), throwsA(isA<BrokenAnswer>()));
    expect((transport.sent!.body, transport.sent!.headers['content-type']), (null, null));
  });

  test('a story is made in either of its two forms, each sent as its own', () async {
    final forms = <CreateStoryRequest>[StoryRequest.fromJson(_idea), StoryFromIssuesRequest.fromJson(_fromIssues)];
    for (final (at, form) in forms.indexed) {
      final transport = _Transport(201, '{}');
      await expectLater(PlannerClient(transport).createStory('p', form), throwsA(isA<BrokenAnswer>()));
      expect(jsonDecode(utf8.decode(transport.sent!.body!)), [_idea, _fromIssues][at]);
    }
  });

  test('an issue says what a deputy did: nothing, an answer, a report by measure or by a rule', () {
    const answered = {
      'answer': 'LEAVE',
      'plan': 'p1',
      'at': '2026-05-04T09:41:10Z',
      'reason': 'r',
      'askedFor': 'FAILED',
    };
    const measured = {
      'finding': 'STALLED',
      'plan': 'p1',
      'measured': 61,
      'bound': 60,
      'reason': 'r',
      'outcome': 'STOPPED',
    };
    const byRule = {
      'finding': 'RULE_BROKEN',
      'plan': 'p1',
      'rule': 'tests',
      'reason': 'r',
      'outcome': 'PERSON_ASKED',
    };
    for (final more in const <Map<String, Object?>>[
      {},
      {'answered': answered},
      {'reported': measured},
      {'reported': byRule},
    ]) {
      final work = {
        'issue': 'web#1',
        'atWork': false,
        'needsYou': true,
        'readingStopped': false,
        'noRunHere': false,
        'attention': 'STOPPED_ON_REPORT',
        ...more,
      };
      expect(IssueWork.fromJson(work).toJson(), work);
    }
  });

  test('a plan tells no deputy from one not started and one that acted', () {
    const acted = {
      'state': 'OFF',
      'switches': [
        {'at': '2026-05-04T08:59:00Z', 'on': true},
        {'at': '2026-05-04T10:31:00Z', 'on': false},
      ],
      'ran': [
        {'since': '2026-05-04T09:00:00Z', 'until': '2026-05-04T10:00:00Z'},
        {'since': '2026-05-04T10:10:00Z'},
      ],
      'acts': [
        {'at': '2026-05-04T09:30:00Z', 'issue': 'web#1', 'answer': 'RETRY_START'},
        {'at': '2026-05-04T10:30:00Z', 'issue': 'web#2', 'finding': 'STALLED', 'outcome': 'STOPPED'},
      ],
    };
    for (final deputy in <Map<String, Object?>?>[
      null,
      {'state': 'OFF', 'switches': <Object?>[], 'ran': <Object?>[], 'acts': <Object?>[]},
      {
        'state': 'NOT_RUNNING',
        'why': 'w',
        'switches': [
          {'at': '2026-05-04T08:59:00Z', 'on': true},
        ],
        'ran': <Object?>[],
        'acts': <Object?>[],
      },
      acted,
    ]) {
      final plan = {
        'id': 'p1',
        'state': 'RUNNING',
        'revision': 3,
        'bounds': {'end': '2026-05-04T20:00:00Z', 'tokens': 5},
        'held': <Object?>[],
        'stories': <Object?>[],
        'calibration': {'factor': 1.0, 'source': 'NONE', 'stories': 0, 'plans': 0},
        if (deputy != null) 'agents': ['Web', 'Planner'],
        if (deputy != null) 'deputy': deputy,
      };
      expect(Plan.fromJson(plan).toJson(), plan);
    }
  });

  test('a deputy is switched at its plan, a release says whether it is on, and the events say so', () async {
    final transport = _Transport(200, '{}');
    await expectLater(
      PlannerClient(transport).switchDeputy('porelo', 'p1', const PlanDeputyRequest(on: false)),
      throwsA(isA<BrokenAnswer>()),
    );
    final sent = transport.sent!;
    expect((sent.method, sent.target), ('PUT', '/projects/porelo/plans/p1/deputy'));
    expect(jsonDecode(utf8.decode(sent.body!)), {'on': false});
    const release = {
      'seen': {'revision': 3},
      'end': '2026-05-04T20:00:00Z',
      'tokens': 5000000,
      'deputy': true,
    };
    expect(PlanReleaseRequest.fromJson(release).toJson(), release);
    const counts = {
      'firstTasks': 2,
      'heldBack': 1,
      'laterTasks': 4,
      'deputyStarts': 2,
      'assistantStarts': 1,
      'byPerson': <Object?>[],
    };
    expect(PlanDraftRelease.fromJson(counts).toJson(), counts);
    for (final kind in ['DEPUTY_SWITCHED_ON', 'DEPUTY_SWITCHED_OFF']) {
      final event = {
        'revision': 4,
        'at': '2026-05-04T08:59:00Z',
        'kind': kind,
        'maker': {'kind': 'PERSON'},
        'reason': {'code': kind, 'text': 't'},
        'subject': 'p1',
        'change': <String, Object?>{},
      };
      expect(PlanEvent.fromJson(event).toJson(), event);
    }
  });

  test('the done work of a plan is read and written as sent', () {
    for (final more in <Map<String, Object?>>[
      {},
      {'shortName': 'web#1', 'title': 't', 'size': 'S', 'link': 'https://forge.example/1', 'repository': 'web'},
    ]) {
      final done = {
        'group': 'web#9:web#1',
        'issue': 'web#1',
        'lane': 'Web',
        'start': '2026-05-04T09:00:00Z',
        'end': '2026-05-04T09:30:00Z',
        ...more,
      };
      expect(PlanDone.fromJson(done).toJson(), done);
    }
  });

  test('a file is sent as its bytes, and its name and version in the query', () async {
    final transport = _Transport(
      200,
      jsonEncode({
        'revision': 'r2',
        'versions': {'web#12': _version},
        'attachment': {
          'id': 'a1',
          'name': 'a b.png',
          'url': 'https://files.example.org/a1',
          'image': true,
          'contentType': 'image/png',
          'size': null,
          'place': 'ATTACHMENTS',
        },
      }),
    );
    final file = Uint8List.fromList([0, 255, 123, 10]);
    final saved = await PlannerClient(transport).attachFile('p', 'web#12', file, name: 'a b.png', version: _version);
    final sent = transport.sent!;
    expect((sent.method, sent.call), ('POST', 'attachFile'));
    expect(sent.target, '/projects/p/items/web%2312/attachments?name=a%20b.png&version=$_version');
    expect(sent.body, [0, 255, 123, 10]);
    expect(sent.headers['content-type'], 'application/octet-stream');
    expect((saved.attachment.name, saved.attachment.place), ('a b.png', 'ATTACHMENTS'));
  });

  test('a file answered comes with its headers, and a refusal of one as every other', () async {
    final transport = _Transport(200, 'bytes', type: 'image/png', headers: {'content-location': 'https://a.example/1'});
    final answer = await PlannerClient(transport).fetchAttachment('p', 'web#12', 'a1');
    expect(transport.sent!.target, '/projects/p/items/web%2312/attachments/a1');
    expect(transport.sent!.headers['accept'], '*/*, application/problem+json');
    expect((answer.headers['content-type'], answer.headers['content-location']), ('image/png', 'https://a.example/1'));
    expect(utf8.decode(await answer.body.expand((each) => each).toList()), 'bytes');

    const refusal =
        '{"type":"urn:porelo-planner:AttachmentTypeRefused","title":"t","status":415,"detail":"Not taken.",'
        '"parameters":{"contentType":"application/zip","allowed":["image/png"]}}';
    PlannerClient refusing(int status) => PlannerClient(_Transport(status, refusal, type: 'application/problem+json'));
    final refused = throwsA(
      isA<PlannerRefusal>()
          .having((error) => error.name, 'name', 'AttachmentTypeRefused')
          .having((error) => error.parameters['allowed'], 'allowed', ['image/png']),
    );
    await expectLater(refusing(415).attachFile('p', 'web#12', Uint8List(1), name: 'a.zip', version: _version), refused);
    await expectLater(refusing(415).fetchAttachment('p', 'web#12', 'a1'), refused);
  });

  test('an issue\'s text request keeps a plan left out apart from one cleared', () {
    final cleared = IssueTextRequest.fromJson(_text({'plan': null}));
    expect(cleared.plan, isNotNull);
    expect(cleared.toJson(), containsPair('plan', null));
    expect(IssueTextRequest.fromJson(_text({})).toJson(), isNot(contains('plan')));
  });

  // Harm: the window shows a limit nobody set, or reads a plan of before as one with nothing in force.
  test('a plan tells its inputs in force and what is used of a bound, and one of before tells none', () {
    const bounds = {'end': '2026-05-04T20:00:00Z', 'tokens': 5};
    const before = {
      'id': 'p1',
      'state': 'RUNNING',
      'revision': 3,
      'bounds': bounds,
      'held': <Object?>[],
      'stories': <Object?>[],
      'calibration': {'factor': 1, 'source': 'NONE', 'stories': 0, 'plans': 0},
    };
    const used = {
      'web#9': {'issues': 1, 'minutes': 40},
    };
    const inputs = {
      'subAgents': {'web': 1},
      'remainingEstimates': {
        'web#1': {'minutes': 30, 'at': '2026-05-04T10:00:00Z'},
      },
      'blockers': {
        'web#1': ['web#2'],
      },
    };
    final told = Plan.fromJson({
      ...before,
      'bounds': {...bounds, 'storyUsed': used},
      'inputs': inputs,
    });
    expect(told.inputs!.wip, isNull);
    expect(told.inputs!.subAgents, {'web': 1});
    expect(told.toJson()['inputs'], inputs);
    expect(told.bounds.toJson()['storyUsed'], used);
    expect(Plan.fromJson(before).inputs, isNull);
    expect(Plan.fromJson(before).bounds.storyUsed, isNull);
  });

  // Harm: a need of one kind is taken for the other, or the whole answer is refused.
  test('one list holds the need of an issue and that of an analysis', () {
    const json = {
      'runs': <Object?>[],
      'needsYou': [
        {'issue': 'web#1', 'story': 'shop#1', 'reason': 'FAILED', 'since': 's'},
        {
          'analysis': {
            'analysis': 'a1',
            'stories': ['shop#2'],
            'standing': 'READY',
          },
          'since': 's',
        },
      ],
    };
    final reply = ProjectWorkReply.fromJson(json);
    final [issue, analysis] = reply.needsYou;
    expect((issue.issue, issue.analysis), ('web#1', null));
    expect((analysis.issue, analysis.analysis!.standing), (null, 'READY'));
    expect(reply.toJson(), json);
  });

  // Harm: a choice of the person or a state of the planner is lost on its way.
  test('an analysis is carried from its proposal to its acceptance, and left out where there is none', () {
    void kept(Map<String, Object?> form, Map<String, Object?> more, Map<String, Object?> Function(Object?) through) {
      final written = through({...form, ...more});
      final without = through(form);
      expect(without, form);
      for (final MapEntry(:key, :value) in more.entries) {
        expect(written[key], value, reason: key);
        expect(without.containsKey(key), isFalse, reason: key);
      }
    }

    kept(
      {
        'modes': ['ATTENDED'],
        'repositories': <Object?>[],
        'coordinator': 'START',
        'comment': '',
        'readingRounds': 2,
        'issueReadingRounds': <Object?>[],
        'revision': 'r1',
        'manual': <Object?>[],
        'held': <Object?>[],
        'noModel': <Object?>[],
        'releaseRepositories': <Object?>[],
        'wholeProject': true,
      },
      {
        'analysis': {
          'agents': [
            {
              'name': 'web',
              'kind': 'LANE',
              'repositories': ['web'],
              'wholeProject': false,
              'agent': 'a',
              'model': 'm',
              'effort': 'high',
              'offered': [
                {'agent': 'a', 'model': 'm'},
              ],
            },
          ],
          'hours': 2,
          'tokensPerIssue': 40000000,
        },
      },
      (json) => StoryWorkProposal.fromJson(json).toJson(),
    );
    kept(
      {'project': 'shop', 'story': 'shop#1', 'to': 'In analysis', 'mode': 'ATTENDED', 'seen': <String, Object?>{}},
      {
        'analysis': {
          'agents': [
            {'name': 'web', 'agent': 'a', 'model': 'm'},
            {'name': 'api', 'agent': 'a', 'model': 'm', 'effort': 'high'},
          ],
          'hours': 3,
          'tokensPerIssue': 5,
        },
      },
      (json) => StoryWorkRequest.fromJson(json).toJson(),
    );
    kept(
      {'revision': 'r1', 'tasks': <Object?>[], 'starts': <Object?>[]},
      {'analysis': 'a1'},
      (json) => StoryWorkOrder.fromJson(json).toJson(),
    );
    const accept = {
      'undecided': ['web/p1', 'web/p2'],
    };
    expect(AnalysisAcceptRequest.fromJson(accept).toJson(), accept);
    kept(accept, {
      'changed': ['k1'],
    }, (json) => AnalysisAcceptRequest.fromJson(json).toJson());
    expect(() => AnalysisAcceptRequest.fromJson(const <String, Object?>{}), throwsA(anything));
    kept(
      {
        'state': 'In analysis',
        'from': ['Backlog'],
        'done': 'Analyzed',
        'then': null,
        'blocked': null,
        'per': 'story',
        'modes': <Object?>[],
        'order': '',
        'models': <String, Object?>{},
      },
      {'result': 'ANALYSIS'},
      (json) => WorkRule.fromJson(json).toJson(),
    );
    kept(
      {'name': 'shop', 'state': 'open'},
      {
        'analyses': [
          {
            'analysis': 'a1',
            'stories': ['shop#1'],
            'standing': 'RUNNING',
            'tasks': [
              {'machine': 'm', 'project': 'shop', 'name': 't'},
            ],
            'plan': 'p1',
          },
        ],
      },
      (json) => ProjectRow.fromJson(json).toJson(),
    );
    kept(
      {
        'analysis': 'a1',
        'stories': ['shop#1'],
        'chat': 'analysis-a1',
        'revision': 1,
        'state': 'RUNNING',
        'bound': 1,
        'usage': 0,
        'release': {
          'stock': 'planner/analysis/a1',
          'tasksWanted': 1,
          'releaseRepositories': <Object?>[],
          'wholeProject': true,
          'until': '2026-05-04T20:00:00Z',
        },
        for (final list in ['agents', 'points', 'questions', 'between', 'changes', 'waiting']) list: <Object?>[],
        'endable': false,
        'changed': [
          {'key': 'k1', 'issue': 'web#1', 'part': 'ESTIMATE', 'now': '45', 'writes': '60'},
          {'key': 'k2', 'issue': 'web#1', 'part': 'PLAN'},
        ],
        'notAnalyzed': ['shop#9'],
      },
      {
        'standing': 'RUNNING',
        'accepting': {
          'steps': [
            {'step': 'CHECK'},
            {'step': 'SAVE', 'points': 12, 'issues': 7, 'newIssues': 2},
            {'step': 'MOVE', 'issues': 7, 'to': 'Analyzed'},
            {'step': 'STOP'},
          ],
          'at': 'SAVE',
        },
        'movesTo': 'Analyzed',
      },
      (json) => Analysis.fromJson(json).toJson(),
    );
  });
}

const _version = 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa';

const _story = {'title': 't', 'gain': 'g', 'test': 'w', 'priority': 'High'};

const _idea = {
  'idea': {
    'story': _story,
    'issues': [
      {'repository': 'porelo', 'title': 't', 'mustBeTrue': 'm', 'worker': 'AGENT'},
    ],
  },
  'seen': <String, Object?>{},
};

const _fromIssues = {
  'story': _story,
  'existing': ['porelo#1'],
  'seen': {'porelo#1': 'v'},
};

Map<String, Object?> _text(Map<String, Object?> more) => {'seen': <String, Object?>{}, ...more};

final class _Transport implements Transport {
  _Transport(this.status, this.body, {this.type = 'application/json', this.headers = const {}});
  final int status;
  final String body, type;
  final Map<String, String> headers;
  WireRequest? sent;

  @override
  Future<WireResponse> send(WireRequest request) async {
    sent = request;
    return WireResponse(status, {'content-type': type, ...headers}, Stream.value(utf8.encode(body)));
  }
}
