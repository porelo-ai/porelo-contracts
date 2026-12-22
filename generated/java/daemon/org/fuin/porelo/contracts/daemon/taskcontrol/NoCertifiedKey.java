package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * A Start's certifiedAhead found no certified key of that purpose left in the project's stock; the
 * start waits for the person to certify more.
 */
public final class NoCertifiedKey extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoCertifiedKey> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String purpose = members_.required("purpose", Shapes.TEXT);
                        if (!members_.sound() || project == null || purpose == null) {
                            return null;
                        }
                        return new NoCertifiedKey(project, purpose);
                    });
    private final transient String project;
    private final transient String purpose;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param project The member project.
     * @param purpose The member purpose.
     */
    public NoCertifiedKey(final String project, final String purpose) {
        super("NoCertifiedKey", ErrorKind.CONFLICT.status(), parameters_(project, purpose));
        this.project = project;
        this.purpose = purpose;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoCertifiedKey typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives purpose.
     *
     * @return The member purpose.
     */
    public String purpose() {
        return purpose;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String project, final String purpose) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("project", project);
        document_.put("purpose", purpose);
        return document_;
    }
}
