package org.fuin.porelo.contracts.adapter.agent;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of Agent. */
public final class AgentRoutes {

    private AgentRoutes() {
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
            final AgentServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                AgentContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case BUILD_COMMAND ->
                                    OperationRoutes.Binding.of(
                                            BuildCommandRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.buildCommand(
                                                                    call.as(
                                                                            BuildCommandRequest
                                                                                    .class))));
                            case CONTAINER_SETUP ->
                                    OperationRoutes.Binding.of(
                                            ContainerSetupRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.containerSetup(
                                                                    call.as(
                                                                            ContainerSetupRequest
                                                                                    .class))));
                            case DEFINITION ->
                                    OperationRoutes.Binding.of(
                                            DefinitionRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.definition(
                                                                    call.as(
                                                                            DefinitionRequest
                                                                                    .class))));
                            case ENDED ->
                                    OperationRoutes.Binding.of(
                                            EndedRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.ended(
                                                                    call.as(EndedRequest.class))));
                            case EXTRACT_CREDENTIAL ->
                                    OperationRoutes.Binding.of(
                                            ExtractCredentialRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.extractCredential(
                                                                    call.as(
                                                                            ExtractCredentialRequest
                                                                                    .class))));
                            case FIND ->
                                    OperationRoutes.Binding.of(
                                            FindRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.find(
                                                                    call.as(FindRequest.class))));
                            case FORMAT ->
                                    OperationRoutes.Binding.of(
                                            FormatRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.format(
                                                                    call.as(FormatRequest.class))));
                            case FORMAT_LOG ->
                                    OperationRoutes.Binding.of(
                                            FormatLogRequest::read,
                                            (call, answers) ->
                                                    server.formatLog(
                                                            call.as(FormatLogRequest.class),
                                                            answers));
                            case HEADLESS ->
                                    OperationRoutes.Binding.of(
                                            HeadlessRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.headless(
                                                                    call.as(
                                                                            HeadlessRequest
                                                                                    .class))));
                            case IMAGE_LAYER ->
                                    OperationRoutes.Binding.of(
                                            ImageLayerRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.imageLayer(
                                                                    call.as(
                                                                            ImageLayerRequest
                                                                                    .class))));
                            case READ_USAGE ->
                                    OperationRoutes.Binding.of(
                                            ReadUsageRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.readUsage(
                                                                    call.as(
                                                                            ReadUsageRequest
                                                                                    .class))));
                            case TOOL_EVENTS ->
                                    OperationRoutes.Binding.of(
                                            ToolEventsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.toolEvents(
                                                                    call.as(
                                                                            ToolEventsRequest
                                                                                    .class))));
                        });
    }
}
