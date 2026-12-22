package org.fuin.porelo.contracts.daemon.messaging;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** No installed transport serves this for the project. */
public final class NoTransport extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoTransport> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String transport = members_.required("transport", Shapes.TEXT);
                        if (!members_.sound() || project == null || transport == null) {
                            return null;
                        }
                        return new NoTransport(project, transport);
                    });
    private final transient String project;
    private final transient String transport;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param project The member project.
     * @param transport The member transport.
     */
    public NoTransport(final String project, final String transport) {
        super("NoTransport", ErrorKind.UNKNOWN.status(), parameters_(project, transport));
        this.project = project;
        this.transport = transport;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoTransport typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives project.
     *
     * @return The member project.
     */
    public String project() {
        return project;
    }

    /**
     * Gives transport.
     *
     * @return The member transport.
     */
    public String transport() {
        return transport;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String project, final String transport) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("project", project);
        document_.put("transport", transport);
        return document_;
    }
}
