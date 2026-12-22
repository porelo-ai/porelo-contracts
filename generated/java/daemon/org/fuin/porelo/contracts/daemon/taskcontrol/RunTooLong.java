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
 * A Start asked for a longer run than 'mcp.minutes' allows; 'minutes' is what it asked for, or the
 * default it would get.
 */
public final class RunTooLong extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<RunTooLong> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long minutes = members_.required("minutes", Shapes.WHOLE);
                        final Long limit = members_.required("limit", Shapes.WHOLE);
                        if (!members_.sound() || minutes == null || limit == null) {
                            return null;
                        }
                        return new RunTooLong(minutes, limit);
                    });
    private final transient long minutes;
    private final transient long limit;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param minutes The member minutes.
     * @param limit The member limit.
     */
    public RunTooLong(final long minutes, final long limit) {
        super("RunTooLong", ErrorKind.REFUSED.status(), parameters_(minutes, limit));
        this.minutes = minutes;
        this.limit = limit;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final RunTooLong typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives minutes.
     *
     * @return The member minutes.
     */
    public long minutes() {
        return minutes;
    }

    /**
     * Gives limit.
     *
     * @return The member limit.
     */
    public long limit() {
        return limit;
    }

    private static Map<String, @Nullable Object> parameters_(final long minutes, final long limit) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("minutes", minutes);
        document_.put("limit", limit);
        return document_;
    }
}
