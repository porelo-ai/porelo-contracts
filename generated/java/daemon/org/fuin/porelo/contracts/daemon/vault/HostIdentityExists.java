package org.fuin.porelo.contracts.daemon.vault;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The vault keeps another identity for this host: another organization key or host key, or a kept
 * repository dropped or changed. Nothing changed; keep it with replace at the person's word.
 */
public final class HostIdentityExists extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<HostIdentityExists> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String host = members_.required("host", Shapes.TEXT);
                        if (!members_.sound() || host == null) {
                            return null;
                        }
                        return new HostIdentityExists(host);
                    });
    private final transient String host;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param host The member host.
     */
    public HostIdentityExists(final String host) {
        super("HostIdentityExists", ErrorKind.CONFLICT.status(), parameters_(host));
        this.host = host;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final HostIdentityExists typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives host.
     *
     * @return The member host.
     */
    public String host() {
        return host;
    }

    private static Map<String, @Nullable Object> parameters_(final String host) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("host", host);
        return document_;
    }
}
