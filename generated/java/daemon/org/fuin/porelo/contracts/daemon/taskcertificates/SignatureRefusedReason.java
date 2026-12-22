package org.fuin.porelo.contracts.daemon.taskcertificates;

/**
 * Why a request's signature was refused.
 *
 * <p>One of `notARequest`, `notASignature`, `notCertified`, `wrongPrincipal`, `notValidNow`,
 * `certifierNotListed`, `projectNotListed`, `noPersonListed`, `notVerified`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class SignatureRefusedReason {
    /** notARequest. */
    public static final String NOT_AREQUEST = "notARequest";

    /** notASignature. */
    public static final String NOT_ASIGNATURE = "notASignature";

    /** notCertified. */
    public static final String NOT_CERTIFIED = "notCertified";

    /** wrongPrincipal. */
    public static final String WRONG_PRINCIPAL = "wrongPrincipal";

    /** notValidNow. */
    public static final String NOT_VALID_NOW = "notValidNow";

    /** certifierNotListed. */
    public static final String CERTIFIER_NOT_LISTED = "certifierNotListed";

    /** projectNotListed. */
    public static final String PROJECT_NOT_LISTED = "projectNotListed";

    /** noPersonListed. */
    public static final String NO_PERSON_LISTED = "noPersonListed";

    /** notVerified. */
    public static final String NOT_VERIFIED = "notVerified";

    private SignatureRefusedReason() {
        throw new UnsupportedOperationException("Utility class");
    }
}
