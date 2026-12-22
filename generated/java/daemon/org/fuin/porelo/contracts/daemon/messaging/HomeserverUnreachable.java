package org.fuin.porelo.contracts.daemon.messaging;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** The conversation's homeserver does not answer; 'message' and 'code' are the transport's. */
public final class HomeserverUnreachable extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<HomeserverUnreachable> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String transport = members_.required("transport", Shapes.TEXT);
                        final String message = members_.required("message", Shapes.TEXT);
                        final Long code = members_.required("code", Shapes.WHOLE);
                        if (!members_.sound()
                                || project == null
                                || transport == null
                                || message == null
                                || code == null) {
                            return null;
                        }
                        return new HomeserverUnreachable(project, transport, message, code);
                    });
    private final transient String project;
    private final transient String transport;
    private final transient String message;
    private final transient long code;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param project The member project.
     * @param transport The member transport.
     * @param message The member message.
     * @param code The member code.
     */
    public HomeserverUnreachable(
            final String project, final String transport, final String message, final long code) {
        super(
                "HomeserverUnreachable",
                ErrorKind.UNAVAILABLE.status(),
                parameters_(project, transport, message, code));
        this.project = project;
        this.transport = transport;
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
        final HomeserverUnreachable typed = Shapes.read(SHAPE, answered.parameters()).value();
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
            final String project, final String transport, final String message, final long code) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("project", project);
        document_.put("transport", transport);
        document_.put("message", message);
        document_.put("code", code);
        return document_;
    }
}
