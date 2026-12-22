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

/**
 * A started write timed out, was interrupted or lost its connection; its remote outcome is unknown.
 */
public final class CentralPushUncertain extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<CentralPushUncertain> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final List<String> pushed =
                                members_.required("pushed", Shapes.list(Shapes.TEXT));
                        final List<String> upToDate =
                                members_.required("upToDate", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || repository == null
                                || pushed == null
                                || upToDate == null) {
                            return null;
                        }
                        return new CentralPushUncertain(repository, pushed, upToDate);
                    });
    private final transient String repository;
    private final transient List<String> pushed;
    private final transient List<String> upToDate;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param repository The member repository.
     * @param pushed The member pushed.
     * @param upToDate The member upToDate.
     */
    public CentralPushUncertain(
            final String repository, final List<String> pushed, final List<String> upToDate) {
        super(
                "CentralPushUncertain",
                ErrorKind.FAILED.status(),
                parameters_(repository, pushed, upToDate));
        this.repository = repository;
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
        final CentralPushUncertain typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives repository.
     *
     * @return The member repository.
     */
    public String repository() {
        return repository;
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
            final String repository, final List<String> pushed, final List<String> upToDate) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("repository", repository);
        document_.put("pushed", pushed);
        document_.put("upToDate", upToDate);
        return document_;
    }
}
