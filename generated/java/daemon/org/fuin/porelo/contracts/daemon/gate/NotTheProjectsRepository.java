package org.fuin.porelo.contracts.daemon.gate;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The person's organization names another repository for the project: expected. No credential was
 * used.
 */
public final class NotTheProjectsRepository extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NotTheProjectsRepository> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String address = members_.required("address", Shapes.TEXT);
                        final String expected = members_.required("expected", Shapes.TEXT);
                        if (!members_.sound() || address == null || expected == null) {
                            return null;
                        }
                        return new NotTheProjectsRepository(address, expected);
                    });
    private final transient String address;
    private final transient String expected;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param address The member address.
     * @param expected The member expected.
     */
    public NotTheProjectsRepository(final String address, final String expected) {
        super(
                "NotTheProjectsRepository",
                ErrorKind.REFUSED.status(),
                parameters_(address, expected));
        this.address = address;
        this.expected = expected;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NotTheProjectsRepository typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives expected.
     *
     * @return The member expected.
     */
    public String expected() {
        return expected;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String address, final String expected) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("address", address);
        document_.put("expected", expected);
        return document_;
    }
}
