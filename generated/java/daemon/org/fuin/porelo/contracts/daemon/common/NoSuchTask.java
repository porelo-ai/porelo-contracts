package org.fuin.porelo.contracts.daemon.common;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The name is not a task Porelo created.
 *
 * <p>An error rather than an empty-looking answer, deliberately. WorkHeld answers "readable: false"
 * for a task nobody could look inside, and a name that was never a task is not that - conflating
 * them would let a client's wrong argument arrive as a legitimate answer, which is the failure the
 * Backups documentation gap produced.
 */
public final class NoSuchTask extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoSuchTask> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        if (!members_.sound() || task == null) {
                            return null;
                        }
                        return new NoSuchTask(task);
                    });
    private final transient String task;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param task The member task.
     */
    public NoSuchTask(final String task) {
        super("NoSuchTask", ErrorKind.UNKNOWN.status(), parameters_(task));
        this.task = task;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoSuchTask typed = Shapes.read(SHAPE, answered.parameters()).value();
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
