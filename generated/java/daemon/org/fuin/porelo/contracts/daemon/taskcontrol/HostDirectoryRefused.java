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
 * The directory of the host is not mounted, and no task starts without it; 'reason' says why. It
 * also answers a start that brings a task back, with NOT_THERE or REPLACED: the task stays stopped,
 * with its work.
 */
public final class HostDirectoryRefused extends ContractException {

    @Serial private static final long serialVersionUID = 1L;

    private static final Shape<HostDirectoryRefused> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String path = members_.required("path", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        if (!members_.sound() || path == null || reason == null) {
                            return null;
                        }
                        return new HostDirectoryRefused(path, reason);
                    });
    private final transient String path;
    private final transient String reason;

    /**
     * Makes the error, for a handler to throw.
     *
     * @param path The member path.
     * @param reason Why a directory of the host is not mounted. - `NOT_ACCEPTED`: The start does
     *     not say that the person accepted the reminder. Judged first, before the disk is read. -
     *     `NOT_THERE`: Nothing stands at the path. - `NO_FOLDER`: What stands there is no
     *     directory. - `KEPT_CLOSED`: It is, holds or lies in what no task may see, by whatever
     *     path or link it was named: Porelo's own configuration, data, state and runtime directory
     *     with the sockets, and the person's SSH directory. The person's acceptance does not lift
     *     it. - `NO_ACCESS_LISTS`: Its file system has no access lists, without which the task
     *     could not work in it. - `REPLACED`: Another directory stands at the path than the one the
     *     task was made with, or than the one just judged.
     */
    public HostDirectoryRefused(final String path, final String reason) {
        super("HostDirectoryRefused", ErrorKind.REFUSED.status(), parameters_(path, reason));
        this.path = path;
        this.reason = reason;
    }

    /**
     * Gives the typed error for one that was answered.
     *
     * @param answered What was answered under this name.
     * @return The typed error, or what was answered when a parameter is missing or unreadable.
     */
    public static ContractException typed(final ContractException answered) {
        final HostDirectoryRefused typed = Shapes.read(SHAPE, answered.parameters()).value();
        if (typed == null) {
            return answered;
        }
        typed.initCause(answered);
        return typed;
    }

    /**
     * Gives path.
     *
     * @return The member path.
     */
    public String path() {
        return path;
    }

    /**
     * Gives reason.
     *
     * @return Why a directory of the host is not mounted. - `NOT_ACCEPTED`: The start does not say
     *     that the person accepted the reminder. Judged first, before the disk is read. -
     *     `NOT_THERE`: Nothing stands at the path. - `NO_FOLDER`: What stands there is no
     *     directory. - `KEPT_CLOSED`: It is, holds or lies in what no task may see, by whatever
     *     path or link it was named: Porelo's own configuration, data, state and runtime directory
     *     with the sockets, and the person's SSH directory. The person's acceptance does not lift
     *     it. - `NO_ACCESS_LISTS`: Its file system has no access lists, without which the task
     *     could not work in it. - `REPLACED`: Another directory stands at the path than the one the
     *     task was made with, or than the one just judged.
     */
    public String reason() {
        return reason;
    }

    private static Map<String, @Nullable Object> parameters_(
            final String path, final String reason) {
        final Map<String, @Nullable Object> document_ = new LinkedHashMap<>();
        document_.put("path", path);
        document_.put("reason", reason);
        return document_;
    }
}
