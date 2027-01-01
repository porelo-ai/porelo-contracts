import 'dart:convert';

import 'package:porelo_contracts_daemon/agents.dart' as agents;
import 'package:porelo_contracts_daemon/clearance.dart' as clearance;
import 'package:porelo_contracts_daemon/egress.dart' as egress;
import 'package:porelo_contracts_daemon/events.dart' as events;
import 'package:porelo_contracts_daemon/gate.dart' as gate;
import 'package:porelo_contracts_daemon/machine.dart' as machine;
import 'package:porelo_contracts_daemon/messaging.dart' as messaging;
import 'package:porelo_contracts_daemon/projects.dart' as projects;
import 'package:porelo_contracts_daemon/setup.dart' as setup;
import 'package:porelo_contracts_daemon/task_care.dart' as task_care;
import 'package:porelo_contracts_daemon/task_certificates.dart' as task_certificates;
import 'package:porelo_contracts_daemon/task_control.dart' as task_control;
import 'package:porelo_contracts_daemon/task_files.dart' as task_files;
import 'package:porelo_contracts_daemon/task_history.dart' as task_history;
import 'package:porelo_contracts_daemon/task_reports.dart' as task_reports;
import 'package:porelo_contracts_daemon/vault.dart' as vault;
import 'package:test/test.dart';

const contracts = {
  agents.AgentsContract.name: (agents.AgentsContract.calls, agents.AgentsContract.errors),
  clearance.ClearanceContract.name: (clearance.ClearanceContract.calls, clearance.ClearanceContract.errors),
  egress.EgressContract.name: (egress.EgressContract.calls, egress.EgressContract.errors),
  events.EventsContract.name: (events.EventsContract.calls, events.EventsContract.errors),
  gate.GateContract.name: (gate.GateContract.calls, gate.GateContract.errors),
  machine.MachineContract.name: (machine.MachineContract.calls, machine.MachineContract.errors),
  messaging.MessagingContract.name: (messaging.MessagingContract.calls, messaging.MessagingContract.errors),
  projects.ProjectsContract.name: (projects.ProjectsContract.calls, projects.ProjectsContract.errors),
  task_care.TaskCareContract.name: (task_care.TaskCareContract.calls, task_care.TaskCareContract.errors),
  task_certificates.TaskCertificatesContract.name: (
    task_certificates.TaskCertificatesContract.calls,
    task_certificates.TaskCertificatesContract.errors,
  ),
  task_control.TaskControlContract.name: (
    task_control.TaskControlContract.calls,
    task_control.TaskControlContract.errors,
  ),
  task_files.TaskFilesContract.name: (task_files.TaskFilesContract.calls, task_files.TaskFilesContract.errors),
  task_history.TaskHistoryContract.name: (
    task_history.TaskHistoryContract.calls,
    task_history.TaskHistoryContract.errors,
  ),
  task_reports.TaskReportsContract.name: (
    task_reports.TaskReportsContract.calls,
    task_reports.TaskReportsContract.errors,
  ),
  vault.VaultContract.name: (vault.VaultContract.calls, vault.VaultContract.errors),
};

