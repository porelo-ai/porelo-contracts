package org.fuin.porelo.contracts.daemon.gate;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** A text or a range is over a limit; limit names it. */
public final class TooLarge extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<TooLarge> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String limit = members_.required("limit", Shapes.TEXT);
                        if (!members_.sound() || limit == null) {
                            return null;
                        }
                        return new TooLarge(limit);
                    });
    private final transient String limit;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param limit The member limit.
     */
    public TooLarge(final String limit) {
        super("TooLarge", ErrorKind.INVALID.status(), parameters_(limit));
        this.limit = limit;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final TooLarge typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives limit.
     *
     * @return The member limit.
     */
    public String limit() {
        return limit;
    }

    private static Map<String, @Nullable Object> parameters_(final String limit) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("limit", limit);
        return document_;
    }
}
