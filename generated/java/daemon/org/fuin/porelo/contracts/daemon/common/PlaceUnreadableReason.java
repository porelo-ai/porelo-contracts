package org.fuin.porelo.contracts.daemon.common;

/**
 * Why a place could not be read.
 *
 * <p>One of `NoSuchPush`, `NotInProject`, `MovedSinceReview`, `MissingForgeToken`,
 * `ForgeAdapterMissing`, `Unreachable`, `HeadNotFetched`.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class PlaceUnreadableReason {
    /** NoSuchPush. */
    public static final String NO_SUCH_PUSH = "NoSuchPush";

    /** NotInProject. */
    public static final String NOT_IN_PROJECT = "NotInProject";

    /** MovedSinceReview. */
    public static final String MOVED_SINCE_REVIEW = "MovedSinceReview";

    /** MissingForgeToken. */
    public static final String MISSING_FORGE_TOKEN = "MissingForgeToken";

    /** ForgeAdapterMissing. */
    public static final String FORGE_ADAPTER_MISSING = "ForgeAdapterMissing";

    /** Unreachable. */
    public static final String UNREACHABLE = "Unreachable";

    /** HeadNotFetched. */
    public static final String HEAD_NOT_FETCHED = "HeadNotFetched";

    private PlaceUnreadableReason() {
        throw new UnsupportedOperationException("Utility class");
    }
}
