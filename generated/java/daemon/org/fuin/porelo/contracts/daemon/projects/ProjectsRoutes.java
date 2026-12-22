package org.fuin.porelo.contracts.daemon.projects;

import org.fuin.porelo.contracts.http.Allowed;
import org.fuin.porelo.contracts.http.Guard;
import org.fuin.porelo.contracts.http.OperationRoutes;

/** The routes of Projects. */
public final class ProjectsRoutes {

    private ProjectsRoutes() {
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
            final ProjectsServer server,
            final java.util.function.Function<Operation, Allowed> allowed,
            final Guard<Operation> guard) {
        return OperationRoutes.of(
                ProjectsContract.CONTRACT,
                Operation.class,
                allowed,
                guard,
                operation ->
                        switch (operation) {
                            case ADD_TO_DEFAULT ->
                                    OperationRoutes.Binding.of(
                                            AddToDefaultRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.addToDefault(
                                                                    call.as(
                                                                            AddToDefaultRequest
                                                                                    .class))));
                            case ALLOW_SETTINGS ->
                                    OperationRoutes.Binding.of(
                                            AllowSettingsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.allowSettings(
                                                                    call.as(
                                                                            AllowSettingsRequest
                                                                                    .class))));
                            case BACKUPS ->
                                    OperationRoutes.Binding.of(
                                            BackupsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.backups(
                                                                    call.as(
                                                                            BackupsRequest
                                                                                    .class))));
                            case CHECK_PROJECT_FILE ->
                                    OperationRoutes.Binding.of(
                                            CheckProjectFileRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.checkProjectFile(
                                                                    call.as(
                                                                            CheckProjectFileRequest
                                                                                    .class))));
                            case CLEAR ->
                                    OperationRoutes.Binding.of(
                                            ClearRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.clear(
                                                                    call.as(ClearRequest.class))));
                            case CONFIRM_FIRST_START ->
                                    OperationRoutes.Binding.of(
                                            ConfirmFirstStartRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.confirmFirstStart(
                                                                    call.as(
                                                                            ConfirmFirstStartRequest
                                                                                    .class))));
                            case DEFAULT_REPOSITORIES ->
                                    OperationRoutes.Binding.of(
                                            DefaultRepositoriesRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.defaultRepositories(
                                                                    call.as(
                                                                            DefaultRepositoriesRequest
                                                                                    .class))));
                            case DELETE_BACKUP ->
                                    OperationRoutes.Binding.of(
                                            DeleteBackupRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.deleteBackup(
                                                                    call.as(
                                                                            DeleteBackupRequest
                                                                                    .class))));
                            case DEPLOY_KEY ->
                                    OperationRoutes.Binding.of(
                                            DeployKeyRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.deployKey(
                                                                    call.as(
                                                                            DeployKeyRequest
                                                                                    .class))));
                            case FIRST_START ->
                                    OperationRoutes.Binding.of(
                                            FirstStartRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.firstStart(
                                                                    call.as(
                                                                            FirstStartRequest
                                                                                    .class))));
                            case FORGE_REPOSITORIES ->
                                    OperationRoutes.Binding.of(
                                            ForgeRepositoriesRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.forgeRepositories(
                                                                    call.as(
                                                                            ForgeRepositoriesRequest
                                                                                    .class))));
                            case FORGE_REPOSITORIES_PAGE ->
                                    OperationRoutes.Binding.of(
                                            ForgeRepositoriesPageRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.forgeRepositoriesPage(
                                                                    call.as(
                                                                            ForgeRepositoriesPageRequest
                                                                                    .class))));
                            case FORGET_SUBTREE_SOURCE ->
                                    OperationRoutes.Binding.of(
                                            ForgetSubtreeSourceRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.forgetSubtreeSource(
                                                                    call.as(
                                                                            ForgetSubtreeSourceRequest
                                                                                    .class))));
                            case HOST_KEYS ->
                                    OperationRoutes.Binding.of(
                                            HostKeysRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.hostKeys(
                                                                    call.as(
                                                                            HostKeysRequest
                                                                                    .class))));
                            case KEEP_SUBTREE_SOURCE ->
                                    OperationRoutes.Binding.of(
                                            KeepSubtreeSourceRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.keepSubtreeSource(
                                                                    call.as(
                                                                            KeepSubtreeSourceRequest
                                                                                    .class))));
                            case LEAVE_DEFAULT ->
                                    OperationRoutes.Binding.of(
                                            LeaveDefaultRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.leaveDefault(
                                                                    call.as(
                                                                            LeaveDefaultRequest
                                                                                    .class))));
                            case NAMED_DEFAULT_REPOSITORIES ->
                                    OperationRoutes.Binding.of(
                                            NamedDefaultRepositoriesRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.namedDefaultRepositories(
                                                                    call.as(
                                                                            NamedDefaultRepositoriesRequest
                                                                                    .class))));
                            case PROJECT_FILE_SCHEMA ->
                                    OperationRoutes.Binding.of(
                                            ProjectFileSchemaRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.projectFileSchema(
                                                                    call.as(
                                                                            ProjectFileSchemaRequest
                                                                                    .class))));
                            case PROPOSE_PROJECT ->
                                    OperationRoutes.Binding.of(
                                            ProposeProjectRequest::read,
                                            (call, answers) ->
                                                    server.proposeProject(
                                                            call.as(ProposeProjectRequest.class),
                                                            answers));
                            case PROVIDER_MODELS ->
                                    OperationRoutes.Binding.of(
                                            ProviderModelsRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.providerModels(
                                                                    call.as(
                                                                            ProviderModelsRequest
                                                                                    .class))));
                            case PRUNE ->
                                    OperationRoutes.Binding.of(
                                            PruneRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.prune(
                                                                    call.as(PruneRequest.class))));
                            case PULL_SUBTREES ->
                                    OperationRoutes.Binding.of(
                                            PullSubtreesRequest::read,
                                            (call, answers) ->
                                                    server.pullSubtrees(
                                                            call.as(PullSubtreesRequest.class),
                                                            answers));
                            case REMOVE_FROM_DEFAULT ->
                                    OperationRoutes.Binding.of(
                                            RemoveFromDefaultRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.removeFromDefault(
                                                                    call.as(
                                                                            RemoveFromDefaultRequest
                                                                                    .class))));
                            case REMOVE_PROJECT ->
                                    OperationRoutes.Binding.of(
                                            RemoveProjectRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.removeProject(
                                                                    call.as(
                                                                            RemoveProjectRequest
                                                                                    .class))));
                            case REPOSITORY_BRANCHES ->
                                    OperationRoutes.Binding.of(
                                            RepositoryBranchesRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.repositoryBranches(
                                                                    call.as(
                                                                            RepositoryBranchesRequest
                                                                                    .class))));
                            case REPOSITORY_BRANCHES_PAGE ->
                                    OperationRoutes.Binding.of(
                                            RepositoryBranchesPageRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.repositoryBranchesPage(
                                                                    call.as(
                                                                            RepositoryBranchesPageRequest
                                                                                    .class))));
                            case RESTORE_BACKUP ->
                                    OperationRoutes.Binding.of(
                                            RestoreBackupRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.restoreBackup(
                                                                    call.as(
                                                                            RestoreBackupRequest
                                                                                    .class))));
                            case SUBTREES ->
                                    OperationRoutes.Binding.of(
                                            SubtreesRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.subtrees(
                                                                    call.as(
                                                                            SubtreesRequest
                                                                                    .class))));
                            case SYNC_UPSTREAM ->
                                    OperationRoutes.Binding.of(
                                            SyncUpstreamRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.syncUpstream(
                                                                    call.as(
                                                                            SyncUpstreamRequest
                                                                                    .class))));
                            case TAKE_PROJECT ->
                                    OperationRoutes.Binding.of(
                                            TakeProjectRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.takeProject(
                                                                    call.as(
                                                                            TakeProjectRequest
                                                                                    .class))));
                            case TAKE_PROPOSAL ->
                                    OperationRoutes.Binding.of(
                                            TakeProposalRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.takeProposal(
                                                                    call.as(
                                                                            TakeProposalRequest
                                                                                    .class))));
                            case TRUST_HOST_KEY ->
                                    OperationRoutes.Binding.of(
                                            TrustHostKeyRequest::read,
                                            (call, answers) ->
                                                    answers.last(
                                                            server.trustHostKey(
                                                                    call.as(
                                                                            TrustHostKeyRequest
                                                                                    .class))));
                            case WATCH_PROJECTS ->
                                    OperationRoutes.Binding.of(
                                            WatchProjectsRequest::read,
                                            (call, answers) ->
                                                    server.watchProjects(
                                                            call.as(WatchProjectsRequest.class),
                                                            answers));
                        });
    }
}
