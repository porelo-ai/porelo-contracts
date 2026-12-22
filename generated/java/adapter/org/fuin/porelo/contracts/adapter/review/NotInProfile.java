package org.fuin.porelo.contracts.adapter.review;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * What the forge holds or was asked to write is something profile 2 cannot carry, such as a general
 * or a file comment; field names the first point of it.
 */
public final class NotInProfile extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NotInProfile> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String field = members_.required("field", Shapes.TEXT);
                        if (!members_.sound() || field == null) {
                            return null;
                        }
                        return new NotInProfile(field);
                    });
    private final transient String field;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param field The member field.
     */
    public NotInProfile(final String field) {
        super("NotInProfile", ErrorKind.INVALID.status(), parameters_(field));
        this.field = field;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NotInProfile typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives field.
     *
     * @return The member field.
     */
    public String field() {
        return field;
    }

    private static Map<String, @Nullable Object> parameters_(final String field) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("field", field);
        return document_;
    }
}
