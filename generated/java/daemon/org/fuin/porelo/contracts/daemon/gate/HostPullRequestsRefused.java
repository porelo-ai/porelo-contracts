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
 * Safe diagnostic with no forge or process output. Taking may refuse with its project reason. Read
 * reasons: settings, vault-unreadable, not-carried, forge-token (the forge answered 401: renew the
 * token), forge, forge-answer, makers, bounds. Unlock/repair an unreadable vault before retrying;
 * missing is distinct.
 */
public final class HostPullRequestsRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<HostPullRequestsRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String message = members_.required("message", Shapes.TEXT);
                        if (!members_.sound() || reason == null || message == null) {
                            return null;
                        }
                        return new HostPullRequestsRefused(reason, message);
                    });
    private final transient String reason;
    private final transient String message;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param reason The member reason.
     * @param message The member message.
     */
    public HostPullRequestsRefused(final String reason, final String message) {
        super("HostPullRequestsRefused", ErrorKind.REFUSED.status(), parameters_(reason, message));
        this.reason = reason;
        this.message = message;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final HostPullRequestsRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives reason.
     *
     * @return The member reason.
     */
    public String reason() {
        return reason;
    }

    /**
     * Gives message.
     *
     * @return The member message.
     */
    public String message() {
        return message;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String reason, final String message) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("reason", reason);
        document_.put("message", message);
        return document_;
    }
}
