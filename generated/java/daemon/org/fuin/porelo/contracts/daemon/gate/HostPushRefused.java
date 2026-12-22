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
 * Host trust/preflight or local transfer failed. reason is selection, account, settings, program,
 * configuration, authority, vault, transfer or unexpected. Repair the named category before
 * retrying. code is the corresponding host command exit code, never a process diagnostic.
 */
public final class HostPushRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<HostPushRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String reason = members_.required("reason", Shapes.TEXT);
                        final Long code = members_.required("code", Shapes.WHOLE);
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final List<String> pushed =
                                members_.required("pushed", Shapes.list(Shapes.TEXT));
                        final List<String> upToDate =
                                members_.required("upToDate", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || reason == null
                                || code == null
                                || repository == null
                                || pushed == null
                                || upToDate == null) {
                            return null;
                        }
                        return new HostPushRefused(reason, code, repository, pushed, upToDate);
                    });
    private final transient String reason;
    private final transient long code;
    private final transient String repository;
    private final transient List<String> pushed;
    private final transient List<String> upToDate;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param reason The member reason.
     * @param code The member code.
     * @param repository The member repository.
     * @param pushed The member pushed.
     * @param upToDate The member upToDate.
     */
    public HostPushRefused(
            final String reason,
            final long code,
            final String repository,
            final List<String> pushed,
            final List<String> upToDate) {
        super(
                "HostPushRefused",
                ErrorKind.REFUSED.status(),
                parameters_(reason, code, repository, pushed, upToDate));
        this.reason = reason;
        this.code = code;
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
        final HostPushRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives reason.
     *
     * @return The member reason.
     */
    public String reason() {
        return reason;
    }

    /**
     * Gives code.
     *
     * @return The member code.
     */
    public long code() {
        return code;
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
            final String reason,
            final long code,
            final String repository,
            final List<String> pushed,
            final List<String> upToDate) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("reason", reason);
        document_.put("code", code);
        document_.put("repository", repository);
        document_.put("pushed", pushed);
        document_.put("upToDate", upToDate);
        return document_;
    }
}
