package org.fuin.porelo.contracts.daemon.gate;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The reading is not kept: ten minutes have passed since PullRequests or a watch answered it, later
 * readings took its place, the daemon started again, or it is no reading of this project. The
 * client asks PullRequests again, or takes the watch's newer snapshot.
 */
public final class PullRequestsReadingGone extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<PullRequestsReadingGone> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String reading = members_.required("reading", Shapes.TEXT);
                        if (!members_.sound() || project == null || reading == null) {
                            return null;
                        }
                        return new PullRequestsReadingGone(project, reading);
                    });
    private final transient String project;
    private final transient String reading;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param project The member project.
     * @param reading The member reading.
     */
    public PullRequestsReadingGone(final String project, final String reading) {
        super("PullRequestsReadingGone", ErrorKind.UNKNOWN.status(), parameters_(project, reading));
        this.project = project;
        this.reading = reading;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final PullRequestsReadingGone typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives reading.
     *
     * @return The member reading.
     */
    public String reading() {
        return reading;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String project, final String reading) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("project", project);
        document_.put("reading", reading);
        return document_;
    }
}
