package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** A Start asked for another mode than UNATTENDED; 'mode' is what it asked for. */
public final class UnattendedOnly extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<UnattendedOnly> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String mode = members_.required("mode", Shapes.TEXT);
                        if (!members_.sound() || mode == null) {
                            return null;
                        }
                        return new UnattendedOnly(mode);
                    });
    private final transient String mode;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param mode The member mode.
     */
    public UnattendedOnly(final String mode) {
        super("UnattendedOnly", ErrorKind.REFUSED.status(), parameters_(mode));
        this.mode = mode;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final UnattendedOnly typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives mode.
     *
     * @return The member mode.
     */
    public String mode() {
        return mode;
    }

    private static Map<String, @Nullable Object> parameters_(final String mode) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("mode", mode);
        return document_;
    }
}
