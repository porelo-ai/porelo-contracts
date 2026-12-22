package org.fuin.porelo.contracts.http;

/** The kind of a contract's error, which fixes its status; a caller reads the error's name. */
public enum ErrorKind {
    /** The caller may not. */
    REFUSED(403),
    /** What was named is not there. */
    UNKNOWN(404),
    /** The state does not allow it. */
    CONFLICT(409),
    /** The request is wrong. */
    INVALID(422),
    /** The server failed. */
    FAILED(500),
    /** The server does not offer it. */
    NOT_SUPPORTED(501),
    /** What the server needs does not answer. */
    UNAVAILABLE(503);

    private final int status;

    ErrorKind(final int status) {
        this.status = status;
    }

    /**
     * Gives the HTTP status.
     *
     * @return The status.
     */
    public int status() {
        return status;
    }
}
