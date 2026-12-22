package org.fuin.porelo.contracts.adapter.admin;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of Admin. */
public final class AdminRoutes {

    private AdminRoutes() {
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
            final AdminServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                AdminContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case ADD_DEPLOY_KEY ->
                                    OperationRoutes.Binding.of(
                                            AddDeployKeyRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.addDeployKey(
                                                                    call.as(
                                                                            AddDeployKeyRequest
                                                                                    .class))));
                            case CREATE_REPOSITORY ->
                                    OperationRoutes.Binding.of(
                                            CreateRepositoryRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.createRepository(
                                                                    call.as(
                                                                            CreateRepositoryRequest
                                                                                    .class))));
                            case DEPLOY_KEYS ->
                                    OperationRoutes.Binding.of(
                                            DeployKeysRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.deployKeys(
                                                                    call.as(
                                                                            DeployKeysRequest
                                                                                    .class))));
                            case REMOVE_DEPLOY_KEY ->
                                    OperationRoutes.Binding.of(
                                            RemoveDeployKeyRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.removeDeployKey(
                                                                    call.as(
                                                                            RemoveDeployKeyRequest
                                                                                    .class))));
                        });
    }
}
