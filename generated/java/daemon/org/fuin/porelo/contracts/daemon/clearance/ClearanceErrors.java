package org.fuin.porelo.contracts.daemon.clearance;

import org.fuin.porelo.contracts.http.ContractException;

/** The errors Clearance answers, by their names. */
public final class ClearanceErrors {

    private ClearanceErrors() {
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
            case "Failed" -> org.fuin.porelo.contracts.daemon.common.Failed.typed(answered);
            default -> answered;
        };
    }
}
