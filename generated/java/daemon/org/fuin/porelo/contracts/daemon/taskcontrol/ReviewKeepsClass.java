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
 * The task that reviews the pull request has another class than StartReview's online asks for, and
 * a task keeps its class; nothing was made or started. Naming its class runs it again, where
 * securityClass has one; a review of the other class needs it removed first.
 */
public final class ReviewKeepsClass extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<ReviewKeepsClass> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String securityClass =
                                members_.required("securityClass", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || task == null
                                || securityClass == null
                                || detail == null) {
                            return null;
                        }
                        return new ReviewKeepsClass(task, securityClass, detail);
                    });
    private final transient String task;
    private final transient String securityClass;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param task The task's name.
     * @param securityClass The class it has: guarded or online, or "" when it cannot be read. A
     *     task without a readable class runs again under neither value of online.
     * @param detail For a person.
     */
    public ReviewKeepsClass(final String task, final String securityClass, final String detail) {
        super(
                "ReviewKeepsClass",
                ErrorKind.CONFLICT.status(),
                parameters_(task, securityClass, detail));
        this.task = task;
        this.securityClass = securityClass;
        this.detail = detail;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final ReviewKeepsClass typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives securityClass.
     *
     * @return The class it has: guarded or online, or "" when it cannot be read. A task without a
     *     readable class runs again under neither value of online.
     */
    public String securityClass() {
        return securityClass;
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
            final String task, final String securityClass, final String detail) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("task", task);
        document_.put("securityClass", securityClass);
        document_.put("detail", detail);
        return document_;
    }
}
