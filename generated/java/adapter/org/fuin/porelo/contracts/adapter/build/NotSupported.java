package org.fuin.porelo.contracts.adapter.build;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The adapter does not serve the function the call needs; function names it as Describe spells it.
 * Answered before any request to the forge.
 */
public final class NotSupported extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NotSupported> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String function = members_.required("function", Shapes.TEXT);
                        if (!members_.sound() || function == null) {
                            return null;
                        }
                        return new NotSupported(function);
                    });
    private final transient String function;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param function The member function.
     */
    public NotSupported(final String function) {
        super("NotSupported", ErrorKind.NOT_SUPPORTED.status(), parameters_(function));
        this.function = function;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NotSupported typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives function.
     *
     * @return The member function.
     */
    public String function() {
        return function;
    }

    private static Map<String, @Nullable Object> parameters_(final String function) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("function", function);
        return document_;
    }
}
