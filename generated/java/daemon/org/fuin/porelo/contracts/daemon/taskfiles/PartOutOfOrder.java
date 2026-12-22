package org.fuin.porelo.contracts.daemon.taskfiles;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** The part does not start where the daemon is: go on at 'received'. */
public final class PartOutOfOrder extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<PartOutOfOrder> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final Long received = members_.required("received", Shapes.WHOLE);
                        if (!members_.sound() || name == null || received == null) {
                            return null;
                        }
                        return new PartOutOfOrder(name, received);
                    });
    private final transient String name;
    private final transient long received;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param name The member name.
     * @param received The member received.
     */
    public PartOutOfOrder(final String name, final long received) {
        super("PartOutOfOrder", ErrorKind.CONFLICT.status(), parameters_(name, received));
        this.name = name;
        this.received = received;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final PartOutOfOrder typed = Shapes.read(SHAPE, answered.parameters()).value();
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

    private static Map<String, @Nullable Object> parameters_(
            final String name, final long received) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("name", name);
        document_.put("received", received);
        return document_;
    }
}
