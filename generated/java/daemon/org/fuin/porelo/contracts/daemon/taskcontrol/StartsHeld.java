package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.daemon.common.StartsHold;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The account's unattended starts are held back; 'holds' names what holds them. Nothing was
 * started.
 */
public final class StartsHeld extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<StartsHeld> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<StartsHold> holds =
                                members_.required("holds", Shapes.list(StartsHold.SHAPE));
                        if (!members_.sound() || holds == null) {
                            return null;
                        }
                        return new StartsHeld(holds);
                    });
    private final transient List<StartsHold> holds;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param holds The member holds.
     */
    public StartsHeld(final List<StartsHold> holds) {
        super("StartsHeld", ErrorKind.CONFLICT.status(), parameters_(holds));
        this.holds = holds;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final StartsHeld typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives holds.
     *
     * @return The member holds.
     */
    public List<StartsHold> holds() {
        return holds;
    }

    private static Map<String, @Nullable Object> parameters_(final List<StartsHold> holds) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("holds", Shapes.each(holds, each1 -> each1.toDocument()));
        return document_;
    }
}
