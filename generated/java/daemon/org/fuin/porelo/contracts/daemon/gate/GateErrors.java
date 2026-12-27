package org.fuin.porelo.contracts.daemon.gate;

import org.fuin.porelo.contracts.http.ContractException;

/** The errors Gate answers, by their names. */
public final class GateErrors {

    private GateErrors() {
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
            case "AlreadyDecided" -> AlreadyDecided.typed(answered);
            case "AlreadyUpstream" -> AlreadyUpstream.typed(answered);
            case "AnchorOutsideBlob" -> AnchorOutsideBlob.typed(answered);
            case "BranchCheckedOut" -> BranchCheckedOut.typed(answered);
            case "BranchExists" -> BranchExists.typed(answered);
            case "BranchMoved" -> BranchMoved.typed(answered);
            case "BranchRefused" -> BranchRefused.typed(answered);
            case "BranchRequired" -> BranchRequired.typed(answered);
            case "BundleTooLarge" -> BundleTooLarge.typed(answered);
            case "CentralPushRefused" -> CentralPushRefused.typed(answered);
            case "CentralPushUncertain" -> CentralPushUncertain.typed(answered);
            case "CentralTokenRefused" -> CentralTokenRefused.typed(answered);
            case "CentralVaultShut" -> CentralVaultShut.typed(answered);
            case "CheckImpossible" ->
                    org.fuin.porelo.contracts.daemon.common.CheckImpossible.typed(answered);
            case "CommitNotNamed" -> CommitNotNamed.typed(answered);
            case "CommitSignatureRefused" -> CommitSignatureRefused.typed(answered);
            case "CursorRefused" -> CursorRefused.typed(answered);
            case "DigestChanged" -> DigestChanged.typed(answered);
            case "EcosystemsNotListed" ->
                    org.fuin.porelo.contracts.daemon.common.EcosystemsNotListed.typed(answered);
            case "Failed" -> org.fuin.porelo.contracts.daemon.common.Failed.typed(answered);
            case "FileNameRefused" ->
                    org.fuin.porelo.contracts.daemon.common.FileNameRefused.typed(answered);
            case "FirstStartRefused" ->
                    org.fuin.porelo.contracts.daemon.common.FirstStartRefused.typed(answered);
            case "FixOutsideAnchor" -> FixOutsideAnchor.typed(answered);
            case "HeadNotInGate" -> HeadNotInGate.typed(answered);
            case "HostPullRequestsRefused" -> HostPullRequestsRefused.typed(answered);
            case "HostPushRefused" -> HostPushRefused.typed(answered);
            case "HostPushTokenUnavailable" -> HostPushTokenUnavailable.typed(answered);
            case "IdReused" -> IdReused.typed(answered);
            case "Lapsed" -> Lapsed.typed(answered);
            case "MergeConflict" -> MergeConflict.typed(answered);
            case "MergeCredentialMissing" -> MergeCredentialMissing.typed(answered);
            case "MergePushRefused" -> MergePushRefused.typed(answered);
            case "MergeTooLarge" -> MergeTooLarge.typed(answered);
            case "MissingCentralToken" -> MissingCentralToken.typed(answered);
            case "MissingHostForgeToken" -> MissingHostForgeToken.typed(answered);
            case "MovedSinceReview" -> MovedSinceReview.typed(answered);
            case "NewerPushWaits" -> NewerPushWaits.typed(answered);
            case "NoAuthor" -> NoAuthor.typed(answered);
            case "NoConversation" ->
                    org.fuin.porelo.contracts.daemon.common.NoConversation.typed(answered);
            case "NoPullRequest" ->
                    org.fuin.porelo.contracts.daemon.common.NoPullRequest.typed(answered);
            case "NoSigningKey" -> NoSigningKey.typed(answered);
            case "NoSuchDestination" ->
                    org.fuin.porelo.contracts.daemon.common.NoSuchDestination.typed(answered);
            case "NoSuchItem" -> NoSuchItem.typed(answered);
            case "NoSuchLog" -> org.fuin.porelo.contracts.daemon.common.NoSuchLog.typed(answered);
            case "NoSuchProject" ->
                    org.fuin.porelo.contracts.daemon.common.NoSuchProject.typed(answered);
            case "NoSuchPullRequest" ->
                    org.fuin.porelo.contracts.daemon.common.NoSuchPullRequest.typed(answered);
            case "NoSuchPush" -> NoSuchPush.typed(answered);
            case "NoSuchTask" -> org.fuin.porelo.contracts.daemon.common.NoSuchTask.typed(answered);
            case "NoSuchThread" -> NoSuchThread.typed(answered);
            case "NotAPicture" ->
                    org.fuin.porelo.contracts.daemon.common.NotAPicture.typed(answered);
            case "NotARegularFile" -> NotARegularFile.typed(answered);
            case "NotAllowed" -> org.fuin.porelo.contracts.daemon.common.NotAllowed.typed(answered);
            case "NotItsOwn" -> org.fuin.porelo.contracts.daemon.common.NotItsOwn.typed(answered);
            case "NotTheProjectsRepository" -> NotTheProjectsRepository.typed(answered);
            case "NotTheTasksPush" ->
                    org.fuin.porelo.contracts.daemon.common.NotTheTasksPush.typed(answered);
            case "NothingToPush" -> NothingToPush.typed(answered);
            case "OldSideFix" -> OldSideFix.typed(answered);
            case "PictureTooLarge" ->
                    org.fuin.porelo.contracts.daemon.common.PictureTooLarge.typed(answered);
            case "PlaceUnreadable" ->
                    org.fuin.porelo.contracts.daemon.common.PlaceUnreadable.typed(answered);
            case "PreparationGone" -> PreparationGone.typed(answered);
            case "ProjectNotItsOwn" ->
                    org.fuin.porelo.contracts.daemon.common.ProjectNotItsOwn.typed(answered);
            case "ProjectRequired" ->
                    org.fuin.porelo.contracts.daemon.common.ProjectRequired.typed(answered);
            case "PullRequestsReadingGone" -> PullRequestsReadingGone.typed(answered);
            case "PushRefused" -> PushRefused.typed(answered);
            case "PushTooLarge" -> PushTooLarge.typed(answered);
            case "ReviewTooLarge" -> ReviewTooLarge.typed(answered);
            case "SigningFailed" -> SigningFailed.typed(answered);
            case "SourcePushRefused" -> SourcePushRefused.typed(answered);
            case "TextRefused" -> TextRefused.typed(answered);
            case "TooLarge" -> TooLarge.typed(answered);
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
