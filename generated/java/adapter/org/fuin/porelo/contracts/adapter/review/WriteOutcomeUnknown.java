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
 * A Post or Resolve was sent and no answer says whether it was written. Porelo never sends a Post
 * again. It sends a Resolve again only after the pull request's conversation, read anew, still
 * shows the thread open.
 */
public final class WriteOutcomeUnknown extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<WriteOutcomeUnknown> SHAPE =
            Shapes.object(
                    members_ -> {
                        if (!members_.sound()) {
                            return null;
                        }
                        return new WriteOutcomeUnknown();
                    });

    /** Makes the error, for a handler to throw. */
    public WriteOutcomeUnknown() {
        super("WriteOutcomeUnknown", ErrorKind.FAILED.status(), parameters_());
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final WriteOutcomeUnknown typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    private static Map<String, @Nullable Object> parameters_() {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        return document_;
    }
}
