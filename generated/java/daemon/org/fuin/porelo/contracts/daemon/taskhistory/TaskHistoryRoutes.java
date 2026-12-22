package org.fuin.porelo.contracts.daemon.taskhistory;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of TaskHistory. */
public final class TaskHistoryRoutes {

    private TaskHistoryRoutes() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Makes the routes.
     *
     * @param server What serves the calls.
     * @param allowed Whom each call answers.
     * @param guard What stands around every call.
     * @return The routes, with no cut.
     */
    public static OperationRoutes<Operation> of(
            final TaskHistoryServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                TaskHistoryContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case LOG_ARCHIVE ->
                                    OperationRoutes.Binding.of(
                                            LogArchiveRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.logArchive(
                                                                    call.as(
                                                                            LogArchiveRequest
                                                                                    .class))));
                            case LOG_BEFORE ->
                                    OperationRoutes.Binding.of(
                                            LogBeforeRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.logBefore(
                                                                    call.as(
                                                                            LogBeforeRequest
                                                                                    .class))));
                            case LOGS ->
                                    OperationRoutes.Binding.of(
                                            LogsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.logs(
                                                                    call.as(LogsRequest.class))));
                            case RECORD_CALLS ->
                                    OperationRoutes.Binding.of(
                                            RecordCallsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.recordCalls(
                                                                    call.as(
                                                                            RecordCallsRequest
                                                                                    .class))));
                            case RECORDS ->
                                    OperationRoutes.Binding.of(
                                            RecordsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.records(
                                                                    call.as(
                                                                            RecordsRequest
                                                                                    .class))));
                            case SCREEN_BEFORE ->
                                    OperationRoutes.Binding.of(
                                            ScreenBeforeRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.screenBefore(
                                                                    call.as(
                                                                            ScreenBeforeRequest
                                                                                    .class))));
                            case USAGE ->
                                    OperationRoutes.Binding.of(
                                            UsageRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.usage(
                                                                    call.as(UsageRequest.class))));
                        });
    }
}
