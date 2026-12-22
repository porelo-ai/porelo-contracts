package org.fuin.porelo.contracts.daemon.projects;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** The reading named is no longer kept: ask anew without it. */
public final class ForgeReadingGone extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<ForgeReadingGone> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String reading = members_.required("reading", Shapes.TEXT);
                        if (!members_.sound() || reading == null) {
                            return null;
                        }
                        return new ForgeReadingGone(reading);
                    });
    private final transient String reading;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param reading The member reading.
     */
    public ForgeReadingGone(final String reading) {
        super("ForgeReadingGone", ErrorKind.UNKNOWN.status(), parameters_(reading));
        this.reading = reading;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final ForgeReadingGone typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives reading.
     *
     * @return The member reading.
     */
    public String reading() {
        return reading;
    }

    private static Map<String, @Nullable Object> parameters_(final String reading) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("reading", reading);
        return document_;
    }
}
