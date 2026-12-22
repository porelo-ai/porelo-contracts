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
 * A Start's callerKey names a task of the project already: task is that task's container name,
 * startedAt its start (ISO-8601 UTC), ended whether it has ended or was removed. Nothing was made
 * and no key left a stock.
 */
public final class CallerKeyUsed extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<CallerKeyUsed> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String startedAt = members_.required("startedAt", Shapes.TEXT);
                        final Boolean ended = members_.required("ended", Shapes.TRUTH);
                        if (!members_.sound()
                                || task == null
                                || startedAt == null
                                || ended == null) {
                            return null;
                        }
                        return new CallerKeyUsed(task, startedAt, ended);
                    });
    private final transient String task;
    private final transient String startedAt;
    private final transient boolean ended;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param task The member task.
     * @param startedAt The member startedAt.
     * @param ended The member ended.
     */
    public CallerKeyUsed(final String task, final String startedAt, final boolean ended) {
        super("CallerKeyUsed", ErrorKind.CONFLICT.status(), parameters_(task, startedAt, ended));
        this.task = task;
        this.startedAt = startedAt;
        this.ended = ended;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final CallerKeyUsed typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives startedAt.
     *
     * @return The member startedAt.
     */
    public String startedAt() {
        return startedAt;
    }

    /**
     * Gives ended.
     *
     * @return The member ended.
     */
    public boolean ended() {
        return ended;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String task, final String startedAt, final boolean ended) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("task", task);
        document_.put("startedAt", startedAt);
        document_.put("ended", ended);
        return document_;
    }
}
