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
 * A Stop, a Start bringing a task back, or another call naming a task, named a task the caller did
 * not start, or none; any call but Stop may also name the caller itself. 'parent' is the task that
 * did, "" for one a person started or none.
 */
public final class NotItsOwn extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NotItsOwn> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String parent = members_.required("parent", Shapes.TEXT);
                        if (!members_.sound() || task == null || parent == null) {
                            return null;
                        }
                        return new NotItsOwn(task, parent);
                    });
    private final transient String task;
    private final transient String parent;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param task The member task.
     * @param parent The member parent.
     */
    public NotItsOwn(final String task, final String parent) {
        super("NotItsOwn", ErrorKind.REFUSED.status(), parameters_(task, parent));
        this.task = task;
        this.parent = parent;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NotItsOwn typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives parent.
     *
     * @return The member parent.
     */
    public String parent() {
        return parent;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String task, final String parent) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("task", task);
        document_.put("parent", parent);
        return document_;
    }
}
