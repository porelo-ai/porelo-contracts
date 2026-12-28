package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** The folder is no checkout of a repository, or is not there. */
public final class NotACheckout extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NotACheckout> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String checkout = members_.required("checkout", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound() || checkout == null || detail == null) {
                            return null;
                        }
                        return new NotACheckout(checkout, detail);
                    });
    private final transient String checkout;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param checkout The path as it was given.
     * @param detail For a person.
     */
    public NotACheckout(final String checkout, final String detail) {
        super("NotACheckout", ErrorKind.INVALID.status(), parameters_(checkout, detail));
        this.checkout = checkout;
        this.detail = detail;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NotACheckout typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives checkout.
     *
     * @return The path as it was given.
     */
    public String checkout() {
        return checkout;
    }

    /**
     * Gives detail.
     *
     * @return For a person.
     */
    public String detail() {
        return detail;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String checkout, final String detail) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("checkout", checkout);
        document_.put("detail", detail);
        return document_;
    }
}
