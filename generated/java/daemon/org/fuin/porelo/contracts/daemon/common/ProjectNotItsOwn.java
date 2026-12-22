package org.fuin.porelo.contracts.daemon.common;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** A Start named another project than the caller's own, or none. 'own' is the caller's. */
public final class ProjectNotItsOwn extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<ProjectNotItsOwn> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String own = members_.required("own", Shapes.TEXT);
                        if (!members_.sound() || project == null || own == null) {
                            return null;
                        }
                        return new ProjectNotItsOwn(project, own);
                    });
    private final transient String project;
    private final transient String own;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param project The member project.
     * @param own The member own.
     */
    public ProjectNotItsOwn(final String project, final String own) {
        super("ProjectNotItsOwn", ErrorKind.REFUSED.status(), parameters_(project, own));
        this.project = project;
        this.own = own;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final ProjectNotItsOwn typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives own.
     *
     * @return The member own.
     */
    public String own() {
        return own;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String project, final String own) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("project", project);
        document_.put("own", own);
        return document_;
    }
}
