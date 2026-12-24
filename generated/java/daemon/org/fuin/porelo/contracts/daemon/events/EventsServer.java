package org.fuin.porelo.contracts.daemon.events;

import java.io.IOException;
import org.fuin.porelo.contracts.http.Call;

/** What serves Events. */
public interface EventsServer {
    /**
     * The account's event log: every security-relevant event of this node - an approval or
     * rejection, a clearance at run time, a hand-in, a credential a start gave, a project file
     * applied, every task stopped at once - and the life of each task, from its creation to its
     * removal, with the numbers of its runs. One line each, hash-chained, and each line's hash
     * anchored in the user's systemd journal, which the account can append to but not rewrite. A
     * read: nothing here changes anything.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    EventsAnswer events(Call<EventsRequest> call) throws IOException;

    /**
     * Checks the log's chain, and every line against the hashes the user's journal holds. 'holds'
     * is true only when the chain is whole, every line is anchored but those ahead of the first
     * anchored one and older than the oldest hash the journal still holds of this log, and the
     * journal holds no hash the log has lost. A log with lines and no hash in the journal does not
     * hold.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    VerifyEventsAnswer verifyEvents(Call<VerifyEventsRequest> call) throws IOException;
}
