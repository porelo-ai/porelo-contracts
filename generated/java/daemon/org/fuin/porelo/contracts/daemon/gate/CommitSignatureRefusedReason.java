package org.fuin.porelo.contracts.daemon.gate;

/**
 * Why a commit's signature was refused.
 *
 * <p>One of `unsigned`, `notASignature`, `badSignature`, `signerNotAllowed`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class CommitSignatureRefusedReason {
    /** unsigned. */
    public static final String UNSIGNED = "unsigned";

    /** notASignature. */
    public static final String NOT_ASIGNATURE = "notASignature";

    /** badSignature. */
    public static final String BAD_SIGNATURE = "badSignature";

    /** signerNotAllowed. */
    public static final String SIGNER_NOT_ALLOWED = "signerNotAllowed";

    private CommitSignatureRefusedReason() {
        throw new UnsupportedOperationException("Utility class");
    }
}
