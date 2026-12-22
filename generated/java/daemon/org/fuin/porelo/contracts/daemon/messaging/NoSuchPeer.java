package org.fuin.porelo.contracts.daemon.messaging;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * A person's message to a name nothing would carry it to: the project has no conversation and no
 * peer of that name. detail says what to change.
 */
public final class NoSuchPeer extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoSuchPeer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String peer = members_.required("peer", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound() || peer == null || detail == null) {
                            return null;
                        }
                        return new NoSuchPeer(peer, detail);
                    });
    private final transient String peer;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param peer The member peer.
     * @param detail The member detail.
     */
    public NoSuchPeer(final String peer, final String detail) {
        super("NoSuchPeer", ErrorKind.UNKNOWN.status(), parameters_(peer, detail));
        this.peer = peer;
        this.detail = detail;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoSuchPeer typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives peer.
     *
     * @return The member peer.
     */
    public String peer() {
        return peer;
    }

    /**
     * Gives detail.
     *
     * @return The member detail.
     */
    public String detail() {
        return detail;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String peer, final String detail) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("peer", peer);
        document_.put("detail", detail);
        return document_;
    }
}
