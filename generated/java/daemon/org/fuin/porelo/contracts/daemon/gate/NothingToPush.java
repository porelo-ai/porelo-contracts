package org.fuin.porelo.contracts.daemon.gate;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/** Every selected repository was confirmed unchanged, rather than newly pushed. */
public final class NothingToPush extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<NothingToPush> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> pushed =
                                members_.required("pushed", Shapes.list(Shapes.TEXT));
                        final List<String> upToDate =
                                members_.required("upToDate", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || pushed == null || upToDate == null) {
                            return null;
                        }
                        return new NothingToPush(pushed, upToDate);
                    });
    private final transient List<String> pushed;
    private final transient List<String> upToDate;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param pushed The member pushed.
     * @param upToDate The member upToDate.
     */
    public NothingToPush(final List<String> pushed, final List<String> upToDate) {
        super("NothingToPush", ErrorKind.CONFLICT.status(), parameters_(pushed, upToDate));
        this.pushed = pushed;
        this.upToDate = upToDate;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final NothingToPush typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives pushed.
     *
     * @return The member pushed.
     */
    public List<String> pushed() {
        return pushed;
    }

    /**
     * Gives upToDate.
     *
     * @return The member upToDate.
     */
    public List<String> upToDate() {
        return upToDate;
    }

    private static Map<String, @Nullable Object> parameters_(
            final List<String> pushed, final List<String> upToDate) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("pushed", pushed);
        document_.put("upToDate", upToDate);
        return document_;
    }
}
