package org.fuin.porelo.contracts.daemon.clearance;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of Clearance. */
public final class ClearanceRoutes {

    private ClearanceRoutes() {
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
            final ClearanceServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                ClearanceContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case REPORT ->
                                    OperationRoutes.Binding.of(
                                            ReportRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.report(
                                                                    call.as(ReportRequest.class))));
                            case SUBSCRIBE ->
                                    OperationRoutes.Binding.of(
                                            SubscribeRequest::read,
                                            (call, answers) ->
                                                    server.subscribe(
                                                            call.as(SubscribeRequest.class),
                                                            answers));
                            case VERDICT ->
                                    OperationRoutes.Binding.of(
                                            VerdictRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.verdict(
                                                                    call.as(
                                                                            VerdictRequest
                                                                                    .class))));
                        });
    }
}
