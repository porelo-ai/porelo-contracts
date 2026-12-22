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
 * The provider was asked and did not answer with a list: refused the credential, unreachable, or an
 * answer that does not read, and the selected agent declares no models for this provider. A shut
 * vault without a matching agent list, or an undeclared provider, also fails. 'message' says which;
 * the vault's credential never appears in it. Never answered as an empty list, which would read as
 * "this provider offers nothing".
 */
public final class ModelsFailed extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<ModelsFailed> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String provider = members_.required("provider", Shapes.TEXT);
                        final String message = members_.required("message", Shapes.TEXT);
                        if (!members_.sound() || provider == null || message == null) {
                            return null;
                        }
                        return new ModelsFailed(provider, message);
                    });
    private final transient String provider;
    private final transient String message;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param provider The member provider.
     * @param message The member message.
     */
    public ModelsFailed(final String provider, final String message) {
        super("ModelsFailed", ErrorKind.UNAVAILABLE.status(), parameters_(provider, message));
        this.provider = provider;
        this.message = message;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final ModelsFailed typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives provider.
     *
     * @return The member provider.
     */
    public String provider() {
        return provider;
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
            final String provider, final String message) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("provider", provider);
        document_.put("message", message);
        return document_;
    }
}
