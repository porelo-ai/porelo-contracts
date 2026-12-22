package org.fuin.porelo.contracts.daemon.messaging;

/**
 * Why a release cannot go, beside Release's detail sentence, so a client says what to do for each
 * case without matching on the sentence. A client MUST render a value it does not know rather than
 * failing on it; this enumeration may gain entries.
 *
 * <p>- `NOT_IN_CONVERSATION`: Held from a task that is not enrolled in its conversation on the
 * transport. Starting the task again enrols it; then the release goes. - `REFUSED_BEFORE`: A person
 * refused it for good, and the sender was told. Nothing sends it; the task writes anew. -
 * `UNCHECKED`: The filter could not check it at all, so nobody here can say what a peer would read.
 * Nothing sends it; the task writes anew. - `NO_ADDRESSEE`: The filter refused it, and it addresses
 * nobody this host can send to. The task writes it anew to a peer. - `PEER_NOT_ALLOWED`: The filter
 * refused it, and the project may not address its peer. The project file names the peers a task may
 * address. - `SIGNATURE_MISSING`: The filter refused it, and the signature the host made when it
 * took the message in is not beside it, so it is not sent. The task writes it anew.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class NotDeliverable {
    /** NOT_IN_CONVERSATION. */
    public static final String NOT_IN_CONVERSATION = "NOT_IN_CONVERSATION";

    /** REFUSED_BEFORE. */
    public static final String REFUSED_BEFORE = "REFUSED_BEFORE";

    /** UNCHECKED. */
    public static final String UNCHECKED = "UNCHECKED";

    /** NO_ADDRESSEE. */
    public static final String NO_ADDRESSEE = "NO_ADDRESSEE";

    /** PEER_NOT_ALLOWED. */
    public static final String PEER_NOT_ALLOWED = "PEER_NOT_ALLOWED";

    /** SIGNATURE_MISSING. */
    public static final String SIGNATURE_MISSING = "SIGNATURE_MISSING";

    private NotDeliverable() {
        throw new UnsupportedOperationException("Utility class");
    }
}
