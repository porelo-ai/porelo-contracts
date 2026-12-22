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
 * No usable central credential answers the need of the push (the person's token for pushing at the
 * central's instance); no process ran. credential is the id of the credential that was found and
 * whose value is missing, absent when none answers the need.
 */
public final class MissingCentralToken extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<MissingCentralToken> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Need need = members_.required("need", Need.SHAPE);
                        final List<String> storeCommand =
                                members_.required("storeCommand", Shapes.list(Shapes.TEXT));
                        final String credential = members_.optional("credential", Shapes.TEXT);
                        if (!members_.sound() || need == null || storeCommand == null) {
                            return null;
                        }
                        return new MissingCentralToken(need, storeCommand, credential);
                    });
    private final transient Need need;
    private final transient List<String> storeCommand;
    private final transient @Nullable String credential;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param need What something needs a credential for. Exactly one of instance and address is
     *     given.
     * @param storeCommand The member storeCommand.
     * @param credential The member credential.
     */
    public MissingCentralToken(
            final Need need, final List<String> storeCommand, final @Nullable String credential) {
        super(
                "MissingCentralToken",
                ErrorKind.CONFLICT.status(),
                parameters_(need, storeCommand, credential));
        this.need = need;
        this.storeCommand = storeCommand;
        this.credential = credential;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final MissingCentralToken typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives storeCommand.
     *
     * @return The member storeCommand.
     */
    public List<String> storeCommand() {
        return storeCommand;
    }

    /**
     * Gives credential.
     *
     * @return The member credential.
     */
    public @Nullable String credential() {
        return credential;
    }

    private static Map<String, @Nullable Object> parameters_(
            final Need need, final List<String> storeCommand, final @Nullable String credential) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("need", need.toDocument());
        document_.put("storeCommand", storeCommand);
        if (credential != null) {
            document_.put("credential", credential);
        }
        return document_;
    }
}
