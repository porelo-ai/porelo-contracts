package org.fuin.porelo.contracts.daemon.taskcontrol;

/**
 * Why a directory of the host is not mounted.
 *
 * <p>- `NOT_ACCEPTED`: The start does not say that the person accepted the reminder. Judged first,
 * before the disk is read. - `NOT_THERE`: Nothing stands at the path. - `NO_FOLDER`: What stands
 * there is no directory. - `KEPT_CLOSED`: It is, holds or lies in what no task may see, by whatever
 * path or link it was named: Porelo's own configuration, data, state and runtime directory with the
 * sockets, and the person's SSH directory. The person's acceptance does not lift it. -
 * `NO_ACCESS_LISTS`: Its file system has no access lists, without which the task could not work in
 * it. - `REPLACED`: Another directory stands at the path than the one the task was made with, or
 * than the one just judged.
 *
 * <p>The words known today; a reader passes over one it does not know.
 */
public final class HostDirectoryReason {
    /** NOT_ACCEPTED. */
    public static final String NOT_ACCEPTED = "NOT_ACCEPTED";

    /** NOT_THERE. */
    public static final String NOT_THERE = "NOT_THERE";

    /** NO_FOLDER. */
    public static final String NO_FOLDER = "NO_FOLDER";

    /** KEPT_CLOSED. */
    public static final String KEPT_CLOSED = "KEPT_CLOSED";

    /** NO_ACCESS_LISTS. */
    public static final String NO_ACCESS_LISTS = "NO_ACCESS_LISTS";

    /** REPLACED. */
    public static final String REPLACED = "REPLACED";

    private HostDirectoryReason() {
        throw new UnsupportedOperationException("Utility class");
    }
}
