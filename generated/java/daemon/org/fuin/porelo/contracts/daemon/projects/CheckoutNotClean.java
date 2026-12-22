package org.fuin.porelo.contracts.daemon.projects;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * PullSubtrees changes nothing while the checkout holds work that is not committed; files names it.
 */
public final class CheckoutNotClean extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<CheckoutNotClean> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String checkout = members_.required("checkout", Shapes.TEXT);
                        final List<String> files =
                                members_.required("files", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || checkout == null || files == null) {
                            return null;
                        }
                        return new CheckoutNotClean(checkout, files);
                    });
    private final transient String checkout;
    private final transient List<String> files;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param checkout The member checkout.
     * @param files The member files.
     */
    public CheckoutNotClean(final String checkout, final List<String> files) {
        super("CheckoutNotClean", ErrorKind.CONFLICT.status(), parameters_(checkout, files));
        this.checkout = checkout;
        this.files = files;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final CheckoutNotClean typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives files.
     *
     * @return The member files.
     */
    public List<String> files() {
        return files;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String checkout, final List<String> files) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("checkout", checkout);
        document_.put("files", files);
        return document_;
    }
}
