package org.fuin.porelo.contracts.daemon.taskcertificates;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** No start waits by this id. */
public final class NoSuchStart extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoSuchStart> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String start = members_.required("start", Shapes.TEXT);
                        if (!members_.sound() || start == null) {
                            return null;
                        }
                        return new NoSuchStart(start);
                    });
    private final transient String start;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param start The member start.
     */
    public NoSuchStart(final String start) {
        super("NoSuchStart", ErrorKind.UNKNOWN.status(), parameters_(start));
        this.start = start;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoSuchStart typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives start.
     *
     * @return The member start.
     */
    public String start() {
        return start;
    }

    private static Map<String, @Nullable Object> parameters_(final String start) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("start", start);
        return document_;
    }
}
