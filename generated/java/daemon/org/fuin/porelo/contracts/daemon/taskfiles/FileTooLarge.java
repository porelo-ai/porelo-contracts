package org.fuin.porelo.contracts.daemon.taskfiles;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The file has more bytes than the task lets through, which 'limit' says: its handInLimit for a
 * file handed in, refused before any byte is kept, its takeOutLimit for TakeOut, refused before any
 * byte is answered.
 */
public final class FileTooLarge extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<FileTooLarge> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long bytes = members_.required("bytes", Shapes.WHOLE);
                        final Long limit = members_.required("limit", Shapes.WHOLE);
                        if (!members_.sound() || bytes == null || limit == null) {
                            return null;
                        }
                        return new FileTooLarge(bytes, limit);
                    });
    private final transient long bytes;
    private final transient long limit;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param bytes The member bytes.
     * @param limit The member limit.
     */
    public FileTooLarge(final long bytes, final long limit) {
        super("FileTooLarge", ErrorKind.INVALID.status(), parameters_(bytes, limit));
        this.bytes = bytes;
        this.limit = limit;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final FileTooLarge typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives bytes.
     *
     * @return The member bytes.
     */
    public long bytes() {
        return bytes;
    }

    /**
     * Gives limit.
     *
     * @return The member limit.
     */
    public long limit() {
        return limit;
    }

    private static Map<String, @Nullable Object> parameters_(final long bytes, final long limit) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("bytes", bytes);
        document_.put("limit", limit);
        return document_;
    }
}
