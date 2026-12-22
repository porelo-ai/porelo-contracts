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
 * A Start bringing a task back named another agent or model than the task was made with; 'agent'
 * and 'model' are the task's own, "" for the agent's default model.
 */
public final class MadeWithAnother extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<MadeWithAnother> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String task = members_.required("task", Shapes.TEXT);
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String model = members_.required("model", Shapes.TEXT);
                        if (!members_.sound() || task == null || agent == null || model == null) {
                            return null;
                        }
                        return new MadeWithAnother(task, agent, model);
                    });
    private final transient String task;
    private final transient String agent;
    private final transient String model;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param task The member task.
     * @param agent The member agent.
     * @param model The member model.
     */
    public MadeWithAnother(final String task, final String agent, final String model) {
        super("MadeWithAnother", ErrorKind.CONFLICT.status(), parameters_(task, agent, model));
        this.task = task;
        this.agent = agent;
        this.model = model;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final MadeWithAnother typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives agent.
     *
     * @return The member agent.
     */
    public String agent() {
        return agent;
    }

    /**
     * Gives model.
     *
     * @return The member model.
     */
    public String model() {
        return model;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String task, final String agent, final String model) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("task", task);
        document_.put("agent", agent);
        document_.put("model", model);
        return document_;
    }
}
