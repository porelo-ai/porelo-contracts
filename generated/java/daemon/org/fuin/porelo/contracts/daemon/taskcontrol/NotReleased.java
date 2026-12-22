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
 * A Start's certifiedAhead found keys of that purpose left in the project's stock, none released
 * for the start: repository is the one the start is settled on, absent for a start with
 * allRepositories, which needs a key released for the whole project. Nothing was made, no name
 * reserved and no key spent; the start waits for the person to certify keys for it.
 */
public final class NotReleased extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NotReleased> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String purpose = members_.required("purpose", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        if (!members_.sound() || project == null || purpose == null) {
                            return null;
                        }
                        return new NotReleased(project, purpose, repository);
                    });
    private final transient String project;
    private final transient String purpose;
    private final transient @Nullable String repository;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param project The member project.
     * @param purpose The member purpose.
     * @param repository The member repository.
     */
    public NotReleased(
            final String project, final String purpose, final @Nullable String repository) {
        super(
                "NotReleased",
                ErrorKind.CONFLICT.status(),
                parameters_(project, purpose, repository));
        this.project = project;
        this.purpose = purpose;
        this.repository = repository;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NotReleased typed = Shapes.read(SHAPE, answered.parameters()).value();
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

    /**
     * Gives repository.
     *
     * @return The member repository.
     */
    public @Nullable String repository() {
        return repository;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String project, final String purpose, final @Nullable String repository) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("project", project);
        document_.put("purpose", purpose);
        if (repository != null) {
            document_.put("repository", repository);
        }
        return document_;
    }
}
