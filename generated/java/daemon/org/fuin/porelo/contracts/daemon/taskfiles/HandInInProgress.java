package org.fuin.porelo.contracts.daemon.taskfiles;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * Another file is being handed in: 'received' of its 'bytes' are here. For HandIn it has the name
 * asked; for HandInFetched it is the task's one unfinished fetched file, whatever its name, and
 * 'name' is that file's.
 */
public final class HandInInProgress extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<HandInInProgress> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final Long received = members_.required("received", Shapes.WHOLE);
                        final Long bytes = members_.required("bytes", Shapes.WHOLE);
                        if (!members_.sound()
                                || name == null
                                || received == null
                                || bytes == null) {
                            return null;
                        }
                        return new HandInInProgress(name, received, bytes);
                    });
    private final transient String name;
    private final transient long received;
    private final transient long bytes;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param name The member name.
     * @param received The member received.
     * @param bytes The member bytes.
     */
    public HandInInProgress(final String name, final long received, final long bytes) {
        super("HandInInProgress", ErrorKind.CONFLICT.status(), parameters_(name, received, bytes));
        this.name = name;
        this.received = received;
        this.bytes = bytes;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final HandInInProgress typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives name.
     *
     * @return The member name.
     */
    public String name() {
        return name;
    }

    /**
     * Gives received.
     *
     * @return The member received.
     */
    public long received() {
        return received;
    }

    /**
     * Gives bytes.
     *
     * @return The member bytes.
     */
    public long bytes() {
        return bytes;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String name, final long received, final long bytes) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("name", name);
        document_.put("received", received);
        document_.put("bytes", bytes);
        return document_;
    }
}
