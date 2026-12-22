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
 * The agent's selected model credential is missing. No task, hooks or helpers were made; no
 * upstream probe or token purchase ran. running names this agent's sign-in, when one runs; it is ""
 * while that sign-in is being prepared and has no container name yet.
 */
public final class SignInNeeded extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<SignInNeeded> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String running = members_.optional("running", Shapes.TEXT);
                        if (!members_.sound() || agent == null) {
                            return null;
                        }
                        return new SignInNeeded(agent, running);
                    });
    private final transient String agent;
    private final transient @Nullable String running;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param agent The member agent.
     * @param running The member running.
     */
    public SignInNeeded(final String agent, final @Nullable String running) {
        super("SignInNeeded", ErrorKind.CONFLICT.status(), parameters_(agent, running));
        this.agent = agent;
        this.running = running;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final SignInNeeded typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives running.
     *
     * @return The member running.
     */
    public @Nullable String running() {
        return running;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String agent, final @Nullable String running) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("agent", agent);
        if (running != null) {
            document_.put("running", running);
        }
        return document_;
    }
}
