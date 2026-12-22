package org.fuin.porelo.contracts.adapter.agent;

import org.fuin.porelo.contracts.http.ContractException;

/** The errors Agent answers, by their names. */
public final class AgentErrors {

    private AgentErrors() {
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
            case "Failed" -> org.fuin.porelo.contracts.adapter.common.Failed.typed(answered);
            case "NotSupported" -> NotSupported.typed(answered);
            default -> answered;
        };
    }
}
