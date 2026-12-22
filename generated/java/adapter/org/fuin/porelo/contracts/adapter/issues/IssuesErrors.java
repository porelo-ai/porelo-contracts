package org.fuin.porelo.contracts.adapter.issues;

import org.fuin.porelo.contracts.http.ContractException;

/** The errors Issues answers, by their names. */
public final class IssuesErrors {

    private IssuesErrors() {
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
            case "Internal" -> Internal.typed(answered);
            case "Invalid" -> Invalid.typed(answered);
            case "NotFound" -> NotFound.typed(answered);
            case "NotLoaded" -> NotLoaded.typed(answered);
            case "NotSupported" -> NotSupported.typed(answered);
            case "RateLimited" -> RateLimited.typed(answered);
            case "Refused" -> Refused.typed(answered);
            case "Unreachable" -> Unreachable.typed(answered);
            default -> answered;
        };
    }
}
