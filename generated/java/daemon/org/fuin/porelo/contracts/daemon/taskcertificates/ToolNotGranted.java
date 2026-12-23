package org.fuin.porelo.contracts.daemon.taskcertificates;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * VerifySignature verified the signature, and the task may not call the operation: its grant or the
 * project file's release does not allow it. 'operation' is the name as the call gave it, absent for
 * sampling.
 */
public final class ToolNotGranted extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<ToolNotGranted> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String service = members_.required("service", Shapes.TEXT);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String operation = members_.optional("operation", Shapes.TEXT);
                        if (!members_.sound() || service == null || kind == null) {
                            return null;
                        }
                        return new ToolNotGranted(service, kind, operation);
                    });
    private final transient String service;
    private final transient String kind;
    private final transient @Nullable String operation;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param service The member service.
     * @param kind An OperationKind as an answer names it, or one a later daemon adds.
     * @param operation The member operation.
     */
    public ToolNotGranted(
            final String service, final String kind, final @Nullable String operation) {
        super("ToolNotGranted", ErrorKind.REFUSED.status(), parameters_(service, kind, operation));
        this.service = service;
        this.kind = kind;
        this.operation = operation;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final ToolNotGranted typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives service.
     *
     * @return The member service.
     */
    public String service() {
        return service;
    }

    /**
     * Gives kind.
     *
     * @return An OperationKind as an answer names it, or one a later daemon adds.
     */
    public String kind() {
        return kind;
    }

    /**
     * Gives operation.
     *
     * @return The member operation.
     */
    public @Nullable String operation() {
        return operation;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String service, final String kind, final @Nullable String operation) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("service", service);
        document_.put("kind", kind);
        if (operation != null) {
            document_.put("operation", operation);
        }
        return document_;
    }
}
