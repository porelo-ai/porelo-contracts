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
 * Forwarding could not use the chosen SSH identity, or the forge refused an https credential. No
 * raw remote output is returned.
 */
public final class PushRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<PushRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String address = members_.required("address", Shapes.TEXT);
                        final String source = members_.required("source", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        final String fingerprint = members_.required("fingerprint", Shapes.TEXT);
                        final String forge = members_.required("forge", Shapes.TEXT);
                        final List<String> command =
                                members_.required("command", Shapes.list(Shapes.TEXT));
                        final String message = members_.required("message", Shapes.TEXT);
                        if (!members_.sound()
                                || outcome == null
                                || address == null
                                || source == null
                                || id == null
                                || fingerprint == null
                                || forge == null
                                || command == null
                                || message == null) {
                            return null;
                        }
                        return new PushRefused(
                                outcome, address, source, id, fingerprint, forge, command, message);
                    });
    private final transient String outcome;
    private final transient String address;
    private final transient String source;
    private final transient String id;
    private final transient String fingerprint;
    private final transient String forge;
    private final transient List<String> command;
    private final transient String message;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param outcome NO_CREDENTIAL, KEY_UNAVAILABLE, or PUSH_REFUSED. Over https only PUSH_REFUSED:
     *     the forge refused the token or sign-in offered (source and id name it, "" when none was
     *     declared; fingerprint is ""), and message says what to do without repeating git or the
     *     server. Any other failed push is not this error.
     * @param address The member address.
     * @param source The member source.
     * @param id The member id.
     * @param fingerprint The member fingerprint.
     * @param forge DEPLOY_KEY when the forge said so, otherwise UNKNOWN.
     * @param command A complete command for a person to start in a terminal, as arguments.
     * @param message The member message.
     */
    public PushRefused(
            final String outcome,
            final String address,
            final String source,
            final String id,
            final String fingerprint,
            final String forge,
            final List<String> command,
            final String message) {
        super(
                "PushRefused",
                ErrorKind.REFUSED.status(),
                parameters_(outcome, address, source, id, fingerprint, forge, command, message));
        this.outcome = outcome;
        this.address = address;
        this.source = source;
        this.id = id;
        this.fingerprint = fingerprint;
        this.forge = forge;
        this.command = command;
        this.message = message;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final PushRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives outcome.
     *
     * @return NO_CREDENTIAL, KEY_UNAVAILABLE, or PUSH_REFUSED. Over https only PUSH_REFUSED: the
     *     forge refused the token or sign-in offered (source and id name it, "" when none was
     *     declared; fingerprint is ""), and message says what to do without repeating git or the
     *     server. Any other failed push is not this error.
     */
    public String outcome() {
        return outcome;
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
     * Gives source.
     *
     * @return The member source.
     */
    public String source() {
        return source;
    }

    /**
     * Gives id.
     *
     * @return The member id.
     */
    public String id() {
        return id;
    }

    /**
     * Gives fingerprint.
     *
     * @return The member fingerprint.
     */
    public String fingerprint() {
        return fingerprint;
    }

    /**
     * Gives forge.
     *
     * @return DEPLOY_KEY when the forge said so, otherwise UNKNOWN.
     */
    public String forge() {
        return forge;
    }

    /**
     * Gives command.
     *
     * @return A complete command for a person to start in a terminal, as arguments.
     */
    public List<String> command() {
        return command;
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
            final String outcome,
            final String address,
            final String source,
            final String id,
            final String fingerprint,
            final String forge,
            final List<String> command,
            final String message) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("outcome", outcome);
        document_.put("address", address);
        document_.put("source", source);
        document_.put("id", id);
        document_.put("fingerprint", fingerprint);
        document_.put("forge", forge);
        document_.put("command", command);
        document_.put("message", message);
        return document_;
    }
}
