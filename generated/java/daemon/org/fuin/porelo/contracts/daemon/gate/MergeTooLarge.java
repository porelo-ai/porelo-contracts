package org.fuin.porelo.contracts.daemon.gate;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The bundle, what it unpacks to, or what the person would have to see is larger than is taken, or
 * preparing or making the merge took more memory or time than Porelo gives it: bytes is what was
 * counted when the work was ended, and limit the most it may have; when time ended it, bytes can be
 * below limit. A part of a diff is never answered, since nobody signs what they did not see. The
 * way that is left is git: fetch the pending ref from the machine that holds the work, merge it by
 * hand with a signature and push it.
 */
public final class MergeTooLarge extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<MergeTooLarge> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long bytes = members_.required("bytes", Shapes.WHOLE);
                        final Long limit = members_.required("limit", Shapes.WHOLE);
                        if (!members_.sound() || bytes == null || limit == null) {
                            return null;
                        }
                        return new MergeTooLarge(bytes, limit);
                    });
    private final transient long bytes;
    private final transient long limit;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param bytes The member bytes.
     * @param limit The member limit.
     */
    public MergeTooLarge(final long bytes, final long limit) {
        super("MergeTooLarge", ErrorKind.CONFLICT.status(), parameters_(bytes, limit));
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
        final MergeTooLarge typed = Shapes.read(SHAPE, answered.parameters()).value();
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
