package org.fuin.porelo.contracts.daemon.taskfiles;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The daemon holds no such copy for this task and path any more: begin anew, without copy and at
 * offset 0.
 */
public final class CopyGone extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<CopyGone> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String copy = members_.required("copy", Shapes.TEXT);
                        if (!members_.sound() || copy == null) {
                            return null;
                        }
                        return new CopyGone(copy);
                    });
    private final transient String copy;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param copy The member copy.
     */
    public CopyGone(final String copy) {
        super("CopyGone", ErrorKind.CONFLICT.status(), parameters_(copy));
        this.copy = copy;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final CopyGone typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives copy.
     *
     * @return The member copy.
     */
    public String copy() {
        return copy;
    }

    private static Map<String, @Nullable Object> parameters_(final String copy) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("copy", copy);
        return document_;
    }
}
