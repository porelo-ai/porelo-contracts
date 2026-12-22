package org.fuin.porelo.contracts.daemon.projects;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** No checkout of this machine is at that path. */
public final class NoSuchCheckout extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoSuchCheckout> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String checkout = members_.required("checkout", Shapes.TEXT);
                        if (!members_.sound() || checkout == null) {
                            return null;
                        }
                        return new NoSuchCheckout(checkout);
                    });
    private final transient String checkout;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param checkout The member checkout.
     */
    public NoSuchCheckout(final String checkout) {
        super("NoSuchCheckout", ErrorKind.UNKNOWN.status(), parameters_(checkout));
        this.checkout = checkout;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoSuchCheckout typed = Shapes.read(SHAPE, answered.parameters()).value();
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

    private static Map<String, @Nullable Object> parameters_(final String checkout) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("checkout", checkout);
        return document_;
    }
}
