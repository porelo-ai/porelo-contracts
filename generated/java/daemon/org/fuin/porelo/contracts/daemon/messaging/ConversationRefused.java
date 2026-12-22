package org.fuin.porelo.contracts.daemon.messaging;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The transport refused; message is its own words, code its exit code (75 temporary, 77 refused, 78
 * configuration missing).
 */
public final class ConversationRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<ConversationRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String message = members_.required("message", Shapes.TEXT);
                        final Long code = members_.required("code", Shapes.WHOLE);
                        if (!members_.sound() || message == null || code == null) {
                            return null;
                        }
                        return new ConversationRefused(message, code);
                    });
    private final transient String message;
    private final transient long code;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param message The member message.
     * @param code The member code.
     */
    public ConversationRefused(final String message, final long code) {
        super("ConversationRefused", ErrorKind.REFUSED.status(), parameters_(message, code));
        this.message = message;
        this.code = code;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final ConversationRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives message.
     *
     * @return The member message.
     */
    public String message() {
        return message;
    }

    /**
     * Gives code.
     *
     * @return The member code.
     */
    public long code() {
        return code;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String message, final long code) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("message", message);
        document_.put("code", code);
        return document_;
    }
}
