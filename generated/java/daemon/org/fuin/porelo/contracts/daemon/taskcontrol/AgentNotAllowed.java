package org.fuin.porelo.contracts.daemon.taskcontrol;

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
 * A Start named an agent, or a model of it, that 'mcp.agents' does not allow, or named no agent.
 * 'model' is "" for none; 'allowed' names each allowed agent, as agent:model where its models are
 * listed.
 */
public final class AgentNotAllowed extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<AgentNotAllowed> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String model = members_.required("model", Shapes.TEXT);
                        final List<String> allowed =
                                members_.required("allowed", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || agent == null
                                || model == null
                                || allowed == null) {
                            return null;
                        }
                        return new AgentNotAllowed(agent, model, allowed);
                    });
    private final transient String agent;
    private final transient String model;
    private final transient List<String> allowed;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param agent The member agent.
     * @param model The member model.
     * @param allowed The member allowed.
     */
    public AgentNotAllowed(final String agent, final String model, final List<String> allowed) {
        super("AgentNotAllowed", ErrorKind.REFUSED.status(), parameters_(agent, model, allowed));
        this.agent = agent;
        this.model = model;
        this.allowed = allowed;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final AgentNotAllowed typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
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

    /**
     * Gives allowed.
     *
     * @return The member allowed.
     */
    public List<String> allowed() {
        return allowed;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String agent, final String model, final List<String> allowed) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("agent", agent);
        document_.put("model", model);
        document_.put("allowed", allowed);
        return document_;
    }
}
