package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** The agent of the task that reviews the pull request works now; nothing was started. */
public final class ReviewWorking extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<ReviewWorking> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound() || task == null || detail == null) {
                            return null;
                        }
                        return new ReviewWorking(task, detail);
                    });
    private final transient String task;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param task The task's name.
     * @param detail For a person.
     */
    public ReviewWorking(final String task, final String detail) {
        super("ReviewWorking", ErrorKind.CONFLICT.status(), parameters_(task, detail));
        this.task = task;
        this.detail = detail;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final ReviewWorking typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives task.
     *
     * @return The task's name.
     */
    public String task() {
        return task;
    }

    /**
     * Gives detail.
     *
     * @return For a person.
     */
    public String detail() {
        return detail;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String task, final String detail) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("task", task);
        document_.put("detail", detail);
        return document_;
    }
}
