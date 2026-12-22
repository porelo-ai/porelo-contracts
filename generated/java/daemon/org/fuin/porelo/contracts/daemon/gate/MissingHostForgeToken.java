package org.fuin.porelo.contracts.daemon.gate;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.daemon.common.Need;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * No usable person token answers the need (the person's token at the host forge's instance);
 * credential is the id of the one found whose value is missing, absent when none answers. The
 * command on this host makes it. storeCommand carries --if-forge, so it does nothing on a host
 * without a forge.
 */
public final class MissingHostForgeToken extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<MissingHostForgeToken> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Need need = members_.required("need", Need.SHAPE);
                        final String credential = members_.optional("credential", Shapes.TEXT);
                        final List<String> storeCommand =
                                members_.required("storeCommand", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || need == null || storeCommand == null) {
                            return null;
                        }
                        return new MissingHostForgeToken(need, credential, storeCommand);
                    });
    private final transient Need need;
    private final transient @Nullable String credential;
    private final transient List<String> storeCommand;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param need What something needs a credential for. Exactly one of instance and address is
     *     given.
     * @param credential The member credential.
     * @param storeCommand The member storeCommand.
     */
    public MissingHostForgeToken(
            final Need need, final @Nullable String credential, final List<String> storeCommand) {
        super(
                "MissingHostForgeToken",
                ErrorKind.CONFLICT.status(),
                parameters_(need, credential, storeCommand));
        this.need = need;
        this.credential = credential;
        this.storeCommand = storeCommand;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final MissingHostForgeToken typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives need.
     *
     * @return What something needs a credential for. Exactly one of instance and address is given.
     */
    public Need need() {
        return need;
    }

    /**
     * Gives credential.
     *
     * @return The member credential.
     */
    public @Nullable String credential() {
        return credential;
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
            final Need need, final @Nullable String credential, final List<String> storeCommand) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("need", need.toDocument());
        if (credential != null) {
            document_.put("credential", credential);
        }
        document_.put("storeCommand", storeCommand);
        return document_;
    }
}
