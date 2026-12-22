package org.fuin.porelo.contracts.daemon.vault;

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
 * A vault entry was not removed or replaced, and nothing changed. Never carries any part of a
 * value.
 *
 * <p>reason is NO_VAULT, VAULT_LOCKED (the vault is shut: nothing held opens it, and the daemon has
 * no terminal to ask at), NO_SUCH_CREDENTIAL, RECORDED (a credential record still binds the secret
 * 'credential/&lt;id&gt;': CredentialForget it first), RESERVED (a task's, a grant's or a
 * transport's own entry, or a host's identity, which Credentials never lists), GRANTED, BORROWED (a
 * running task holds it until it stops; tasks names them), NO_VALUE or VALUE_UNREADABLE (a private
 * key this machine cannot sign with).
 */
public final class CredentialRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<CredentialRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String name = members_.required("name", Shapes.TEXT);
                        final List<String> tasks =
                                members_.required("tasks", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || reason == null || name == null || tasks == null) {
                            return null;
                        }
                        return new CredentialRefused(reason, name, tasks);
                    });
    private final transient String reason;
    private final transient String name;
    private final transient List<String> tasks;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param reason The member reason.
     * @param name The member name.
     * @param tasks The member tasks.
     */
    public CredentialRefused(final String reason, final String name, final List<String> tasks) {
        super("CredentialRefused", ErrorKind.REFUSED.status(), parameters_(reason, name, tasks));
        this.reason = reason;
        this.name = name;
        this.tasks = tasks;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final CredentialRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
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
     * Gives name.
     *
     * @return The member name.
     */
    public String name() {
        return name;
    }

    /**
     * Gives tasks.
     *
     * @return The member tasks.
     */
    public List<String> tasks() {
        return tasks;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String reason, final String name, final List<String> tasks) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("reason", reason);
        document_.put("name", name);
        document_.put("tasks", tasks);
        return document_;
    }
}
