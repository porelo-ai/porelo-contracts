package org.fuin.porelo.contracts.daemon.projects;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * ProposeProject or TakeProposal cannot read this repository: 'reason' is no-checkout (a repository
 * whose checkout is gone, or one added by address whose mirror holds no default branch yet - a
 * mirror's default branch is read in its place), not-default (a project other than 'default') or,
 * from TakeProposal alone, configured (a .porelo.yml is where the tools would be written). Nothing
 * was written or recorded.
 */
public final class NotProposable extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NotProposable> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String reason = members_.required("reason", Shapes.TEXT);
                        if (!members_.sound() || reason == null) {
                            return null;
                        }
                        return new NotProposable(reason);
                    });
    private final transient String reason;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param reason The member reason.
     */
    public NotProposable(final String reason) {
        super("NotProposable", ErrorKind.CONFLICT.status(), parameters_(reason));
        this.reason = reason;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NotProposable typed = Shapes.read(SHAPE, answered.parameters()).value();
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

    private static Map<String, @Nullable Object> parameters_(final String reason) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("reason", reason);
        return document_;
    }
}
