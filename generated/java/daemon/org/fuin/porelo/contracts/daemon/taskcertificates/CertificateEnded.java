package org.fuin.porelo.contracts.daemon.taskcertificates;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** SignFor's task holds a certificate that is no longer valid; 'ended' is its end, ISO-8601 UTC. */
public final class CertificateEnded extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<CertificateEnded> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String principal = members_.required("principal", Shapes.TEXT);
                        final String ended = members_.required("ended", Shapes.TEXT);
                        if (!members_.sound() || principal == null || ended == null) {
                            return null;
                        }
                        return new CertificateEnded(principal, ended);
                    });
    private final transient String principal;
    private final transient String ended;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param principal The member principal.
     * @param ended The member ended.
     */
    public CertificateEnded(final String principal, final String ended) {
        super("CertificateEnded", ErrorKind.REFUSED.status(), parameters_(principal, ended));
        this.principal = principal;
        this.ended = ended;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final CertificateEnded typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives principal.
     *
     * @return The member principal.
     */
    public String principal() {
        return principal;
    }

    /**
     * Gives ended.
     *
     * @return The member ended.
     */
    public String ended() {
        return ended;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String principal, final String ended) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("principal", principal);
        document_.put("ended", ended);
        return document_;
    }
}
