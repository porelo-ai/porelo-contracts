package org.fuin.porelo.contracts.daemon.events;

import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;

/**
 * Calls Events.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record EventsClient(HttpClient http) {

    /**
     * The account's event log: every security-relevant event of this node - an approval or
     * rejection, a clearance at run time, a hand-in, a credential a start gave, a project file
     * applied, every task stopped at once - and the life of each task, from its creation to its
     * removal, with the numbers of its runs. One line each, hash-chained, and each line's hash
     * anchored in the user's systemd journal, which the account can append to but not rewrite. A
     * read: nothing here changes anything.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public EventsAnswer events(final EventsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.EVENTS, request, EventsAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw EventsErrors.typed(ex);
        }
    }

    /**
     * Checks the log's chain, and every line against the hashes the user's journal holds. 'holds'
     * is true only when the chain is whole, every line is anchored but those ahead of the first
     * anchored one and older than the oldest hash the journal still holds of this log, and the
     * journal holds no hash the log has lost. A log with lines and no hash in the journal does not
     * hold.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public VerifyEventsAnswer verifyEvents(final VerifyEventsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.VERIFY_EVENTS, request, VerifyEventsAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw EventsErrors.typed(ex);
        }
    }
}
