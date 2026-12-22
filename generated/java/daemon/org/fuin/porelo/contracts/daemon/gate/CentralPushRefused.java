package org.fuin.porelo.contracts.daemon.gate;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The central write was refused. reason is central-refused or reconcile; branch is central/main for
 * reconciliation, otherwise empty. Merge and approve central/main in a task before trying again.
 */
public final class CentralPushRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<CentralPushRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String branch = members_.required("branch", Shapes.TEXT);
                        final List<String> pushed =
                                members_.required("pushed", Shapes.list(Shapes.TEXT));
                        final List<String> upToDate =
                                members_.required("upToDate", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || repository == null
                                || reason == null
                                || branch == null
                                || pushed == null
                                || upToDate == null) {
                            return null;
                        }
                        return new CentralPushRefused(repository, reason, branch, pushed, upToDate);
                    });
    private final transient String repository;
    private final transient String reason;
    private final transient String branch;
    private final transient List<String> pushed;
    private final transient List<String> upToDate;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param repository The member repository.
     * @param reason The member reason.
     * @param branch The member branch.
     * @param pushed The member pushed.
     * @param upToDate The member upToDate.
     */
    public CentralPushRefused(
            final String repository,
            final String reason,
            final String branch,
            final List<String> pushed,
            final List<String> upToDate) {
        super(
                "CentralPushRefused",
                ErrorKind.REFUSED.status(),
                parameters_(repository, reason, branch, pushed, upToDate));
        this.repository = repository;
        this.reason = reason;
        this.branch = branch;
        this.pushed = pushed;
        this.upToDate = upToDate;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final CentralPushRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives repository.
     *
     * @return The member repository.
     */
    public String repository() {
        return repository;
    }

    /**
     * Gives reason.
     *
     * @return The member reason.
     */
    public String reason() {
        return reason;
    }

    /**
     * Gives branch.
     *
     * @return The member branch.
     */
    public String branch() {
        return branch;
    }

    /**
     * Gives pushed.
     *
     * @return The member pushed.
     */
    public List<String> pushed() {
        return pushed;
    }

    /**
     * Gives upToDate.
     *
     * @return The member upToDate.
     */
    public List<String> upToDate() {
        return upToDate;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String repository,
            final String reason,
            final String branch,
            final List<String> pushed,
            final List<String> upToDate) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("repository", repository);
        document_.put("reason", reason);
        document_.put("branch", branch);
        document_.put("pushed", pushed);
        document_.put("upToDate", upToDate);
        return document_;
    }
}
