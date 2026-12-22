package org.fuin.porelo.contracts.daemon.projects;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * Tasks of 'default' still work on the repository, by container name; it stays in 'default' until
 * they are removed.
 */
public final class DefaultRepositoryInUse extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<DefaultRepositoryInUse> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final List<String> tasks =
                                members_.required("tasks", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || name == null || tasks == null) {
                            return null;
                        }
                        return new DefaultRepositoryInUse(name, tasks);
                    });
    private final transient String name;
    private final transient List<String> tasks;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param name The member name.
     * @param tasks The member tasks.
     */
    public DefaultRepositoryInUse(final String name, final List<String> tasks) {
        super("DefaultRepositoryInUse", ErrorKind.CONFLICT.status(), parameters_(name, tasks));
        this.name = name;
        this.tasks = tasks;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final DefaultRepositoryInUse typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives name.
     *
     * @return The member name.
     */
    public String name() {
        return name;
    }

    /**
     * Gives tasks.
     *
     * @return The member tasks.
     */
    public List<String> tasks() {
        return tasks;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String name, final List<String> tasks) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("name", name);
        document_.put("tasks", tasks);
        return document_;
    }
}
