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
 * The address does not hold the subtree's split commit or could not be asked; detail says which.
 */
public final class NotThatSource extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NotThatSource> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String address = members_.required("address", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound() || address == null || detail == null) {
                            return null;
                        }
                        return new NotThatSource(address, detail);
                    });
    private final transient String address;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param address The member address.
     * @param detail The member detail.
     */
    public NotThatSource(final String address, final String detail) {
        super("NotThatSource", ErrorKind.INVALID.status(), parameters_(address, detail));
        this.address = address;
        this.detail = detail;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NotThatSource typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives address.
     *
     * @return The member address.
     */
    public String address() {
        return address;
    }

    /**
     * Gives detail.
     *
     * @return The member detail.
     */
    public String detail() {
        return detail;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String address, final String detail) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("address", address);
        document_.put("detail", detail);
        return document_;
    }
}
