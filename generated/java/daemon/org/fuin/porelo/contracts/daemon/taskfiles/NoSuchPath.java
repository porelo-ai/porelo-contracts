package org.fuin.porelo.contracts.daemon.taskfiles;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** Nothing stands at that path in the task, or a link there leads nowhere. */
public final class NoSuchPath extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoSuchPath> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String path = members_.required("path", Shapes.TEXT);
                        if (!members_.sound() || task == null || path == null) {
                            return null;
                        }
                        return new NoSuchPath(task, path);
                    });
    private final transient String task;
    private final transient String path;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param task The member task.
     * @param path The member path.
     */
    public NoSuchPath(final String task, final String path) {
        super("NoSuchPath", ErrorKind.UNKNOWN.status(), parameters_(task, path));
        this.task = task;
        this.path = path;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoSuchPath typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives path.
     *
     * @return The member path.
     */
    public String path() {
        return path;
    }

    private static Map<String, @Nullable Object> parameters_(final String task, final String path) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("task", task);
        document_.put("path", path);
        return document_;
    }
}
