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
 * The preparation is not known: it was used, its 30 minutes are over, or the daemon started anew.
 * Prepare anew.
 */
public final class PreparationGone extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<PreparationGone> SHAPE =
            Shapes.object(
                    members_ -> {
                        if (!members_.sound()) {
                            return null;
                        }
                        return new PreparationGone();
                    });

    /** Makes the error, for a handler to throw. */
    public PreparationGone() {
        super("PreparationGone", ErrorKind.UNKNOWN.status(), parameters_());
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final PreparationGone typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    private static Map<String, @Nullable Object> parameters_() {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        return document_;
    }
}
