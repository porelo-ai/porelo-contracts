package org.fuin.porelo.contracts.daemon.common;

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
 * Start refuses a repository reached over ssh at a host this machine never met, before anything is
 * made: CanStart answers the same as UNKNOWN_HOST_KEY. detail says what to do.
 */
public final class UnknownHostKey extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<UnknownHostKey> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String host = members_.required("host", Shapes.TEXT);
                        final List<HostKey> hostKeys =
                                members_.required("hostKeys", Shapes.list(HostKey.SHAPE));
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || host == null
                                || hostKeys == null
                                || detail == null) {
                            return null;
                        }
                        return new UnknownHostKey(host, hostKeys, detail);
                    });
    private final transient String host;
    private final transient List<HostKey> hostKeys;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param host The member host.
     * @param hostKeys The member hostKeys.
     * @param detail The member detail.
     */
    public UnknownHostKey(final String host, final List<HostKey> hostKeys, final String detail) {
        super("UnknownHostKey", ErrorKind.CONFLICT.status(), parameters_(host, hostKeys, detail));
        this.host = host;
        this.hostKeys = hostKeys;
        this.detail = detail;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final UnknownHostKey typed = Shapes.read(SHAPE, answered.parameters()).value();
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

    /**
     * Gives hostKeys.
     *
     * @return The member hostKeys.
     */
    public List<HostKey> hostKeys() {
        return hostKeys;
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
            final String host, final List<HostKey> hostKeys, final String detail) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("host", host);
        document_.put("hostKeys", Shapes.each(hostKeys, each1 -> each1.toDocument()));
        document_.put("detail", detail);
        return document_;
    }
}