void main() {
  test('every call stands under its contract\'s name, and no name is met twice in the daemon', () {
    final names = <String>{};
    for (final MapEntry(key: contract, value: (calls, _)) in contracts.entries) {
      for (final call in calls) {
        expect((call.method, call.target), ('POST', '/$contract/${call.name}'));
        // Another process serves Clearance, so its names are its own.
        if (contract != 'Clearance') expect(names.add(call.name), isTrue, reason: call.name);
      }
    }
  });

  test('an error several contracts name has one status', () {
    final statuses = <String, int>{};
    for (final (_, errors) in contracts.values) {
      for (final error in errors) {
        expect(statuses.putIfAbsent(error.name, () => error.status), error.status, reason: error.name);
      }
    }
  });

  test('a start that grants nothing is not one that names no grant', () {
    for (final start in const <Map<String, Object?>>[
      {'toolGrants': <Object?>[]},
      {},
      {
        'toolGrants': [
          {'service': 'docs'},
          {
            'service': 'planner',
            'tools': ['getStory'],
            'patterns': ['list.*'],
            'access': 'read',
            'resources': {
              'names': ['r'],
              'patterns': ['r.*'],
            },
            'prompts': {
              'names': ['p'],
            },
            'sampling': true,
          },
        ],
      },
    ]) {
      expect(task_control.StartRequest.fromJson(start).toJson(), start);
    }
    expect(task_control.StartRequest.fromJson(const <String, Object?>{}).toolGrants, isNull);
  });

  test('an operation keeps its name and access, and sampling has neither', () {
    for (final operation in const <Map<String, Object?>>[
      {'name': 'getStory', 'kind': 'tool', 'access': 'read'},
      {'kind': 'sampling'},
    ]) {
      expect(task_certificates.ToolOperation.fromJson(operation).toJson(), operation);
    }
  });

  test('the event log is asked for and read', () async {
    const event = {
      'at': '2026-10-28T03:00:00Z',
      'kind': 'k',
      'project': 'p',
      'task': 't',
      'detail': 'd',
      'hash': 'h',
      'previous': '',
    };
    final transport = _Transport(
      'application/json',
      jsonEncode({
        'events': [event],
      }),
    );
    final answer = await events.EventsClient(transport).events(const events.EventsRequest(since: 's'));
    expect(answer.events.single.toJson(), event);
    expect((transport.sent!.target, utf8.decode(transport.sent!.body!)), ('/Events/Events', '{"since":"s"}'));
  });

  test('a task names its helpers that ended, a word not known as it is, and absent stays absent', () {
    final silent = _silentTask();
    final ended = [
      {'name': 'gate', 'endedBy': 'helper_memory_limit'},
      {'name': 'other', 'endedBy': 'later'},
    ];
    final task = task_control.Task.fromJson({...silent, 'helpersEnded': ended});
    expect(
      [for (final each in task.helpersEnded!) (each.name, each.endedBy)],
      [('gate', 'helper_memory_limit'), ('other', 'later')],
    );
    expect(task.toJson()['helpersEnded'], ended);
    final without = task_control.Task.fromJson(silent);
    expect(without.helpersEnded, isNull);
    expect(without.toJson(), {...silent, 'weaker': true});
  });

  // Harm: a task of which nobody said that it is weaker is shown as one with Porelo's protection.
  test('a task and a push that do not say it count as weaker, and an incoming item says nothing', () {
    final silent = _silentTask();
    expect(task_control.Task.fromJson(silent).weaker, isTrue);
    expect(task_control.Task.fromJson({...silent, 'weaker': null}).weaker, isTrue);
    expect(task_control.Task.fromJson({...silent, 'weaker': false}).weaker, isFalse);
    final push = {'name': 'a', 'commit': 'c', 'subject': '', 'waiting': '', 'at': '', 'fetch': ''};
    expect(gate.PendingPush.fromJson(push).weaker, isTrue);
    expect(gate.PendingPush.fromJson({...push, 'weaker': false}).weaker, isFalse);
    final item = {
      'id': 'i',
      'task': 'a',
      'place': 'p',
      'direction': 'incoming',
      'destination': 'a',
      'operation': 'comment',
      'commit': 'c',
      'digest': 'd',
      'at': '',
      'run': 1,
    };
    expect(gate.HeldItem.fromJson(item).weaker, isNull);
  });

  // Harm: a task of which nothing is known is shown as one that lacks no protection.
  test('a task names its runtime and what it lacks, and lacking none differs from nothing known', () {
    final silent = _silentTask();
    final said = {
      ...silent,
      'runtime': 'later',
      'lacks': ['security_label', 'moat'],
    };
    final task = task_control.Task.fromJson(said);
    expect(task.runtime, 'later');
    expect(task.lacks, ['security_label', 'moat']);
    expect(task.toJson(), {...said, 'weaker': true});
    expect(task_control.Task.fromJson({...silent, 'runtime': 'gvisor', 'lacks': const <Object?>[]}).lacks, isEmpty);
    final before = task_control.Task.fromJson(silent);
    expect((before.runtime, before.lacks), (null, null));
    expect(before.toJson(), {...silent, 'weaker': true});
  });

  // Harm: a task without a view is shown as one whose view is closed, and offers to open it.
  test('a task says whether its view is open, and one without a view says nothing of it', () {
    final silent = _silentTask();
    for (final open in [true, false]) {
      final said = {
        ...silent,
        'view': {'open': open},
      };
      final task = task_control.Task.fromJson(said);
      expect(task.view!.open, open);
      expect(task.toJson(), {...said, 'weaker': true});
    }
    final without = task_control.Task.fromJson(silent);
    expect(without.view, isNull);
    expect(without.toJson(), {...silent, 'weaker': true});
  });

  // Harm: a client that makes a task anew loses its directory without a word.
  test('a task with a directory of the host, one without and one not known are told apart', () {
    final silent = _silentTask();
    for (final directory in const [
      {'path': '/srv/exchange', 'place': '/porelo/exchange', 'accepted': '2026-05-04T09:12:33Z'},
      {'path': ''},
    ]) {
      final said = {...silent, 'hostDirectory': directory};
      final task = task_control.Task.fromJson(said);
      expect(task.hostDirectory!.path, directory['path']);
      expect(task.toJson(), {...said, 'weaker': true});
    }
    expect(task_control.Task.fromJson(silent).hostDirectory, isNull);
    const start = {'hostDirectory': '/srv/exchange', 'hostDirectoryAccepted': true};
    expect(task_control.StartRequest.fromJson(start).toJson(), start);
    expect(task_control.StartRequest.functions['hostDirectory'], 'HostDirectory');
    expect(task_control.StartRequest.functions['hostDirectoryAccepted'], 'HostDirectory');
  });

  // Harm: a later part comes from another copy than the first, or a name not to be chosen is offered.
  test('a file is taken out in parts of one copy, chosen from a list', () {
    for (final part in const <Map<String, Object?>>[
      {'task': 'fix-1', 'path': '/workspace/a.pdf', 'accepted': true, 'offset': 0},
      {'task': 'fix-1', 'path': '/workspace/a.pdf', 'accepted': true, 'offset': 7, 'copy': 'c1'},
    ]) {
      expect(task_files.TakeOutRequest.fromJson(part).toJson(), part);
    }
    const answer = {'copy': 'c1', 'name': 'a.pdf', 'bytes': 0, 'sha256': 'e3b0', 'offset': 0, 'part': ''};
    expect(task_files.TakeOutAnswer.fromJson(answer).toJson(), answer);
    const list = {
      'path': '/workspace',
      'parent': '/',
      'home': '/workspace',
      'entries': [
        {'name': 'a.pdf', 'path': '/workspace/a.pdf', 'folder': false, 'link': false, 'readable': true, 'bytes': 7},
        {'name': 'x\uFFFDy', 'folder': true, 'link': true, 'readable': false},
      ],
      'next': 1000,
    };
    final read = task_files.FilesOfAnswer.fromJson(list);
    expect(read.entries.last.path, isNull);
    expect(read.toJson(), list);
  });

  // Harm: a refusal reaches the person without what was refused, or a call goes to another path.
  test('both calls for files of a task are sent as asked, and each refusal keeps its values', () async {
    const list = {'path': '/', 'home': '/workspace', 'entries': <Object?>[]};
    final listing = _Transport('application/json', jsonEncode(list));
    const wanted = {'task': 'fix-1', 'path': '/', 'hidden': true, 'from': 1000};
    final answer = await task_files.TaskFilesClient(listing).filesOf(task_files.FilesOfRequest.fromJson(wanted));
    expect(answer.toJson(), list);
    expect(jsonDecode(utf8.decode(listing.sent!.body!)), wanted);
    expect(task_files.FilesOfRequest.fromJson(const {'task': 'fix-1'}).toJson(), {'task': 'fix-1'});
    const part = {'task': 'fix-1', 'path': '/workspace/a', 'accepted': true, 'offset': 7, 'copy': 'c1'};
    for (final (name, status, parameters) in const [
      ('ReminderNotAccepted', 403, {'path': '/workspace/a'}),
      ('NoSuchPath', 404, {'task': 'fix-1', 'path': '/workspace/a'}),
      ('NotAPlainFile', 422, {'path': '/workspace/a', 'kind': 'PIPE'}),
      ('CopyGone', 409, {'copy': 'c1'}),
      ('FolderRefused', 403, {'path': '/workspace/a', 'reason': 'NO_ACCESS'}),
    ]) {
      final transport = _Transport(
        'application/json',
        jsonEncode({'error': name, 'parameters': parameters}),
        status: status,
      );
      await expectLater(
        task_files.TaskFilesClient(transport).takeOut(task_files.TakeOutRequest.fromJson(part)),
        throwsA(
          isA<events.ContractError>()
              .having((error) => (error.name, error.status), 'name and status', (name, status))
              .having((error) => error.parameters, 'parameters', parameters),
        ),
      );
      expect(jsonDecode(utf8.decode(transport.sent!.body!)), part);
      expect(task_files.TaskFilesContract.errors.map((error) => (error.name, error.status)), contains((name, status)));
    }
  });

  test('a stream of a task\'s calls is asked for as one, and its error is the contract\'s', () async {
    const body = 'event: error\ndata: {"error":"NoSuchTask","parameters":{}}\n\n';
    final transport = _Transport('text/event-stream', body);
    final watched = task_control.TaskControlClient(transport)
        .watchStream(task_control.WatchRequest.fromJson(const <String, Object?>{}));
    await expectLater(
      watched,
      emitsError(isA<events.ContractError>().having((error) => error.name, 'name', 'NoSuchTask')),
    );
    expect(transport.sent!.streaming, isTrue);
  });

  // Harm: what blocks the taking off is not shown, since a later script has a word for it this code does not know.
  test('an answer before taking off keeps a kind not known, and an account whose vault nobody could read', () {
    const before = {
      'v': 1,
      'blocks': [
        {'kind': 'later', 'account': 'anna'},
      ],
      'lost': <Object?>[],
      'goes': [
        {'kind': 'source'},
      ],
      'stays': [
        {'kind': 'package', 'name': 'podman', 'why': 'before'},
      ],
      'undo': ['ssh', 'later'],
    };
    final answer = setup.TakeOffAnswer.fromJson(before);
    expect((answer.blocks.single.kind, answer.blocks.single.account), ('later', 'anna'));
    expect(answer.toJson(), before);
    const found = {
      'v': 1,
      'system': {'id': 'debian', 'version': '13', 'name': 'Debian GNU/Linux 13', 'processor': 'x86_64'},
      'supported': true,
      'systemd': true,
      'accounts': [
        {'name': 'agents'},
      ],
    };
    final inspected = setup.InspectAnswer.fromJson(found);
    expect((inspected.accounts!.single.vault, inspected.porelo, inspected.memory), (null, null, null));
    expect(inspected.toJson(), found);
  });

  // Harm: a person who chose a guarded review is not told that the task there is online.
  test('a review of the other class is refused with the task and the class it keeps', () async {
    const kept = {'task': 'review-7', 'securityClass': 'online', 'detail': 'It keeps its class.'};
    final transport = _Transport(
      'application/json',
      jsonEncode({'error': 'ReviewKeepsClass', 'parameters': kept}),
      status: 409,
    );
    const request = task_control.StartReviewRequest(checkout: '/c', url: 'https://forge.example/pulls/7', online: false);
    await expectLater(
      task_control.TaskControlClient(transport).startReview(request),
      throwsA(
        isA<events.ContractError>()
            .having((error) => (error.name, error.status), 'name and status', ('ReviewKeepsClass', 409))
            .having((error) => error.parameters, 'parameters', kept),
      ),
    );
    expect(jsonDecode(utf8.decode(transport.sent!.body!)), containsPair('online', false));
  });
}

