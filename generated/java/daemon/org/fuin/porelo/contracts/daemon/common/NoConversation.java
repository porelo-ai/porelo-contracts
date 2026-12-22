package org.fuin.porelo.contracts.daemon.common;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The project has no conversation: no peer is reached through a transport's own
 * ('&lt;scheme&gt;:').
 */
public final class NoConversation extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoConversation> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        if (!members_.sound() || project == null) {
                            return null;
                        }
                        return new NoConversation(project);
                    });
    private final transient String project;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param project The member project.
     */
    public NoConversation(final String project) {
        super("NoConversation", ErrorKind.UNKNOWN.status(), parameters_(project));
        this.project = project;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoConversation typed = Shapes.read(SHAPE, answered.parameters()).value();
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

    private static Map<String, @Nullable Object> parameters_(final String project) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("project", project);
        return document_;
    }
}
