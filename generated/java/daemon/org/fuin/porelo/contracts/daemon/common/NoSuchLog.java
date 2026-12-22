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
 * The named log is not a file in that task's state directory. A log or a session recording that is
 * not there, is not the one a client's of names, or ends before the position a client holds, as
 * after a new run: the client starts again from Tail or Screen.
 */
public final class NoSuchLog extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoSuchLog> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String log = members_.required("log", Shapes.TEXT);
                        if (!members_.sound() || task == null || log == null) {
                            return null;
                        }
                        return new NoSuchLog(task, log);
                    });
    private final transient String task;
    private final transient String log;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param task The member task.
     * @param log The member log.
     */
    public NoSuchLog(final String task, final String log) {
        super("NoSuchLog", ErrorKind.UNKNOWN.status(), parameters_(task, log));
        this.task = task;
        this.log = log;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoSuchLog typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives log.
     *
     * @return The member log.
     */
    public String log() {
        return log;
    }

    private static Map<String, @Nullable Object> parameters_(final String task, final String log) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("task", task);
        document_.put("log", log);
        return document_;
    }
}
