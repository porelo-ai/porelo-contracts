package org.fuin.porelo.contracts.adapter.issues;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** The tracker limits how often it is asked; retryAfter is in seconds. */
public final class RateLimited extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<RateLimited> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long retryAfter = members_.required("retryAfter", Shapes.WHOLE);
                        final String message = members_.required("message", Shapes.TEXT);
                        if (!members_.sound() || retryAfter == null || message == null) {
                            return null;
                        }
                        return new RateLimited(retryAfter, message);
                    });
    private final transient long retryAfter;
    private final transient String message;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param retryAfter The member retryAfter.
     * @param message The member message.
     */
    public RateLimited(final long retryAfter, final String message) {
        super("RateLimited", ErrorKind.UNAVAILABLE.status(), parameters_(retryAfter, message));
        this.retryAfter = retryAfter;
        this.message = message;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final RateLimited typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives retryAfter.
     *
     * @return The member retryAfter.
     */
    public long retryAfter() {
        return retryAfter;
    }

    /**
     * Gives message.
     *
     * @return The member message.
     */
    public String message() {
        return message;
    }

    private static Map<String, @Nullable Object> parameters_(
            final long retryAfter, final String message) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("retryAfter", retryAfter);
        document_.put("message", message);
        return document_;
    }
}
