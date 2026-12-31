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
 * A Start carried a parameter a task may not set. It may set rights, toolGrants, readLanded,
 * projectServices, task, project, repository, branch, from, prompt, agent, model, effort, minutes,
 * mode, maxTurns, parameters, dryRun and steps; whatever widens what the started task may reach,
 * hold or spend is the project file's or a person's. certifiedAhead, certificateMeantToEnd and
 * callerKey are not a task's to set: a child draws no key from a stock. Nor is display, the name a
 * person is shown.
 */
public final class ParameterNotAllowed extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<ParameterNotAllowed> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String parameter = members_.required("parameter", Shapes.TEXT);
                        if (!members_.sound() || parameter == null) {
                            return null;
                        }
                        return new ParameterNotAllowed(parameter);
                    });
    private final transient String parameter;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param parameter The member parameter.
     */
    public ParameterNotAllowed(final String parameter) {
        super("ParameterNotAllowed", ErrorKind.REFUSED.status(), parameters_(parameter));
        this.parameter = parameter;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final ParameterNotAllowed typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives parameter.
     *
     * @return The member parameter.
     */
    public String parameter() {
        return parameter;
    }

    private static Map<String, @Nullable Object> parameters_(final String parameter) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("parameter", parameter);
        return document_;
    }
}
