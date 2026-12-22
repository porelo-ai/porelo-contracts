package org.fuin.porelo.contracts.daemon.gate;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * No approval was attempted. waiting is the full commit that waits now and could be forwarded; a
 * name nothing waits under, or a gate that forwards nothing, is refused as Failed instead, with
 * what does wait. Review that revision before making a new authenticated Approve call with its
 * commit. SARIF verdicts, suppressions, baselines and empty findings never authorize forwarding.
 */
public final class CommitNotNamed extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<CommitNotNamed> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String waiting = members_.required("waiting", Shapes.TEXT);
                        if (!members_.sound() || name == null || waiting == null) {
                            return null;
                        }
                        return new CommitNotNamed(name, waiting);
                    });
    private final transient String name;
    private final transient String waiting;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param name The member name.
     * @param waiting The member waiting.
     */
    public CommitNotNamed(final String name, final String waiting) {
        super("CommitNotNamed", ErrorKind.INVALID.status(), parameters_(name, waiting));
        this.name = name;
        this.waiting = waiting;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final CommitNotNamed typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives waiting.
     *
     * @return The member waiting.
     */
    public String waiting() {
        return waiting;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String name, final String waiting) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("name", name);
        document_.put("waiting", waiting);
        return document_;
    }
}
