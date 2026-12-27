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
 * Approve's branch, porelo/&lt;task&gt; or one in a checkout, holds work the reviewed commit did
 * not grow from - such as earlier work of a task whose name came back: nothing was pushed. 'at' is
 * the commit the branch holds. Approve onto another branch, such as the next free
 * '&lt;branch&gt;-2'; never a force over it, since it can be somebody's reviewed work.
 */
public final class BranchExists extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<BranchExists> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String branch = members_.required("branch", Shapes.TEXT);
                        final String at = members_.required("at", Shapes.TEXT);
                        if (!members_.sound() || branch == null || at == null) {
                            return null;
                        }
                        return new BranchExists(branch, at);
                    });
    private final transient String branch;
    private final transient String at;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param branch The member branch.
     * @param at The member at.
     */
    public BranchExists(final String branch, final String at) {
        super("BranchExists", ErrorKind.CONFLICT.status(), parameters_(branch, at));
        this.branch = branch;
        this.at = at;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final BranchExists typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives at.
     *
     * @return The member at.
     */
    public String at() {
        return at;
    }

    private static Map<String, @Nullable Object> parameters_(final String branch, final String at) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("branch", branch);
        document_.put("at", at);
        return document_;
    }
}
