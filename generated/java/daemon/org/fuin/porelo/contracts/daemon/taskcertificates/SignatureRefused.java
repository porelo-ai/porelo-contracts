package org.fuin.porelo.contracts.daemon.taskcertificates;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * VerifySignature judged and refused: nothing was verified. 'detail' is for a person. notARequest:
 * the bytes are no request form. notASignature: no SSH signature. notCertified: not made through a
 * certificate. wrongPrincipal: the certificate names not exactly one task of the project.
 * notValidNow: the certificate has ended or not begun. certifierNotListed: its signer does not
 * certify the project's tasks today. projectNotListed: the organization lists no such project, and
 * it is none of no organization whose tasks the person's own card certifies. noPersonListed: the
 * organization lists the project and no person's key for it. notVerified: ssh-keygen does not
 * verify it.
 */
public final class SignatureRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<SignatureRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound() || reason == null || detail == null) {
                            return null;
                        }
                        return new SignatureRefused(reason, detail);
                    });
    private final transient String reason;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param reason Why a request's signature was refused. One of `notARequest`, `notASignature`,
     *     `notCertified`, `wrongPrincipal`, `notValidNow`, `certifierNotListed`,
     *     `projectNotListed`, `noPersonListed`, `notVerified`.
     * @param detail The member detail.
     */
    public SignatureRefused(final String reason, final String detail) {
        super("SignatureRefused", ErrorKind.REFUSED.status(), parameters_(reason, detail));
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
        final SignatureRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives reason.
     *
     * @return Why a request's signature was refused. One of `notARequest`, `notASignature`,
     *     `notCertified`, `wrongPrincipal`, `notValidNow`, `certifierNotListed`,
     *     `projectNotListed`, `noPersonListed`, `notVerified`.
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
