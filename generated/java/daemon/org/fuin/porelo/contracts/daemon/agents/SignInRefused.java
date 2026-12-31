package org.fuin.porelo.contracts.daemon.agents;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * A sign-in could not start. reason is NO_SUCH_AGENT, UNSUPPORTED (the agent declares no login),
 * LOOPBACK_OVER_SSH, NO_CONFIG_DIRECTORY, ALREADY_SIGNED_IN (this machine's own agent directory
 * holds an API key, which ImportCredential can take over), VAULT_LOCKED (nothing could store what
 * it makes), or FAILED (the image or the container could not be made); detail says it in words.
 */
public final class SignInRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<SignInRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound()
                                || agent == null
                                || reason == null
                                || detail == null) {
                            return null;
                        }
                        return new SignInRefused(agent, reason, detail);
                    });
    private final transient String agent;
    private final transient String reason;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param agent The member agent.
     * @param reason The member reason.
     * @param detail The member detail.
     */
    public SignInRefused(final String agent, final String reason, final String detail) {
        super("SignInRefused", ErrorKind.REFUSED.status(), parameters_(agent, reason, detail));
        this.agent = agent;
        this.reason = reason;
        this.detail = detail;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final SignInRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives agent.
     *
     * @return The member agent.
     */
    public String agent() {
        return agent;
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
     * Gives detail.
     *
     * @return The member detail.
     */
    public String detail() {
        return detail;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String agent, final String reason, final String detail) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("agent", agent);
        document_.put("reason", reason);
        document_.put("detail", detail);
        return document_;
    }
}
