package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** The cursor is not known, or no longer. Ask again from the first page. */
public final class PageCursorRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<PageCursorRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String detail = members_.required("detail", Shapes.TEXT);
                        if (!members_.sound() || detail == null) {
                            return null;
                        }
                        return new PageCursorRefused(detail);
                    });
    private final transient String detail;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param detail For a person.
     */
    public PageCursorRefused(final String detail) {
        super("PageCursorRefused", ErrorKind.INVALID.status(), parameters_(detail));
        this.detail = detail;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final PageCursorRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives detail.
     *
     * @return For a person.
     */
    public String detail() {
        return detail;
    }

    private static Map<String, @Nullable Object> parameters_(final String detail) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("detail", detail);
        return document_;
    }
}
