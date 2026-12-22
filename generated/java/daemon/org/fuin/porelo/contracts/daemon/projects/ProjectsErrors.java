package org.fuin.porelo.contracts.daemon.projects;

import org.fuin.porelo.contracts.http.ContractException;

/** The errors Projects answers, by their names. */
public final class ProjectsErrors {

    private ProjectsErrors() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered.
     * @return The typed error, or what was answered when the contract has no such error or a
     *     parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        return switch (answered.error()) {
            case "CheckImpossible" ->
                    org.fuin.porelo.contracts.daemon.common.CheckImpossible.typed(answered);
            case "CheckoutNotClean" -> CheckoutNotClean.typed(answered);
            case "DefaultRepositoryInUse" -> DefaultRepositoryInUse.typed(answered);
            case "DeployKeyRefused" -> DeployKeyRefused.typed(answered);
            case "EcosystemsNotListed" ->
                    org.fuin.porelo.contracts.daemon.common.EcosystemsNotListed.typed(answered);
            case "Failed" -> org.fuin.porelo.contracts.daemon.common.Failed.typed(answered);
            case "FileNameRefused" ->
                    org.fuin.porelo.contracts.daemon.common.FileNameRefused.typed(answered);
            case "FirstStartRefused" ->
                    org.fuin.porelo.contracts.daemon.common.FirstStartRefused.typed(answered);
            case "ForgeReadingGone" -> ForgeReadingGone.typed(answered);
            case "NoConversation" ->
                    org.fuin.porelo.contracts.daemon.common.NoConversation.typed(answered);
            case "NoPullRequest" ->
                    org.fuin.porelo.contracts.daemon.common.NoPullRequest.typed(answered);
            case "NoSuchCheckout" -> NoSuchCheckout.typed(answered);
            case "NoSuchDefaultRepository" -> NoSuchDefaultRepository.typed(answered);
            case "NoSuchDestination" ->
                    org.fuin.porelo.contracts.daemon.common.NoSuchDestination.typed(answered);
            case "NoSuchLog" -> org.fuin.porelo.contracts.daemon.common.NoSuchLog.typed(answered);
            case "NoSuchProject" ->
                    org.fuin.porelo.contracts.daemon.common.NoSuchProject.typed(answered);
            case "NoSuchPullRequest" ->
                    org.fuin.porelo.contracts.daemon.common.NoSuchPullRequest.typed(answered);
            case "NoSuchSubtree" -> NoSuchSubtree.typed(answered);
            case "NoSuchTask" -> org.fuin.porelo.contracts.daemon.common.NoSuchTask.typed(answered);
            case "NotAPicture" ->
                    org.fuin.porelo.contracts.daemon.common.NotAPicture.typed(answered);
            case "NotAllowed" -> org.fuin.porelo.contracts.daemon.common.NotAllowed.typed(answered);
            case "NotItsOwn" -> org.fuin.porelo.contracts.daemon.common.NotItsOwn.typed(answered);
            case "NotProposable" -> NotProposable.typed(answered);
            case "NotThatCheckout" -> NotThatCheckout.typed(answered);
            case "NotThatSource" -> NotThatSource.typed(answered);
            case "NotTheTasksPush" ->
                    org.fuin.porelo.contracts.daemon.common.NotTheTasksPush.typed(answered);
            case "PictureTooLarge" ->
                    org.fuin.porelo.contracts.daemon.common.PictureTooLarge.typed(answered);
            case "PlaceUnreadable" ->
                    org.fuin.porelo.contracts.daemon.common.PlaceUnreadable.typed(answered);
            case "ProjectNotItsOwn" ->
                    org.fuin.porelo.contracts.daemon.common.ProjectNotItsOwn.typed(answered);
            case "ProjectRequired" ->
                    org.fuin.porelo.contracts.daemon.common.ProjectRequired.typed(answered);
            case "UnknownForge" ->
                    org.fuin.porelo.contracts.daemon.common.UnknownForge.typed(answered);
            case "UnknownHostKey" ->
                    org.fuin.porelo.contracts.daemon.common.UnknownHostKey.typed(answered);
            case "UpstreamUnreadable" ->
                    org.fuin.porelo.contracts.daemon.common.UpstreamUnreadable.typed(answered);
            case "VaultLocked" ->
                    org.fuin.porelo.contracts.daemon.common.VaultLocked.typed(answered);
            default -> answered;
        };
    }
}
