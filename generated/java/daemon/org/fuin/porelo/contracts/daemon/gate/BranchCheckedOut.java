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
 * The branch Approve would write, named in the request or not, is checked out in the checkout or in
 * one of its worktrees; checkout is the folder that has it. Nothing was written. Approve onto
 * another branch, or switch that folder to another one first.
 */
public final class BranchCheckedOut extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<BranchCheckedOut> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String branch = members_.required("branch", Shapes.TEXT);
                        final String checkout = members_.required("checkout", Shapes.TEXT);
                        if (!members_.sound() || branch == null || checkout == null) {
                            return null;
                        }
                        return new BranchCheckedOut(branch, checkout);
                    });
    private final transient String branch;
    private final transient String checkout;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param branch The member branch.
     * @param checkout The member checkout.
     */
    public BranchCheckedOut(final String branch, final String checkout) {
        super("BranchCheckedOut", ErrorKind.CONFLICT.status(), parameters_(branch, checkout));
        this.branch = branch;
        this.checkout = checkout;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final BranchCheckedOut typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives checkout.
     *
     * @return The member checkout.
     */
    public String checkout() {
        return checkout;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String branch, final String checkout) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("branch", branch);
        document_.put("checkout", checkout);
        return document_;
    }
}
