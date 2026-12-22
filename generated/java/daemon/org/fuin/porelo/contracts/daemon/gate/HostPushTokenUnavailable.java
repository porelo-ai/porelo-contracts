package org.fuin.porelo.contracts.daemon.gate;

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
 * The existing noninteractive issuer could not supply a local token, or another transfer holds its
 * lock. reason is issuer or busy. Check the host's existing sudo rule; the daemon will not ask a
 * password.
 */
public final class HostPushTokenUnavailable extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<HostPushTokenUnavailable> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final List<String> storeCommand =
                                members_.required("storeCommand", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || reason == null || storeCommand == null) {
                            return null;
                        }
                        return new HostPushTokenUnavailable(reason, storeCommand);
                    });
    private final transient String reason;
    private final transient List<String> storeCommand;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param reason The member reason.
     * @param storeCommand The member storeCommand.
     */
    public HostPushTokenUnavailable(final String reason, final List<String> storeCommand) {
        super(
                "HostPushTokenUnavailable",
                ErrorKind.UNAVAILABLE.status(),
                parameters_(reason, storeCommand));
        this.reason = reason;
        this.storeCommand = storeCommand;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final HostPushTokenUnavailable typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives storeCommand.
     *
     * @return The member storeCommand.
     */
    public List<String> storeCommand() {
        return storeCommand;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String reason, final List<String> storeCommand) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("reason", reason);
        document_.put("storeCommand", storeCommand);
        return document_;
    }
}
