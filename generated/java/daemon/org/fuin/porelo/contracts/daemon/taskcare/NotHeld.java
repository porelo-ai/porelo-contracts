package org.fuin.porelo.contracts.daemon.taskcare;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** No hold of that kind and id stands. */
public final class NotHeld extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NotHeld> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        if (!members_.sound() || kind == null || id == null) {
                            return null;
                        }
                        return new NotHeld(kind, id);
                    });
    private final transient String kind;
    private final transient String id;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param kind The member kind.
     * @param id The member id.
     */
    public NotHeld(final String kind, final String id) {
        super("NotHeld", ErrorKind.UNKNOWN.status(), parameters_(kind, id));
        this.kind = kind;
        this.id = id;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NotHeld typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives kind.
     *
     * @return The member kind.
     */
    public String kind() {
        return kind;
    }

    /**
     * Gives id.
     *
     * @return The member id.
     */
    public String id() {
        return id;
    }

    private static Map<String, @Nullable Object> parameters_(final String kind, final String id) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("kind", kind);
        document_.put("id", id);
        return document_;
    }
}
