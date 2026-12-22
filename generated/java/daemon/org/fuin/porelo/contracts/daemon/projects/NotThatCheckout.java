package org.fuin.porelo.contracts.daemon.projects;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The checkout named is one of another repository: origin is its own address without a credential,
 * "" when it has none.
 */
public final class NotThatCheckout extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NotThatCheckout> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String checkout = members_.required("checkout", Shapes.TEXT);
                        final String origin = members_.required("origin", Shapes.TEXT);
                        if (!members_.sound() || checkout == null || origin == null) {
                            return null;
                        }
                        return new NotThatCheckout(checkout, origin);
                    });
    private final transient String checkout;
    private final transient String origin;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param checkout The member checkout.
     * @param origin The member origin.
     */
    public NotThatCheckout(final String checkout, final String origin) {
        super("NotThatCheckout", ErrorKind.INVALID.status(), parameters_(checkout, origin));
        this.checkout = checkout;
        this.origin = origin;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NotThatCheckout typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives checkout.
     *
     * @return The member checkout.
     */
    public String checkout() {
        return checkout;
    }

    /**
     * Gives origin.
     *
     * @return The member origin.
     */
    public String origin() {
        return origin;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String checkout, final String origin) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("checkout", checkout);
        document_.put("origin", origin);
        return document_;
    }
}
