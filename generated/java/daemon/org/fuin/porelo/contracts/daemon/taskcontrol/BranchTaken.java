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
 * Start of a task whose branch at the forge another task of the project's repository holds on this
 * machine, in every class; or of an online task whose project's branch.pattern matches the
 * upstream's default branch, or when the upstream could not be asked; or, outside 'default', of an
 * online task whose branch the upstream holds already: nothing was created. In 'default' an online
 * task goes on from such a branch, and its work only fast-forwards it. 'task' is the task's name as
 * Start settled it; 'detail' says which; name another branch with Start's 'branch' or other values.
 */
public final class BranchTaken extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<BranchTaken> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String branch = members_.required("branch", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound() || task == null || branch == null || detail == null) {
                            return null;
                        }
                        return new BranchTaken(task, branch, detail);
                    });
    private final transient String task;
    private final transient String branch;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param task The member task.
     * @param branch The member branch.
     * @param detail The member detail.
     */
    public BranchTaken(final String task, final String branch, final String detail) {
        super("BranchTaken", ErrorKind.CONFLICT.status(), parameters_(task, branch, detail));
        this.task = task;
        this.branch = branch;
        this.detail = detail;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final BranchTaken typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives task.
     *
     * @return The member task.
     */
    public String task() {
        return task;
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
     * Gives detail.
     *
     * @return The member detail.
     */
    public String detail() {
        return detail;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String task, final String branch, final String detail) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("task", task);
        document_.put("branch", branch);
        document_.put("detail", detail);
        return document_;
    }
}
