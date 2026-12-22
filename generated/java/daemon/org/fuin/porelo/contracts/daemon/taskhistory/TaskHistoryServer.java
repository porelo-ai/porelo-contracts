package org.fuin.porelo.contracts.daemon.taskhistory;

import java.io.IOException;
import org.fuin.porelo.contracts.http.Call;

/** What serves TaskHistory. */
public interface TaskHistoryServer {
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
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    LogArchiveAnswer logArchive(Call<LogArchiveRequest> call) throws IOException;

    /**
     * A task log's lines before a position, for a client scrolling up past what Tail sent. A page,
     * not a stream; the client asks again with the offset it got. A page fits one message as sent,
     * escaped and formatted: fewer lines than asked when they are long, and one line too long alone
     * comes cut.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    LogBeforeAnswer logBefore(Call<LogBeforeRequest> call) throws IOException;

    /**
     * Which logs a task has.
     *
     * <p>Ask rather than assume: what a task writes depends on what it started - a task with no
     * gate has no gate.log, one run with --clearance off has no clearance.log - so a client holding
     * a list of names would show an empty viewer for a file that was never going to exist, and
     * would never show one a later release adds. Empty for a task whose state directory is gone,
     * which is what removal does.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    LogsAnswer logs(Call<LogsRequest> call) throws IOException;

    /**
     * The rest of one record's tool calls, page by page, in the record's order, for the record as
     * Records answered it. Each page fits one message; next is absent when this page holds the
     * record's last call.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    RecordCallsAnswer recordCalls(Call<RecordCallsRequest> call) throws IOException;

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
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    RecordsAnswer records(Call<RecordsRequest> call) throws IOException;

    /**
     * A terminal session's earlier output, from the recording porelod keeps of it, for scrolling
     * past the lines Screen gives. Output older than the recording's start, which is kept as
     * records.kept_days says, answers atStart true.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ScreenBeforeAnswer screenBefore(Call<ScreenBeforeRequest> call) throws IOException;

    /**
     * Reads current usage or the last retained record of a removed task, without network access.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    UsageAnswer usage(Call<UsageRequest> call) throws IOException;
}
