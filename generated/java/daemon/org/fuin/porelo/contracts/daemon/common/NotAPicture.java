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
 * Show's file is not a picture Porelo keeps; kind is what its bytes were read as ("svg" for an SVG
 * Porelo refuses to clean, "html", "unknown", ...). Nothing was kept.
 */
public final class NotAPicture extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NotAPicture> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        if (!members_.sound() || kind == null) {
                            return null;
                        }
                        return new NotAPicture(kind);
                    });
    private final transient String kind;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param kind The member kind.
     */
    public NotAPicture(final String kind) {
        super("NotAPicture", ErrorKind.INVALID.status(), parameters_(kind));
        this.kind = kind;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NotAPicture typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives kind.
     *
     * @return The member kind.
     */
    public String kind() {
        return kind;
    }

    private static Map<String, @Nullable Object> parameters_(final String kind) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("kind", kind);
        return document_;
    }
}
