package org.fuin.porelo.contracts.daemon.taskfiles;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** The task holds no handed-in file of that name. */
public final class NoSuchFile extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoSuchFile> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        if (!members_.sound() || task == null || name == null) {
                            return null;
                        }
                        return new NoSuchFile(task, name);
                    });
    private final transient String task;
    private final transient String name;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param task The member task.
     * @param name The member name.
     */
    public NoSuchFile(final String task, final String name) {
        super("NoSuchFile", ErrorKind.UNKNOWN.status(), parameters_(task, name));
        this.task = task;
        this.name = name;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoSuchFile typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives name.
     *
     * @return The member name.
     */
    public String name() {
        return name;
    }

    private static Map<String, @Nullable Object> parameters_(final String task, final String name) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("task", task);
        document_.put("name", name);
        return document_;
    }
}
