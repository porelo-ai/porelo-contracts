package org.fuin.porelo.contracts.daemon.taskcare;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * A rebuild depth this daemon does not know.
 *
 * <p>Refused rather than treated as the default: quietly doing the cheapest thing when somebody
 * asked for the most expensive is exactly the failure the depths exist to prevent.
 */
public final class UnknownRebuild extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<UnknownRebuild> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String rebuild = members_.required("rebuild", Shapes.TEXT);
                        if (!members_.sound() || rebuild == null) {
                            return null;
                        }
                        return new UnknownRebuild(rebuild);
                    });
    private final transient String rebuild;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param rebuild The member rebuild.
     */
    public UnknownRebuild(final String rebuild) {
        super("UnknownRebuild", ErrorKind.INVALID.status(), parameters_(rebuild));
        this.rebuild = rebuild;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final UnknownRebuild typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives rebuild.
     *
     * @return The member rebuild.
     */
    public String rebuild() {
        return rebuild;
    }

    private static Map<String, @Nullable Object> parameters_(final String rebuild) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("rebuild", rebuild);
        return document_;
    }
}
