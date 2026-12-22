package org.fuin.porelo.contracts.daemon.taskreports;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The task keeps no draft of that number: never shown, pushed out, or gone with the task's records.
 */
public final class NoSuchDraft extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoSuchDraft> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final Long number = members_.required("number", Shapes.WHOLE);
                        if (!members_.sound() || task == null || number == null) {
                            return null;
                        }
                        return new NoSuchDraft(task, number);
                    });
    private final transient String task;
    private final transient long number;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param task The member task.
     * @param number The member number.
     */
    public NoSuchDraft(final String task, final long number) {
        super("NoSuchDraft", ErrorKind.UNKNOWN.status(), parameters_(task, number));
        this.task = task;
        this.number = number;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoSuchDraft typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives number.
     *
     * @return The member number.
     */
    public long number() {
        return number;
    }

    private static Map<String, @Nullable Object> parameters_(final String task, final long number) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("task", task);
        document_.put("number", number);
        return document_;
    }
}
