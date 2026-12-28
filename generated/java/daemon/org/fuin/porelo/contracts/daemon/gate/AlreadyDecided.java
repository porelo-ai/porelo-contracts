package org.fuin.porelo.contracts.daemon.gate;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The item was decided before. A released item that came back as refused can be decided and changed
 * again; one that came back as unknown can only be refused.
 */
public final class AlreadyDecided extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<AlreadyDecided> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        if (!members_.sound() || id == null) {
                            return null;
                        }
                        return new AlreadyDecided(id);
                    });
    private final transient String id;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param id The member id.
     */
    public AlreadyDecided(final String id) {
        super("AlreadyDecided", ErrorKind.CONFLICT.status(), parameters_(id));
        this.id = id;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final AlreadyDecided typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives id.
     *
     * @return The member id.
     */
    public String id() {
        return id;
    }

    private static Map<String, @Nullable Object> parameters_(final String id) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("id", id);
        return document_;
    }
}
