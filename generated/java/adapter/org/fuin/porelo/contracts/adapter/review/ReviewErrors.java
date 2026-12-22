package org.fuin.porelo.contracts.adapter.review;

import org.fuin.porelo.contracts.http.ContractException;

/** The errors Review answers, by their names. */
public final class ReviewErrors {

    private ReviewErrors() {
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
            case "CredentialRefused" -> CredentialRefused.typed(answered);
            case "Failed" -> org.fuin.porelo.contracts.adapter.common.Failed.typed(answered);
            case "HeadMoved" -> HeadMoved.typed(answered);
            case "NoAccount" -> NoAccount.typed(answered);
            case "NoSuchPullRequest" -> NoSuchPullRequest.typed(answered);
            case "NoSuchRepository" -> NoSuchRepository.typed(answered);
            case "NoSuchThread" -> NoSuchThread.typed(answered);
            case "NotInProfile" -> NotInProfile.typed(answered);
            case "NotSupported" -> NotSupported.typed(answered);
            case "RateLimited" -> RateLimited.typed(answered);
            case "Unreachable" -> Unreachable.typed(answered);
            case "WriteOutcomeUnknown" -> WriteOutcomeUnknown.typed(answered);
            default -> answered;
        };
    }
}
