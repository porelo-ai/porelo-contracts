package org.fuin.porelo.contracts.daemon.events;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of Events. */
public final class EventsRoutes {

    private EventsRoutes() {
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
            final EventsServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                EventsContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case EVENTS ->
                                    OperationRoutes.Binding.of(
                                            EventsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.events(
                                                                    call.as(EventsRequest.class))));
                            case VERIFY_EVENTS ->
                                    OperationRoutes.Binding.of(
                                            VerifyEventsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.verifyEvents(
                                                                    call.as(
                                                                            VerifyEventsRequest
                                                                                    .class))));
                        });
    }
}
