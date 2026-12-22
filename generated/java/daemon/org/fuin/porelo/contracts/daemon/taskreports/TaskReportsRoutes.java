package org.fuin.porelo.contracts.daemon.taskreports;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of TaskReports. */
public final class TaskReportsRoutes {

    private TaskReportsRoutes() {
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
            final TaskReportsServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                TaskReportsContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case DONE ->
                                    OperationRoutes.Binding.of(
                                            DoneRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.done(
                                                                    call.as(DoneRequest.class))));
                            case REPORT ->
                                    OperationRoutes.Binding.of(
                                            ReportRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.report(
                                                                    call.as(ReportRequest.class))));
                            case REPORTS ->
                                    OperationRoutes.Binding.of(
                                            ReportsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.reports(
                                                                    call.as(
                                                                            ReportsRequest
                                                                                    .class))));
                            case SHOWN ->
                                    OperationRoutes.Binding.of(
                                            ShownRequest::read,
                                            (call, answers) ->
                                                    server.shown(
                                                            call.as(ShownRequest.class), answers));
                            case SHOWN_CONTENT ->
                                    OperationRoutes.Binding.of(
                                            ShownContentRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.shownContent(
                                                                    call.as(
                                                                            ShownContentRequest
                                                                                    .class))));
                        });
    }
}
