package org.fuin.porelo.contracts.daemon.clearance;

/**
 * Where a decision came from.
 *
 * <p>- `prompt`: The prompt Porelo raised on this machine. - `client`: A client over the clearance
 * socket. - `granted`: Never sent. A name granted to this run goes through the task's proxy and is
 * not blocked here. - `limit`: Nobody was asked: the run had asked as many questions as one person
 * is asked, and the destination stays blocked. A client can still answer it. - `host`: Nobody was
 * asked: the destination is the host as the task reaches it, where an allow would open every port
 * the host listens on, or another IPv4 link-local address such as a cloud's metadata service. It
 * stays blocked, and no client can allow it. - `withdrawal`: Never sent, as the verdict withdrawn
 * is not.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class VerdictSource {
    /** prompt. */
    public static final String PROMPT = "prompt";

    /** client. */
    public static final String CLIENT = "client";

    /** granted. */
    public static final String GRANTED = "granted";

    /** limit. */
    public static final String LIMIT = "limit";

    /** host. */
    public static final String HOST = "host";

    /** withdrawal. */
    public static final String WITHDRAWAL = "withdrawal";

    private VerdictSource() {
        throw new UnsupportedOperationException("Utility class");
    }
}
