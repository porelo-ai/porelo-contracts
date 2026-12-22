package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * Start's sources cannot all take part: nothing was made, or what was made is removed again.
 * sources as CanStart answers them with SOURCES_REFUSED.
 */
public final class SourcesRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<SourcesRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<SourceCheck> sources =
                                members_.required("sources", Shapes.list(SourceCheck.SHAPE));
                        if (!members_.sound() || sources == null) {
                            return null;
                        }
                        return new SourcesRefused(sources);
                    });
    private final transient List<SourceCheck> sources;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param sources The member sources.
     */
    public SourcesRefused(final List<SourceCheck> sources) {
        super("SourcesRefused", ErrorKind.CONFLICT.status(), parameters_(sources));
        this.sources = sources;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final SourcesRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives sources.
     *
     * @return The member sources.
     */
    public List<SourceCheck> sources() {
        return sources;
    }

    private static Map<String, @Nullable Object> parameters_(final List<SourceCheck> sources) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("sources", Shapes.each(sources, each1 -> each1.toDocument()));
        return document_;
    }
}
