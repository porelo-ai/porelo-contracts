package org.fuin.porelo.contracts.daemon.agents;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of Agents. */
public final class AgentsRoutes {

    private AgentsRoutes() {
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
            final AgentsServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                AgentsContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case AGENT_SIGN_IN_START ->
                                    OperationRoutes.Binding.of(
                                            AgentSignInStartRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.agentSignInStart(
                                                                    call.as(
                                                                            AgentSignInStartRequest
                                                                                    .class))));
                            case AGENT_SIGN_IN_WAIT ->
                                    OperationRoutes.Binding.of(
                                            AgentSignInWaitRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.agentSignInWait(
                                                                    call.as(
                                                                            AgentSignInWaitRequest
                                                                                    .class))));
                            case AGENT_SIGN_INS ->
                                    OperationRoutes.Binding.of(
                                            AgentSignInsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.agentSignIns(
                                                                    call.as(
                                                                            AgentSignInsRequest
                                                                                    .class))));
                            case ECOSYSTEMS ->
                                    OperationRoutes.Binding.of(
                                            EcosystemsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.ecosystems(
                                                                    call.as(
                                                                            EcosystemsRequest
                                                                                    .class))));
                            case INSTALLABLE ->
                                    OperationRoutes.Binding.of(
                                            InstallableRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.installable(
                                                                    call.as(
                                                                            InstallableRequest
                                                                                    .class))));
                            case MODELS ->
                                    OperationRoutes.Binding.of(
                                            ModelsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.models(
                                                                    call.as(ModelsRequest.class))));
                            case PROVIDERS ->
                                    OperationRoutes.Binding.of(
                                            ProvidersRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.providers(
                                                                    call.as(
                                                                            ProvidersRequest
                                                                                    .class))));
                        });
    }
}
