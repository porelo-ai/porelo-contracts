package org.fuin.porelo.contracts.daemon.common;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * VerifySignature could not judge, so nothing is known of the signature: never read as a refusal of
 * it, nor as an answer. listingUnreadable: the organization's listing, the project's file or the
 * task's record cannot be read or is not on this machine; 'detail' names which. verifierFailed:
 * ssh-keygen did not run or did not answer in time.
 */
public final class CheckImpossible extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<CheckImpossible> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound() || reason == null || detail == null) {
                            return null;
                        }
                        return new CheckImpossible(reason, detail);
                    });
    private final transient String reason;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param reason Why a signature could not be judged. One of `listingUnreadable`,
     *     `verifierFailed`.
     * @param detail The member detail.
     */
    public CheckImpossible(final String reason, final String detail) {
        super("CheckImpossible", ErrorKind.UNAVAILABLE.status(), parameters_(reason, detail));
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
        final CheckImpossible typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives reason.
     *
     * @return Why a signature could not be judged. One of `listingUnreadable`, `verifierFailed`.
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
            final String reason, final String detail) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("reason", reason);
        document_.put("detail", detail);
        return document_;
    }
}
