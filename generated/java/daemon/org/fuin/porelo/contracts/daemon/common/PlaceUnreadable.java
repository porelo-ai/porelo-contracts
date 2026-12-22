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
 * A Start or CanStart named a place that could not be read; nothing was made. 'detail' is for a
 * person.
 */
public final class PlaceUnreadable extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<PlaceUnreadable> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound() || reason == null || detail == null) {
                            return null;
                        }
                        return new PlaceUnreadable(reason, detail);
                    });
    private final transient String reason;
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param reason Why a place could not be read. One of `NoSuchPush`, `NotInProject`,
     *     `MovedSinceReview`, `MissingForgeToken`, `ForgeAdapterMissing`, `Unreachable`,
     *     `HeadNotFetched`.
     * @param detail The member detail.
     */
    public PlaceUnreadable(final String reason, final String detail) {
        super("PlaceUnreadable", ErrorKind.UNAVAILABLE.status(), parameters_(reason, detail));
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
        final PlaceUnreadable typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives reason.
     *
     * @return Why a place could not be read. One of `NoSuchPush`, `NotInProject`,
     *     `MovedSinceReview`, `MissingForgeToken`, `ForgeAdapterMissing`, `Unreachable`,
     *     `HeadNotFetched`.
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
