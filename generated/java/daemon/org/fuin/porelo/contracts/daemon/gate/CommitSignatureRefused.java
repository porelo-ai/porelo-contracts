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
 * VerifyCommitSignature judged and refused the commit. 'detail' is for a person, one sentence.
 * unsigned: the commit has no gpgsig header. notASignature: its gpgsig holds no SSH signature (an
 * OpenPGP or X.509 one included). badSignature: the signature does not verify over the commit.
 * signerNotAllowed: it verifies, but its key is on no allowed-signers line.
 */
public final class CommitSignatureRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<CommitSignatureRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound() || reason == null || detail == null) {
                            return null;
                        }
                        return new CommitSignatureRefused(reason, detail);
                    });
    private final transient String reason;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param reason Why a commit's signature was refused. One of `unsigned`, `notASignature`,
     *     `badSignature`, `signerNotAllowed`.
     * @param detail The member detail.
     */
    public CommitSignatureRefused(final String reason, final String detail) {
        super("CommitSignatureRefused", ErrorKind.REFUSED.status(), parameters_(reason, detail));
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
        final CommitSignatureRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives reason.
     *
     * @return Why a commit's signature was refused. One of `unsigned`, `notASignature`,
     *     `badSignature`, `signerNotAllowed`.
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
