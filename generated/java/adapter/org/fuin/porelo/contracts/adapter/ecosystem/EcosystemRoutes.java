package org.fuin.porelo.contracts.adapter.ecosystem;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of Ecosystem. */
public final class EcosystemRoutes {

    private EcosystemRoutes() {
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
            final EcosystemServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                EcosystemContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case CONFIGURE ->
                                    OperationRoutes.Binding.of(
                                            ConfigureRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.configure(
                                                                    call.as(
                                                                            ConfigureRequest
                                                                                    .class))));
                            case DETECT ->
                                    OperationRoutes.Binding.of(
                                            DetectRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.detect(
                                                                    call.as(DetectRequest.class))));
                            case OFFERED_CREDENTIALS ->
                                    OperationRoutes.Binding.of(
                                            OfferedCredentialsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.offeredCredentials(
                                                                    call.as(
                                                                            OfferedCredentialsRequest
                                                                                    .class))));
                            case OFFERED_SECRET ->
                                    OperationRoutes.Binding.of(
                                            OfferedSecretRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.offeredSecret(
                                                                    call.as(
                                                                            OfferedSecretRequest
                                                                                    .class))));
                            case RESOLVE ->
                                    OperationRoutes.Binding.of(
                                            ResolveRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.resolve(
                                                                    call.as(
                                                                            ResolveRequest
                                                                                    .class))));
                        });
    }
}
