package org.fuin.porelo.contracts.daemon.projects;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** The deploy key could not be had: no upstream a key can be for, or the vault is locked. */
public final class DeployKeyRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<DeployKeyRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String message = members_.required("message", Shapes.TEXT);
                        if (!members_.sound() || message == null) {
                            return null;
                        }
                        return new DeployKeyRefused(message);
                    });
    private final transient String message;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param message The member message.
     */
    public DeployKeyRefused(final String message) {
        super("DeployKeyRefused", ErrorKind.CONFLICT.status(), parameters_(message));
        this.message = message;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final DeployKeyRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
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

    private static Map<String, @Nullable Object> parameters_(final String message) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("message", message);
        return document_;
    }
}
