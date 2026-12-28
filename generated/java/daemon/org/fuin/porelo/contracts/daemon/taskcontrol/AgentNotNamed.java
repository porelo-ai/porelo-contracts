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

/** Several agents are installed and none was named; nothing was made. */
public final class AgentNotNamed extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<AgentNotNamed> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> agents =
                                members_.required("agents", Shapes.list(Shapes.TEXT));
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound() || agents == null || detail == null) {
                            return null;
                        }
                        return new AgentNotNamed(agents, detail);
                    });
    private final transient List<String> agents;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param agents Their names, as Agents reports them.
     * @param detail For a person.
     */
    public AgentNotNamed(final List<String> agents, final String detail) {
        super("AgentNotNamed", ErrorKind.INVALID.status(), parameters_(agents, detail));
        this.agents = agents;
        this.detail = detail;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final AgentNotNamed typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives agents.
     *
     * @return Their names, as Agents reports them.
     */
    public List<String> agents() {
        return agents;
    }

    /**
     * Gives detail.
     *
     * @return For a person.
     */
    public String detail() {
        return detail;
    }

    private static Map<String, @Nullable Object> parameters_(
            final List<String> agents, final String detail) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("agents", agents);
        document_.put("detail", detail);
        return document_;
    }
}
