package org.fuin.porelo.contracts.adapter.build;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** The forge knows no such repository, or the credential may not see it. */
public final class NoSuchRepository extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NoSuchRepository> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String detail = members_.required("detail", Shapes.TEXT);
                        final Long retryAfter = members_.required("retryAfter", Shapes.WHOLE);
                        if (!members_.sound() || detail == null || retryAfter == null) {
                            return null;
                        }
                        return new NoSuchRepository(detail, retryAfter);
                    });
    private final transient String detail;
    private final transient long retryAfter;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param detail The member detail.
     * @param retryAfter The member retryAfter.
     */
    public NoSuchRepository(final String detail, final long retryAfter) {
        super("NoSuchRepository", ErrorKind.UNKNOWN.status(), parameters_(detail, retryAfter));
        this.detail = detail;
        this.retryAfter = retryAfter;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NoSuchRepository typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives detail.
     *
     * @return The member detail.
     */
    public String detail() {
        return detail;
    }

    /**
     * Gives retryAfter.
     *
     * @return The member retryAfter.
     */
    public long retryAfter() {
        return retryAfter;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String detail, final long retryAfter) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("detail", detail);
        document_.put("retryAfter", retryAfter);
        return document_;
    }
}
