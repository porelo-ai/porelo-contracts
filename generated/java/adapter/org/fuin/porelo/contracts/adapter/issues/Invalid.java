package org.fuin.porelo.contracts.adapter.issues;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** The tracker cannot take what the call asks; part names where. */
public final class Invalid extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<Invalid> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Part part = members_.optional("part", Part.SHAPE);
                        final String message = members_.required("message", Shapes.TEXT);
                        if (!members_.sound() || message == null) {
                            return null;
                        }
                        return new Invalid(part, message);
                    });
    private final transient @Nullable Part part;
    private final transient String message;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param part One part of an issue; field names the field for the kind boardField alone.
     * @param message The member message.
     */
    public Invalid(final @Nullable Part part, final String message) {
        super("Invalid", ErrorKind.INVALID.status(), parameters_(part, message));
        this.part = part;
        this.message = message;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final Invalid typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives part.
     *
     * @return One part of an issue; field names the field for the kind boardField alone.
     */
    public @Nullable Part part() {
        return part;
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
            final @Nullable Part part, final String message) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        if (part != null) {
            document_.put("part", part.toDocument());
        }
        document_.put("message", message);
        return document_;
    }
}
