package org.fuin.porelo.contracts.daemon.projects;

import java.util.List;
import org.fuin.porelo.contracts.base.Contract;
import org.fuin.porelo.contracts.base.Function;

/** The contract Projects 1.1. */
public final class ProjectsContract {

    /** Name, version and functions. */
    public static final Contract CONTRACT =
            new Contract(
                    "projects",
                    "Projects",
                    1,
                    1,
                    List.of(
                            new Function(
                                    "Projects",
                                    true,
                                    0,
                                    List.of(
                                            "AddToDefault",
                                            "AllowSettings",
                                            "Backups",
                                            "CheckProjectFile",
                                            "Clear",
                                            "ConfirmFirstStart",
                                            "DefaultRepositories",
                                            "DeleteBackup",
                                            "DeployKey",
                                            "FirstStart",
                                            "ForgeRepositories",
                                            "ForgeRepositoriesPage",
                                            "ForgetSubtreeSource",
                                            "HostKeys",
                                            "KeepSubtreeSource",
                                            "LeaveDefault",
                                            "NamedDefaultRepositories",
                                            "ProjectFileSchema",
                                            "ProposeProject",
                                            "ProviderModels",
                                            "Prune",
                                            "PullSubtrees",
                                            "RemoveFromDefault",
                                            "RemoveProject",
                                            "RepositoryBranches",
                                            "RepositoryBranchesPage",
                                            "RestoreBackup",
                                            "Subtrees",
                                            "SyncUpstream",
                                            "TakeProject",
                                            "TakeProposal",
                                            "TrustHostKey",
                                            "WatchProjects"))));

    private ProjectsContract() {
        throw new UnsupportedOperationException("Utility class");
    }
}
