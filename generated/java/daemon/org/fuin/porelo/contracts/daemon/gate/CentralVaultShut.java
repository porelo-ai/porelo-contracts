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
 * No process ran. unlock is init, passphrase, host or device; unlockCommand is an available
 * command, or empty for the enrolled device flow. A host command's &lt;host&gt; is filled in by the
 * person's client.
 */
public final class CentralVaultShut extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<CentralVaultShut> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String unlock = members_.required("unlock", Shapes.TEXT);
                        final List<String> unlockCommand =
                                members_.required("unlockCommand", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || unlock == null || unlockCommand == null) {
                            return null;
                        }
                        return new CentralVaultShut(unlock, unlockCommand);
                    });
    private final transient String unlock;
    private final transient List<String> unlockCommand;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param unlock The member unlock.
     * @param unlockCommand The member unlockCommand.
     */
    public CentralVaultShut(final String unlock, final List<String> unlockCommand) {
        super(
                "CentralVaultShut",
                ErrorKind.UNAVAILABLE.status(),
                parameters_(unlock, unlockCommand));
        this.unlock = unlock;
        this.unlockCommand = unlockCommand;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final CentralVaultShut typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives unlock.
     *
     * @return The member unlock.
     */
    public String unlock() {
        return unlock;
    }

    /**
     * Gives unlockCommand.
     *
     * @return The member unlockCommand.
     */
    public List<String> unlockCommand() {
        return unlockCommand;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String unlock, final List<String> unlockCommand) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("unlock", unlock);
        document_.put("unlockCommand", unlockCommand);
        return document_;
    }
}
