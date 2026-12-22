package org.fuin.porelo.contracts.daemon.common;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** A Start or CanStart named ownPullRequest, and no pull request comes from the task's branch. */
public final class NoPullRequest extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoPullRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String branch = members_.required("branch", Shapes.TEXT);
                        if (!members_.sound() || branch == null) {
                            return null;
                        }
                        return new NoPullRequest(branch);
                    });
    private final transient String branch;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param branch The member branch.
     */
    public NoPullRequest(final String branch) {
        super("NoPullRequest", ErrorKind.UNKNOWN.status(), parameters_(branch));
        this.branch = branch;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoPullRequest typed = Shapes.read(SHAPE, answered.parameters()).value();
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

    private static Map<String, @Nullable Object> parameters_(final String branch) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("branch", branch);
        return document_;
    }
}
