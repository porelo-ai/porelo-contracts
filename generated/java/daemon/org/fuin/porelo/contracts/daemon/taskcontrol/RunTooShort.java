package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** A Start asked for a run of less than a minute; 'minutes' is what it asked for. */
public final class RunTooShort extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<RunTooShort> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long minutes = members_.required("minutes", Shapes.WHOLE);
                        if (!members_.sound() || minutes == null) {
                            return null;
                        }
                        return new RunTooShort(minutes);
                    });
    private final transient long minutes;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param minutes The member minutes.
     */
    public RunTooShort(final long minutes) {
        super("RunTooShort", ErrorKind.INVALID.status(), parameters_(minutes));
        this.minutes = minutes;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final RunTooShort typed = Shapes.read(SHAPE, answered.parameters()).value();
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

    private static Map<String, @Nullable Object> parameters_(final long minutes) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("minutes", minutes);
        return document_;
    }
}
