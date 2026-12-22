package org.fuin.porelo.contracts.daemon.taskcontrol;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.ErrorKind;
import org.jspecify.annotations.Nullable;

/**
 * The refusals of a task's MCP socket, the per-task socket porelod serves a task's porelo-mcp on
 * when its project's file has an 'mcp' section. Over that socket the caller is the socket's task,
 * never a field of the call; nothing was started or stopped.
 *
 * <p>A Start would have the caller running more tasks at once than 'mcp.tasks' allows. 'running'
 * counts its tasks running or being started now, 'limit' is the file's.
 */
public final class ChildLimitReached extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<ChildLimitReached> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String parent = members_.required("parent", Shapes.TEXT);
                        final Long running = members_.required("running", Shapes.WHOLE);
                        final Long limit = members_.required("limit", Shapes.WHOLE);
                        if (!members_.sound()
                                || parent == null
                                || running == null
                                || limit == null) {
                            return null;
                        }
                        return new ChildLimitReached(parent, running, limit);
                    });
    private final transient String parent;
    private final transient long running;
    private final transient long limit;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param parent The member parent.
     * @param running The member running.
     * @param limit The member limit.
     */
    public ChildLimitReached(final String parent, final long running, final long limit) {
        super(
                "ChildLimitReached",
                ErrorKind.CONFLICT.status(),
                parameters_(parent, running, limit));
        this.parent = parent;
        this.running = running;
        this.limit = limit;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final ChildLimitReached typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives parent.
     *
     * @return The member parent.
     */
    public String parent() {
        return parent;
    }

    /**
     * Gives running.
     *
     * @return The member running.
     */
    public long running() {
        return running;
    }

    /**
     * Gives limit.
     *
     * @return The member limit.
     */
    public long limit() {
        return limit;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String parent, final long running, final long limit) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("parent", parent);
        document_.put("running", running);
        document_.put("limit", limit);
        return document_;
    }
}
