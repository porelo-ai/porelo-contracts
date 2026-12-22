package org.fuin.porelo.contracts.daemon.taskreports;

import java.util.function.Predicate;
import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;
import org.jspecify.annotations.Nullable;

/**
 * Calls TaskReports.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record TaskReportsClient(HttpClient http) {

    /**
     * The task's own declaration of how its work ended, carried only by a task socket whose
     * project's mcp.methods includes Done. task must be that socket's task, never even a child or
     * another project. A call over the person's socket, or naming anybody else, is NotItsOwn.
     * outcome defaults to DONE. why is the one free text accepted: at most 1024 UTF-8 bytes, one
     * line, no control characters, refused rather than trimmed or cut. BLOCKED requires a non-blank
     * why; DONE without why stores "". It reaches only the task's reader, never another agent's
     * prompt. Task sockets without Logs or Tail receive no ended in List or Watch. The daemon
     * stores outcome, why and its time in its private durable task record, outside the mailbox
     * mount. A declared DONE gives stopped or IDLE work activity DONE and state "done"; BLOCKED
     * leaves activity as observed. Work that resumes output is WORKING again without losing the
     * declaration; ENDED is unchanged. A later start clears the declaration. This replaces no
     * completion message to the room, and neither stops nor removes the container.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public DoneAnswer done(final DoneRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.DONE, request, DoneAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskReportsErrors.typed(ex);
        }
    }

    /**
     * The task reports back to whoever started it: plain text and a one-line kind, kept with the
     * task's records and numbered in the task's own sequence. On the task socket only, when the
     * project's limits.reports is above 0 and its mcp.methods includes Report; past the bound,
     * NotAllowed names it. task must be that socket's task, else NotItsOwn. Porelo passes kind
     * through unread and never checks it.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ReportAnswer report(final ReportRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.REPORT, request, ReportAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskReportsErrors.typed(ex);
        }
    }

    /**
     * The reports after `after` (all when absent), oldest first, at most 1 MiB; `more` when some
     * were left out. Kept as long as the task's records (records.kept_days), a removed task's
     * included. Porelo keeps nothing about who read what: a reader keeps the last seq it took. last
     * is the task's last sequence number.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ReportsAnswer reports(final ReportsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.REPORTS, request, ReportsAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskReportsErrors.typed(ex);
        }
    }

    /**
     * The task's kept drafts, oldest first, then, asked for a stream, one answer per change: a new
     * draft, or one it was sent pushed out, again with dropped: true; each change is sent once. A
     * draft kept and pushed out again between two looks, about twice a second, may never be sent.
     * Without a stream it answers once with every kept draft. The drafts of a removed task are kept
     * too: neither removing the task nor records.kept_days removes them, only limits.shown pushes
     * them out. Never over a task socket.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ShownAnswer shown(final ShownRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.SHOWN, request, ShownAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskReportsErrors.typed(ex);
        }
    }

    /**
     * The task's kept drafts, oldest first, then, asked for a stream, one answer per change: a new
     * draft, or one it was sent pushed out, again with dropped: true; each change is sent once. A
     * draft kept and pushed out again between two looks, about twice a second, may never be sent.
     * Without a stream it answers once with every kept draft. The drafts of a removed task are kept
     * too: neither removing the task nor records.kept_days removes them, only limits.shown pushes
     * them out. Never over a task socket.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable ShownAnswer shown(
            final ShownRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<ShownAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<ShownAnswer> last =
                    http.stream(Operation.SHOWN, request, ShownAnswer::read, limits, more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw TaskReportsErrors.typed(ex);
        }
    }

    /**
     * The kept bytes of one draft from offset (0 when absent), standard base64, at most 262,144
     * bytes decoded per answer; more when bytes follow. NoSuchDraft for a number not kept. Never
     * over a task socket.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ShownContentAnswer shownContent(final ShownContentRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.SHOWN_CONTENT, request, ShownContentAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw TaskReportsErrors.typed(ex);
        }
    }
}
