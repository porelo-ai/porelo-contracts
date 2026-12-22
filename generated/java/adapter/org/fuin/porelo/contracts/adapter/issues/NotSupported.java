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
 * The adapter does not serve the function, or the tracker lacks the capability, that the call
 * needs.
 */
public final class NotSupported extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NotSupported> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String function = members_.optional("function", Shapes.TEXT);
                        final String capability = members_.optional("capability", Shapes.TEXT);
                        final String message = members_.optional("message", Shapes.TEXT);
                        if (!members_.sound()) {
                            return null;
                        }
                        return new NotSupported(function, capability, message);
                    });
    private final transient @Nullable String function;
    private final transient @Nullable String capability;
    private final transient @Nullable String message;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param function The member function.
     * @param capability The member capability.
     * @param message The member message.
     */
    public NotSupported(
            final @Nullable String function,
            final @Nullable String capability,
            final @Nullable String message) {
        super(
                "NotSupported",
                ErrorKind.NOT_SUPPORTED.status(),
                parameters_(function, capability, message));
        this.function = function;
        this.capability = capability;
        this.message = message;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NotSupported typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives function.
     *
     * @return The member function.
     */
    public @Nullable String function() {
        return function;
    }

    /**
     * Gives capability.
     *
     * @return The member capability.
     */
    public @Nullable String capability() {
        return capability;
    }

    /**
     * Gives message.
     *
     * @return The member message.
     */
    public @Nullable String message() {
        return message;
    }

    private static Map<String, @Nullable Object> parameters_(
            final @Nullable String function,
            final @Nullable String capability,
            final @Nullable String message) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        if (function != null) {
            document_.put("function", function);
        }
        if (capability != null) {
            document_.put("capability", capability);
        }
        if (message != null) {
            document_.put("message", message);
        }
        return document_;
    }
}
