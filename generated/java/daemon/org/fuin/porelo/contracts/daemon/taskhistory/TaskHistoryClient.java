package org.fuin.porelo.contracts.daemon.taskhistory;

import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;

/**
 * Calls TaskHistory.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record TaskHistoryClient(HttpClient http) {

    /**
     * Keeps a task's logs, and what Porelo says about it, in one archive on this machine.
     *
     * <p>Written under $XDG_STATE_HOME/porelo/archives/, readable by the account only, as 'porelo
     * task logs &lt;task&gt; --zip' writes it: the helpers' logs and events.jsonl, the task's
     * status, files and talk log as text, and SHA256SUMS. A daemon has no current directory, so it
     * is written there and 'path' says where; an interface offers to save it from there. What the
     * agent itself printed (task.log) goes in only with 'withAgentOutput', since it may hold
     * confidential data.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public LogArchiveAnswer logArchive(final LogArchiveRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.LOG_ARCHIVE, request, LogArchiveAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw TaskHistoryErrors.typed(ex);
        }
    }

    /**
     * A task log's lines before a position, for a client scrolling up past what Tail sent. A page,
     * not a stream; the client asks again with the offset it got. A page fits one message as sent,
     * escaped and formatted: fewer lines than asked when they are long, and one line too long alone
     * comes cut.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public LogBeforeAnswer logBefore(final LogBeforeRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.LOG_BEFORE, request, LogBeforeAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskHistoryErrors.typed(ex);
        }
    }

    /**
     * Which logs a task has.
     *
     * <p>Ask rather than assume: what a task writes depends on what it started - a task with no
     * gate has no gate.log, one run with --clearance off has no clearance.log - so a client holding
     * a list of names would show an empty viewer for a file that was never going to exist, and
     * would never show one a later release adds. Empty for a task whose state directory is gone,
     * which is what removal does.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public LogsAnswer logs(final LogsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.LOGS, request, LogsAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskHistoryErrors.typed(ex);
        }
    }

    /**
     * The rest of one record's tool calls, page by page, in the record's order, for the record as
     * Records answered it. Each page fits one message; next is absent when this page holds the
     * record's last call.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public RecordCallsAnswer recordCalls(final RecordCallsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.RECORD_CALLS, request, RecordCallsAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw TaskHistoryErrors.typed(ex);
        }
    }

    /**
     * Answers a project's task records whose task ended at since or later, or works still, removed
     * tasks' among them, oldest start first. since is ISO-8601: a time with its offset, or a date
     * in the machine's zone. An empty project or a since that is no time answers InvalidParameter.
     * Read as the person, never from a task's socket. A reply fits one message. What does not fit
     * comes in pages: next is present when more records follow, and Records with the same project
     * and since and with from set to that next answers them; the pages together give every record
     * once, in order. A record too large alone for one message comes first in its page, alone, with
     * its first calls and toolCallsNext. Records started after the first page was read (asOf) are
     * left to the next Records without from; a record already answered that changes meanwhile is
     * not answered again. A later page is answered from the records the first page read, which the
     * daemon keeps five minutes (the 4 newest readings, at most 64 MiB of them together), so a run
     * of pages reads the record files once; a page whose reading is no longer kept reads them
     * again. A from whose record is then no longer stored answers RecordChanged; a from that is no
     * RecordsFrom the daemon gave answers InvalidParameter naming from.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public RecordsAnswer records(final RecordsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.RECORDS, request, RecordsAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskHistoryErrors.typed(ex);
        }
    }

    /**
     * A terminal session's earlier output, from the recording porelod keeps of it, for scrolling
     * past the lines Screen gives. Output older than the recording's start, which is kept as
     * records.kept_days says, answers atStart true.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ScreenBeforeAnswer screenBefore(final ScreenBeforeRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.SCREEN_BEFORE, request, ScreenBeforeAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw TaskHistoryErrors.typed(ex);
        }
    }

    /**
     * Reads current usage or the last retained record of a removed task, without network access.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public UsageAnswer usage(final UsageRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.USAGE, request, UsageAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskHistoryErrors.typed(ex);
        }
    }
}
