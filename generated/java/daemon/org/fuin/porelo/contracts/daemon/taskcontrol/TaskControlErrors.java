package org.fuin.porelo.contracts.daemon.taskcontrol;

import org.fuin.porelo.contracts.http.ContractException;

/** The errors TaskControl answers, by their names. */
public final class TaskControlErrors {

    private TaskControlErrors() {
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
            case "AgentNotAllowed" -> AgentNotAllowed.typed(answered);
            case "AgentNotNamed" -> AgentNotNamed.typed(answered);
            case "AlreadyStarting" -> AlreadyStarting.typed(answered);
            case "BranchTaken" -> BranchTaken.typed(answered);
            case "CallerKeyUsed" -> CallerKeyUsed.typed(answered);
            case "CheckImpossible" ->
                    org.fuin.porelo.contracts.daemon.common.CheckImpossible.typed(answered);
            case "CheckoutRefused" -> CheckoutRefused.typed(answered);
            case "ChildLimitReached" -> ChildLimitReached.typed(answered);
            case "ContainerNameTaken" -> ContainerNameTaken.typed(answered);
            case "EarlierWorkWaits" -> EarlierWorkWaits.typed(answered);
            case "EcosystemsNotListed" ->
                    org.fuin.porelo.contracts.daemon.common.EcosystemsNotListed.typed(answered);
            case "Failed" -> org.fuin.porelo.contracts.daemon.common.Failed.typed(answered);
            case "FileNameRefused" ->
                    org.fuin.porelo.contracts.daemon.common.FileNameRefused.typed(answered);
            case "FirstStartRefused" ->
                    org.fuin.porelo.contracts.daemon.common.FirstStartRefused.typed(answered);
            case "ForgeCredentialRefused" -> ForgeCredentialRefused.typed(answered);
            case "ForgeRateLimited" -> ForgeRateLimited.typed(answered);
            case "HostDirectoryRefused" -> HostDirectoryRefused.typed(answered);
            case "MadeWithAnother" -> MadeWithAnother.typed(answered);
            case "NoAgent" -> NoAgent.typed(answered);
            case "NoCertifiedKey" -> NoCertifiedKey.typed(answered);
            case "NoConversation" ->
                    org.fuin.porelo.contracts.daemon.common.NoConversation.typed(answered);
            case "NoPullRequest" ->
                    org.fuin.porelo.contracts.daemon.common.NoPullRequest.typed(answered);
            case "NoResultNamed" -> NoResultNamed.typed(answered);
            case "NoSuchDestination" ->
                    org.fuin.porelo.contracts.daemon.common.NoSuchDestination.typed(answered);
            case "NoSuchLog" -> org.fuin.porelo.contracts.daemon.common.NoSuchLog.typed(answered);
            case "NoSuchProject" ->
                    org.fuin.porelo.contracts.daemon.common.NoSuchProject.typed(answered);
            case "NoSuchPullRequest" ->
                    org.fuin.porelo.contracts.daemon.common.NoSuchPullRequest.typed(answered);
            case "NoSuchTask" -> org.fuin.porelo.contracts.daemon.common.NoSuchTask.typed(answered);
            case "NotACheckout" -> NotACheckout.typed(answered);
            case "NotAPicture" ->
                    org.fuin.porelo.contracts.daemon.common.NotAPicture.typed(answered);
            case "NotAllowed" -> org.fuin.porelo.contracts.daemon.common.NotAllowed.typed(answered);
            case "NotItsOwn" -> org.fuin.porelo.contracts.daemon.common.NotItsOwn.typed(answered);
            case "NotReleased" -> NotReleased.typed(answered);
            case "NotTheTasksPush" ->
                    org.fuin.porelo.contracts.daemon.common.NotTheTasksPush.typed(answered);
            case "PageCursorRefused" -> PageCursorRefused.typed(answered);
            case "ParameterNotAllowed" -> ParameterNotAllowed.typed(answered);
            case "PictureTooLarge" ->
                    org.fuin.porelo.contracts.daemon.common.PictureTooLarge.typed(answered);
            case "PlaceUnreadable" ->
                    org.fuin.porelo.contracts.daemon.common.PlaceUnreadable.typed(answered);
            case "ProjectNotItsOwn" ->
                    org.fuin.porelo.contracts.daemon.common.ProjectNotItsOwn.typed(answered);
            case "ProjectRequired" ->
                    org.fuin.porelo.contracts.daemon.common.ProjectRequired.typed(answered);
            case "PromptRequired" -> PromptRequired.typed(answered);
            case "PullRequestEnded" -> PullRequestEnded.typed(answered);
            case "ReviewKeepsClass" -> ReviewKeepsClass.typed(answered);
            case "ReviewWorking" -> ReviewWorking.typed(answered);
            case "RightsChanged" -> RightsChanged.typed(answered);
            case "RunTooLong" -> RunTooLong.typed(answered);
            case "RunTooShort" -> RunTooShort.typed(answered);
            case "SeveralReviews" -> SeveralReviews.typed(answered);
            case "SignInNeeded" -> SignInNeeded.typed(answered);
            case "SourcesRefused" -> SourcesRefused.typed(answered);
            case "StartRuleBroken" -> StartRuleBroken.typed(answered);
            case "StartsHeld" -> StartsHeld.typed(answered);
            case "UnattendedOnly" -> UnattendedOnly.typed(answered);
            case "UnknownForge" ->
                    org.fuin.porelo.contracts.daemon.common.UnknownForge.typed(answered);
            case "UnknownHostKey" ->
                    org.fuin.porelo.contracts.daemon.common.UnknownHostKey.typed(answered);
            case "UpstreamUnreadable" ->
                    org.fuin.porelo.contracts.daemon.common.UpstreamUnreadable.typed(answered);
            case "VaultLocked" ->
                    org.fuin.porelo.contracts.daemon.common.VaultLocked.typed(answered);
            case "ViewNotClosed" -> ViewNotClosed.typed(answered);
            default -> answered;
        };
    }
}
