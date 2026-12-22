package org.fuin.porelo.contracts.daemon.common;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The name is not a destination declared on this machine. From Destination, 'name' is the
 * destination asked for. From Start, it is the CREDENTIAL whose destination is not declared - the
 * entry the project or the run named, which is what the person corrects - and never the
 * destination's name.
 */
public final class NoSuchDestination extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoSuchDestination> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        if (!members_.sound() || name == null) {
                            return null;
                        }
                        return new NoSuchDestination(name);
                    });
    private final transient String name;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param name The member name.
     */
    public NoSuchDestination(final String name) {
        super("NoSuchDestination", ErrorKind.UNKNOWN.status(), parameters_(name));
        this.name = name;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoSuchDestination typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives name.
     *
     * @return The member name.
     */
    public String name() {
        return name;
    }

    private static Map<String, @Nullable Object> parameters_(final String name) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("name", name);
        return document_;
    }
}
