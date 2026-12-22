package org.fuin.porelo.contracts.daemon.common;

/**
 * Why a signature could not be judged.
 *
 * <p>One of `listingUnreadable`, `verifierFailed`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class CheckImpossibleReason {
    /** listingUnreadable. */
    public static final String LISTING_UNREADABLE = "listingUnreadable";

    /** verifierFailed. */
    public static final String VERIFIER_FAILED = "verifierFailed";

    private CheckImpossibleReason() {
        throw new UnsupportedOperationException("Utility class");
    }
}
