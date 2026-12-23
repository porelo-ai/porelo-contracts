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
 * The branch is no longer at the commit shown: nothing was pushed. now is where it stands; prepare
 * anew.
 */
public final class BranchMoved extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<BranchMoved> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String now = members_.required("now", Shapes.TEXT);
                        if (!members_.sound() || now == null) {
                            return null;
                        }
                        return new BranchMoved(now);
                    });
    private final transient String now;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param now The member now.
     */
    public BranchMoved(final String now) {
        super("BranchMoved", ErrorKind.CONFLICT.status(), parameters_(now));
        this.now = now;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final BranchMoved typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives now.
     *
     * @return The member now.
     */
    public String now() {
        return now;
    }

    private static Map<String, @Nullable Object> parameters_(final String now) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("now", now);
        return document_;
    }
}
