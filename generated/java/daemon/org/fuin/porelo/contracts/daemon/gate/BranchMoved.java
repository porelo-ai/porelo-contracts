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
 * The branch at the forge no longer stands where it did: nothing was pushed. now is the commit it
 * stands at. SignedMergeMake answers it when branch is no longer at the commit shown: prepare anew.
 * Approve answers it for a branch that existed before the task, or a pull request's, that no longer
 * stands where the work grew from: the work has to be brought up to date first, and no other name
 * is offered for it.
 */
public final class BranchMoved extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<BranchMoved> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String branch = members_.required("branch", Shapes.TEXT);
                        final String now = members_.required("now", Shapes.TEXT);
                        if (!members_.sound() || branch == null || now == null) {
                            return null;
                        }
                        return new BranchMoved(branch, now);
                    });
    private final transient String branch;
    private final transient String now;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param branch The member branch.
     * @param now The member now.
     */
    public BranchMoved(final String branch, final String now) {
        super("BranchMoved", ErrorKind.CONFLICT.status(), parameters_(branch, now));
        this.branch = branch;
        this.now = now;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final BranchMoved typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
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
     * Gives now.
     *
     * @return The member now.
     */
    public String now() {
        return now;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String branch, final String now) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("branch", branch);
        document_.put("now", now);
        return document_;
    }
}