/// A task's row as a daemon answers it that says nothing beyond what every row says.
Map<String, Object?> _silentTask() {
  Map<String, Object?> members(String names, Object? value) => {for (final name in names.split(' ')) name: value};
  return <String, Object?>{
    ...members(
      'name project repository commit securityClass state agent provider model modelLabel modelFrom mode prompt '
          'branch forgeBranch certifiedUntil since activity lastWrote workspace waitingFor clearance label callerKey '
          'task short named display startAction startDetail phase screen screenWaitingFor lastMessage asked askedFrom '
          'session run buildReader buildProblem',
      '',
    ),
    ...members('running noAgent certified screenUnproven sessionContinued projectServices certificateMeantToEnd', false),
    ...members('helpers minutes inboxWaiting reports waiting handInLimit takeOutLimit', 0),
    ...members('landed files builds rights toolGrants readLanded sources', const <Object?>[]),
    ...members('credentials grants parameters', const <String, Object?>{}),
  };
}

final class _Transport implements events.Transport {
  _Transport(this.type, this.body, {this.status = 200});
  final String type, body;
  final int status;
  events.WireRequest? sent;

  @override
  Future<events.WireResponse> send(events.WireRequest request) async {
    sent = request;
    return events.WireResponse(status, {'content-type': type}, Stream.value(utf8.encode(body)));
  }
}
