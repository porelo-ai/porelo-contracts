package org.fuin.porelo.contracts.daemon.common;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** A Start or CanStart named a gate push that is not this task's own; 'head' is the push's head. */
public final class NotTheTasksPush extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NotTheTasksPush> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String head = members_.required("head", Shapes.TEXT);
                        if (!members_.sound() || head == null) {
                            return null;
                        }
                        return new NotTheTasksPush(head);
                    });
    private final transient String head;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param head The member head.
     */
    public NotTheTasksPush(final String head) {
        super("NotTheTasksPush", ErrorKind.REFUSED.status(), parameters_(head));
        this.head = head;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NotTheTasksPush typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives head.
     *
     * @return The member head.
     */
    public String head() {
        return head;
    }

    private static Map<String, @Nullable Object> parameters_(final String head) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("head", head);
        return document_;
    }
}
