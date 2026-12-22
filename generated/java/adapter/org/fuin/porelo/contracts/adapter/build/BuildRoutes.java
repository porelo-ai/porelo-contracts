package org.fuin.porelo.contracts.adapter.build;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of Build. */
public final class BuildRoutes {

    private BuildRoutes() {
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
            final BuildServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                BuildContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case BUILD ->
                                    OperationRoutes.Binding.of(
                                            BuildRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.build(
                                                                    call.as(BuildRequest.class))));
                            case HEAD ->
                                    OperationRoutes.Binding.of(
                                            HeadRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.head(
                                                                    call.as(HeadRequest.class))));
                        });
    }
}
