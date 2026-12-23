package org.fuin.porelo.contracts.adapter.directory;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of Directory. */
public final class DirectoryRoutes {

    private DirectoryRoutes() {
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
            final DirectoryServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                DirectoryContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case HOST_KEYS ->
                                    OperationRoutes.Binding.of(
                                            HostKeysRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.hostKeys(
                                                                    call.as(
                                                                            HostKeysRequest
                                                                                    .class))));
                            case INSTALLATION ->
                                    OperationRoutes.Binding.of(
                                            InstallationRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.installation(
                                                                    call.as(
                                                                            InstallationRequest
                                                                                    .class))));
                            case KEYS ->
                                    OperationRoutes.Binding.of(
                                            KeysRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.keys(
                                                                    call.as(KeysRequest.class))));
                            case MEMBERSHIP ->
                                    OperationRoutes.Binding.of(
                                            MembershipRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.membership(
                                                                    call.as(
                                                                            MembershipRequest
                                                                                    .class))));
                            case PROFILE ->
                                    OperationRoutes.Binding.of(
                                            ProfileRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.profile(
                                                                    call.as(
                                                                            ProfileRequest
                                                                                    .class))));
                            case REACH ->
                                    OperationRoutes.Binding.of(
                                            ReachRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.reach(
                                                                    call.as(ReachRequest.class))));
                            case REACHABLE ->
                                    OperationRoutes.Binding.of(
                                            ReachableRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.reachable(
                                                                    call.as(
                                                                            ReachableRequest
                                                                                    .class))));
                            case REPOSITORIES ->
                                    OperationRoutes.Binding.of(
                                            RepositoriesRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.repositories(
                                                                    call.as(
                                                                            RepositoriesRequest
                                                                                    .class))));
                            case REVISION ->
                                    OperationRoutes.Binding.of(
                                            RevisionRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.revision(
                                                                    call.as(
                                                                            RevisionRequest
                                                                                    .class))));
                        });
    }
}
