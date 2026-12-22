package org.fuin.porelo.contracts.daemon.machine;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of Machine. */
public final class MachineRoutes {

    private MachineRoutes() {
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
            final MachineServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                MachineContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case ACCOUNT_SETTINGS ->
                                    OperationRoutes.Binding.of(
                                            AccountSettingsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.accountSettings(
                                                                    call.as(
                                                                            AccountSettingsRequest
                                                                                    .class))));
                            case CHECKOUT ->
                                    OperationRoutes.Binding.of(
                                            CheckoutRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.checkout(
                                                                    call.as(
                                                                            CheckoutRequest
                                                                                    .class))));
                            case DOCTOR ->
                                    OperationRoutes.Binding.of(
                                            DoctorRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.doctor(
                                                                    call.as(DoctorRequest.class))));
                            case FOLDER ->
                                    OperationRoutes.Binding.of(
                                            FolderRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.folder(
                                                                    call.as(FolderRequest.class))));
                            case INSTALLATION ->
                                    OperationRoutes.Binding.of(
                                            InstallationRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.installation(
                                                                    call.as(
                                                                            InstallationRequest
                                                                                    .class))));
                            case LIMITS ->
                                    OperationRoutes.Binding.of(
                                            LimitsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.limits(
                                                                    call.as(LimitsRequest.class))));
                            case MCP_METHODS ->
                                    OperationRoutes.Binding.of(
                                            McpMethodsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.mcpMethods(
                                                                    call.as(
                                                                            McpMethodsRequest
                                                                                    .class))));
                            case NODE ->
                                    OperationRoutes.Binding.of(
                                            NodeRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.node(
                                                                    call.as(NodeRequest.class))));
                            case PROCESS ->
                                    OperationRoutes.Binding.of(
                                            ProcessRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.process(
                                                                    call.as(
                                                                            ProcessRequest
                                                                                    .class))));
                            case TIGHTEN ->
                                    OperationRoutes.Binding.of(
                                            TightenRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.tighten(
                                                                    call.as(
                                                                            TightenRequest
                                                                                    .class))));
                        });
    }
}
