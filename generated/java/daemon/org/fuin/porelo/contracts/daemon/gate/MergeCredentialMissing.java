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
 * No credential of the person answers the need of fetching from or pushing to the repository.
 * outcome is as CredentialCheck answers it, any but READY and NOT_NEEDED; detail says what to do.
 */
public final class MergeCredentialMissing extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<MergeCredentialMissing> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String outcome = members_.required("outcome", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound() || outcome == null || detail == null) {
                            return null;
                        }
                        return new MergeCredentialMissing(outcome, detail);
                    });
    private final transient String outcome;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param outcome The member outcome.
     * @param detail The member detail.
     */
    public MergeCredentialMissing(final String outcome, final String detail) {
        super("MergeCredentialMissing", ErrorKind.CONFLICT.status(), parameters_(outcome, detail));
        this.outcome = outcome;
        this.detail = detail;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final MergeCredentialMissing typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives outcome.
     *
     * @return The member outcome.
     */
    public String outcome() {
        return outcome;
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
            final String outcome, final String detail) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("outcome", outcome);
        document_.put("detail", detail);
        return document_;
    }
}
