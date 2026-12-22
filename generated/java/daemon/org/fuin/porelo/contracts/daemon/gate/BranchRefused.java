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
 * Approve named a branch the project's branch.pattern does not accept, so the forge's rules would
 * not cover it: nothing was pushed. Name one the pattern accepts, or none for the task's own.
 */
public final class BranchRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<BranchRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String branch = members_.required("branch", Shapes.TEXT);
                        final String pattern = members_.required("pattern", Shapes.TEXT);
                        if (!members_.sound() || branch == null || pattern == null) {
                            return null;
                        }
                        return new BranchRefused(branch, pattern);
                    });
    private final transient String branch;
    private final transient String pattern;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param branch The member branch.
     * @param pattern The member pattern.
     */
    public BranchRefused(final String branch, final String pattern) {
        super("BranchRefused", ErrorKind.INVALID.status(), parameters_(branch, pattern));
        this.branch = branch;
        this.pattern = pattern;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final BranchRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives pattern.
     *
     * @return The member pattern.
     */
    public String pattern() {
        return pattern;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String branch, final String pattern) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("branch", branch);
        document_.put("pattern", pattern);
        return document_;
    }
}
