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
 * A start or run asked an agent of a task started without one (Start.noAgent); nothing was started.
 */
public final class NoAgent extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoAgent> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        if (!members_.sound() || task == null) {
                            return null;
                        }
                        return new NoAgent(task);
                    });
    private final transient String task;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param task The member task.
     */
    public NoAgent(final String task) {
        super("NoAgent", ErrorKind.CONFLICT.status(), parameters_(task));
        this.task = task;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoAgent typed = Shapes.read(SHAPE, answered.parameters()).value();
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

    private static Map<String, @Nullable Object> parameters_(final String task) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("task", task);
        return document_;
    }
}
