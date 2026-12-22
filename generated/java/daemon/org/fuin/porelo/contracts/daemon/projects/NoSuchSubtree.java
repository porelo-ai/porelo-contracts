package org.fuin.porelo.contracts.daemon.projects;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** The checkout has no subtree in that directory. */
public final class NoSuchSubtree extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoSuchSubtree> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String checkout = members_.required("checkout", Shapes.TEXT);
                        final String directory = members_.required("directory", Shapes.TEXT);
                        if (!members_.sound() || checkout == null || directory == null) {
                            return null;
                        }
                        return new NoSuchSubtree(checkout, directory);
                    });
    private final transient String checkout;
    private final transient String directory;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param checkout The member checkout.
     * @param directory The member directory.
     */
    public NoSuchSubtree(final String checkout, final String directory) {
        super("NoSuchSubtree", ErrorKind.UNKNOWN.status(), parameters_(checkout, directory));
        this.checkout = checkout;
        this.directory = directory;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoSuchSubtree typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives directory.
     *
     * @return The member directory.
     */
    public String directory() {
        return directory;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String checkout, final String directory) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("checkout", checkout);
        document_.put("directory", directory);
        return document_;
    }
}
