package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The forge refused the person's credential: expired, revoked, wrong, or without the scope it
 * needs.
 */
public final class ForgeCredentialRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<ForgeCredentialRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String host = members_.required("host", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound() || host == null || detail == null) {
                            return null;
                        }
                        return new ForgeCredentialRefused(host, detail);
                    });
    private final transient String host;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param host The forge's host.
     * @param detail For a person.
     */
    public ForgeCredentialRefused(final String host, final String detail) {
        super("ForgeCredentialRefused", ErrorKind.REFUSED.status(), parameters_(host, detail));
        this.host = host;
        this.detail = detail;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final ForgeCredentialRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives host.
     *
     * @return The forge's host.
     */
    public String host() {
        return host;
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
            final String host, final String detail) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("host", host);
        document_.put("detail", detail);
        return document_;
    }
}
