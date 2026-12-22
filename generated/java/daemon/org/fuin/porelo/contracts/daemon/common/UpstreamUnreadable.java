package org.fuin.porelo.contracts.daemon.common;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * Start refuses a repository whose upstream cannot be read when there is no mirror yet to start
 * from, before anything is made: CanStart answers the same as UPSTREAM_&lt;cause&gt;. 'cause' is
 * KEY_REFUSED, NOT_FOUND, UNREACHABLE or UNREADABLE, or UNKNOWN_HOST_KEY for a host whose key
 * changed since it was trusted; 'fix' is the command that helps, or "".
 */
public final class UpstreamUnreadable extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<UpstreamUnreadable> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String cause = members_.required("cause", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        final String fix = members_.required("fix", Shapes.TEXT);
                        if (!members_.sound() || cause == null || detail == null || fix == null) {
                            return null;
                        }
                        return new UpstreamUnreadable(cause, detail, fix);
                    });
    private final transient String cause;
    private final transient String detail;
    private final transient String fix;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param cause The member cause.
     * @param detail The member detail.
     * @param fix The member fix.
     */
    public UpstreamUnreadable(final String cause, final String detail, final String fix) {
        super(
                "UpstreamUnreadable",
                ErrorKind.UNAVAILABLE.status(),
                parameters_(cause, detail, fix));
        this.cause = cause;
        this.detail = detail;
        this.fix = fix;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final UpstreamUnreadable typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives cause.
     *
     * @return The member cause.
     */
    public String cause() {
        return cause;
    }

    /**
     * Gives detail.
     *
     * @return The member detail.
     */
    public String detail() {
        return detail;
    }

    /**
     * Gives fix.
     *
     * @return The member fix.
     */
    public String fix() {
        return fix;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String cause, final String detail, final String fix) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("cause", cause);
        document_.put("detail", detail);
        document_.put("fix", fix);
        return document_;
    }
}
