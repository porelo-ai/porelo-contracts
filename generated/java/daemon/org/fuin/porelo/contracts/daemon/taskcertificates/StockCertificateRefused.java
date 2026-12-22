package org.fuin.porelo.contracts.daemon.taskcertificates;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * CertifyStock refused a certificate; name is the stock key's task name, reason says which check
 * failed.
 */
public final class StockCertificateRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<StockCertificateRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        if (!members_.sound() || name == null || reason == null) {
                            return null;
                        }
                        return new StockCertificateRefused(name, reason);
                    });
    private final transient String name;
    private final transient String reason;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param name The member name.
     * @param reason The member reason.
     */
    public StockCertificateRefused(final String name, final String reason) {
        super("StockCertificateRefused", ErrorKind.INVALID.status(), parameters_(name, reason));
        this.name = name;
        this.reason = reason;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final StockCertificateRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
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

    /**
     * Gives reason.
     *
     * @return The member reason.
     */
    public String reason() {
        return reason;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String name, final String reason) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("name", name);
        document_.put("reason", reason);
        return document_;
    }
}
