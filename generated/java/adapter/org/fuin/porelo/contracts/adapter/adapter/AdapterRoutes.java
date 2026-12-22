package org.fuin.porelo.contracts.adapter.adapter;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of Adapter. */
public final class AdapterRoutes {

    private AdapterRoutes() {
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
            final AdapterServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                AdapterContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case DESCRIBE ->
                                    OperationRoutes.Binding.of(
                                            DescribeRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.describe(
                                                                    call.as(
                                                                            DescribeRequest
                                                                                    .class))));
                        });
    }
}
