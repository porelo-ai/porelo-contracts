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
 * What waits is larger than Porelo reads for a review, so no part of it is shown; ReviewTooLarge is
 * a push that was read, but whose file list, commits and log alone do not fit one message. Review,
 * ReviewPage, Approve and PendingBundle answer it, and the push still waits: Pending goes on
 * listing it. name is the push, commit what waits under it, and limit the most that is read, in
 * bytes: for a person to read, never to compute with.
 */
public final class PushTooLarge extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<PushTooLarge> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String commit = members_.required("commit", Shapes.TEXT);
                        final Long limit = members_.required("limit", Shapes.WHOLE);
                        if (!members_.sound() || name == null || commit == null || limit == null) {
                            return null;
                        }
                        return new PushTooLarge(name, commit, limit);
                    });
    private final transient String name;
    private final transient String commit;
    private final transient long limit;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param name The member name.
     * @param commit The member commit.
     * @param limit The member limit.
     */
    public PushTooLarge(final String name, final String commit, final long limit) {
        super("PushTooLarge", ErrorKind.REFUSED.status(), parameters_(name, commit, limit));
        this.name = name;
        this.commit = commit;
        this.limit = limit;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final PushTooLarge typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives name.
     *
     * @return The member name.
     */
    public String name() {
        return name;
    }

    /**
     * Gives commit.
     *
     * @return The member commit.
     */
    public String commit() {
        return commit;
    }

    /**
     * Gives limit.
     *
     * @return The member limit.
     */
    public long limit() {
        return limit;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String name, final String commit, final long limit) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("name", name);
        document_.put("commit", commit);
        document_.put("limit", limit);
        return document_;
    }
}
