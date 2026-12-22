package org.fuin.porelo.contracts.daemon.gate;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.daemon.common.SourcePush;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * Some sources did not get the approved work - refused or uncertain - so the checkout's own
 * repository got nothing; those that did keep it, and the approval stays pending. Approve again
 * with the same commit: a source that already holds the work answers pushed.
 */
public final class SourcePushRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<SourcePushRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String name = members_.required("name", Shapes.TEXT);
                        final List<SourcePush> sources =
                                members_.required("sources", Shapes.list(SourcePush.SHAPE));
                        if (!members_.sound() || name == null || sources == null) {
                            return null;
                        }
                        return new SourcePushRefused(name, sources);
                    });
    private final transient String name;
    private final transient List<SourcePush> sources;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param name The member name.
     * @param sources The member sources.
     */
    public SourcePushRefused(final String name, final List<SourcePush> sources) {
        super("SourcePushRefused", ErrorKind.REFUSED.status(), parameters_(name, sources));
        this.name = name;
        this.sources = sources;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final SourcePushRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives name.
     *
     * @return The member name.
     */
    public String name() {
        return name;
    }

    /**
     * Gives sources.
     *
     * @return The member sources.
     */
    public List<SourcePush> sources() {
        return sources;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String name, final List<SourcePush> sources) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("name", name);
        document_.put("sources", Shapes.each(sources, each1 -> each1.toDocument()));
        return document_;
    }
}
