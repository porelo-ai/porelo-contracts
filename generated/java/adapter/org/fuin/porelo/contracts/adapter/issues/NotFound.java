package org.fuin.porelo.contracts.adapter.issues;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The tracker does not know what the call names; what says which, "issue" or "attachment" for
 * Attach and Fetch.
 */
public final class NotFound extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NotFound> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String what = members_.required("what", Shapes.TEXT);
                        final String message = members_.required("message", Shapes.TEXT);
                        if (!members_.sound() || what == null || message == null) {
                            return null;
                        }
                        return new NotFound(what, message);
                    });
    private final transient String what;
    private final transient String message;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param what The member what.
     * @param message The member message.
     */
    public NotFound(final String what, final String message) {
        super("NotFound", ErrorKind.UNKNOWN.status(), parameters_(what, message));
        this.what = what;
        this.message = message;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NotFound typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives what.
     *
     * @return The member what.
     */
    public String what() {
        return what;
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
            final String what, final String message) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("what", what);
        document_.put("message", message);
        return document_;
    }
}
