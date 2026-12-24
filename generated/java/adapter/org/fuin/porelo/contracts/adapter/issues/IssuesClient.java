package org.fuin.porelo.contracts.adapter.issues;

import java.util.function.Predicate;
import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;
import org.jspecify.annotations.Nullable;

/**
 * Calls Issues.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record IssuesClient(HttpClient http) {

    /**
     * Sends the file at path to the tracker as an attachment and answers its address. It writes
     * nothing into the issue: the caller writes the address into the issue's body with its next
     * Execute.
     *
     * <p>Asked for a stream, an event with continues true carries nothing and says only that the
     * transfer goes on; the last one carries the answer.
     *
     * <p>A path, name, type or size that is not taken is Invalid before anything is sent; its
     * message names the types taken. An issue the tracker does not know is NotFound with what
     * "issue". A board that takes no attachments answers NotSupported with function "attachments",
     * as an adapter without this function does. Where the answer to the upload was lost, the call
     * is Unreachable and whether the tracker kept the file is unknown; as nothing links it, the
     * caller may attach again.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public AttachAnswer attach(final AttachRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.ATTACH, request, AttachAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * Sends the file at path to the tracker as an attachment and answers its address. It writes
     * nothing into the issue: the caller writes the address into the issue's body with its next
     * Execute.
     *
     * <p>Asked for a stream, an event with continues true carries nothing and says only that the
     * transfer goes on; the last one carries the answer.
     *
     * <p>A path, name, type or size that is not taken is Invalid before anything is sent; its
     * message names the types taken. An issue the tracker does not know is NotFound with what
     * "issue". A board that takes no attachments answers NotSupported with function "attachments",
     * as an adapter without this function does. Where the answer to the upload was lost, the call
     * is Unreachable and whether the tracker kept the file is unknown; as nothing links it, the
     * caller may attach again.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable AttachAnswer attach(
            final AttachRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<AttachAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<AttachAnswer> last =
                    http.stream(Operation.ATTACH, request, AttachAnswer::read, limits, more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * The poll, one call: runs the soft refresh (one quick check of the tracker, reads of only what
     * moved), then answers from the cache the issues whose cache time is after the token's time,
     * the issues that left after it, and a new token. whole is true when the token is from before
     * the last hard refresh or one the adapter never gave; then changed is the whole board. failed
     * names the scopes whose read the tracker refused, read again by the next soft refresh; a
     * failure of the quick check itself is an error, and the caller keeps its token.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ChangedSinceAnswer changedSince(final ChangedSinceRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.CHANGED_SINCE, request, ChangedSinceAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * The poll, one call: runs the soft refresh (one quick check of the tracker, reads of only what
     * moved), then answers from the cache the issues whose cache time is after the token's time,
     * the issues that left after it, and a new token. whole is true when the token is from before
     * the last hard refresh or one the adapter never gave; then changed is the whole board. failed
     * names the scopes whose read the tracker refused, read again by the next soft refresh; a
     * failure of the quick check itself is an error, and the caller keeps its token.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable ChangedSinceAnswer changedSince(
            final ChangedSinceRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<ChangedSinceAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<ChangedSinceAnswer> last =
                    http.stream(
                            Operation.CHANGED_SINCE,
                            request,
                            ChangedSinceAnswer::read,
                            limits,
                            more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * The comments of one issue.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public CommentsAnswer comments(final CommentsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.COMMENTS, request, CommentsAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * The comments of one issue.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable CommentsAnswer comments(
            final CommentsRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<CommentsAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<CommentsAnswer> last =
                    http.stream(Operation.COMMENTS, request, CommentsAnswer::read, limits, more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * Never fails for what the tracker answers: every batch has its result. Checks the tracker once
     * before a batch and checks the batch's expectations against the cache just brought up to date;
     * a stale expectation is answered conflict, with nothing sent. Nothing is read back after a
     * write. Asked for a stream, the results come in events under the bound of one event, in the
     * batches' order; a result too large for one event comes without its issues, which the caller
     * reads by name. withinMillis is how long the whole call may take, counted from its arrival,
     * its wait for another call of the board included. Once it is over nothing more is sent: a
     * batch still waiting is notWritten, a command not sent is notSent, one sent without a clear
     * answer is unknown.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ExecuteAnswer execute(final ExecuteRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.EXECUTE, request, ExecuteAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * Never fails for what the tracker answers: every batch has its result. Checks the tracker once
     * before a batch and checks the batch's expectations against the cache just brought up to date;
     * a stale expectation is answered conflict, with nothing sent. Nothing is read back after a
     * write. Asked for a stream, the results come in events under the bound of one event, in the
     * batches' order; a result too large for one event comes without its issues, which the caller
     * reads by name. withinMillis is how long the whole call may take, counted from its arrival,
     * its wait for another call of the board included. Once it is over nothing more is sent: a
     * batch still waiting is notWritten, a command not sent is notSent, one sent without a clear
     * answer is unknown.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable ExecuteAnswer execute(
            final ExecuteRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<ExecuteAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<ExecuteAnswer> last =
                    http.stream(Operation.EXECUTE, request, ExecuteAnswer::read, limits, more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * Writes an attachment of an issue into the file into and answers what it is. The caller owns
     * the file afterwards; when the call fails, the adapter removes what it wrote of it.
     *
     * <p>Asked for a stream, an event with continues true carries nothing and says only that the
     * transfer goes on; the last one carries the answer.
     *
     * <p>Only an address the issue's body links now is fetched, read from the tracker for this
     * call; every other one is NotFound with what "attachment", and an issue the tracker does not
     * know is NotFound with what "issue". Where the adapter itself wrote that body shortly before
     * and the tracker does not show the link yet, it reads again until it does, for up to 60
     * seconds, and only then answers NotFound. A path that is not taken, or an attachment larger
     * than limits.attachment allows, is Invalid. An attachment the tracker gives no program is
     * Refused, and its message says why in words for a person. A board that takes no attachments
     * answers NotSupported with function "attachments", as an adapter without this function does.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public FetchAnswer fetch(final FetchRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.FETCH, request, FetchAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * Writes an attachment of an issue into the file into and answers what it is. The caller owns
     * the file afterwards; when the call fails, the adapter removes what it wrote of it.
     *
     * <p>Asked for a stream, an event with continues true carries nothing and says only that the
     * transfer goes on; the last one carries the answer.
     *
     * <p>Only an address the issue's body links now is fetched, read from the tracker for this
     * call; every other one is NotFound with what "attachment", and an issue the tracker does not
     * know is NotFound with what "issue". Where the adapter itself wrote that body shortly before
     * and the tracker does not show the link yet, it reads again until it does, for up to 60
     * seconds, and only then answers NotFound. A path that is not taken, or an attachment larger
     * than limits.attachment allows, is Invalid. An attachment the tracker gives no program is
     * Refused, and its message says why in words for a person. A board that takes no attachments
     * answers NotSupported with function "attachments", as an adapter without this function does.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable FetchAnswer fetch(
            final FetchRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<FetchAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<FetchAnswer> last =
                    http.stream(Operation.FETCH, request, FetchAnswer::read, limits, more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * The issues named and, as related asks, those that stand to them; missing names the references
     * the tracker does not know.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public IssuesAnswer issues(final IssuesRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.ISSUES, request, IssuesAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * The issues named and, as related asks, those that stand to them; missing names the references
     * the tracker does not know.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable IssuesAnswer issues(
            final IssuesRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<IssuesAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<IssuesAnswer> last =
                    http.stream(Operation.ISSUES, request, IssuesAnswer::read, limits, more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * The labels of one scope, answered once.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public LabelsAnswer labels(final LabelsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.LABELS, request, LabelsAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * The hard refresh, for a person's reload alone: throws the cache away, reads every
     * repository's issues, the project's items with their values, the project fields and the
     * organization's issue field definitions anew into it, and answers the board as WholeBoard
     * does, with a token that is the cache time of that read.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ReloadAnswer reload(final ReloadRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.RELOAD, request, ReloadAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * The hard refresh, for a person's reload alone: throws the cache away, reads every
     * repository's issues, the project's items with their values, the project fields and the
     * organization's issue field definitions anew into it, and answers the board as WholeBoard
     * does, with a token that is the cache time of that read.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable ReloadAnswer reload(
            final ReloadRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<ReloadAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<ReloadAnswer> last =
                    http.stream(Operation.RELOAD, request, ReloadAnswer::read, limits, more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * What the board holds, answered once.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public SchemaAnswer schema(final SchemaRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.SCHEMA, request, SchemaAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * Every open issue of the board's scopes that is no item: the whole picture only, never a
     * change.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public UnlistedAnswer unlisted(final UnlistedRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.UNLISTED, request, UnlistedAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * Every open issue of the board's scopes that is no item: the whole picture only, never a
     * change.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable UnlistedAnswer unlisted(
            final UnlistedRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<UnlistedAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<UnlistedAnswer> last =
                    http.stream(Operation.UNLISTED, request, UnlistedAnswer::read, limits, more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * WholeBoard and ChangedSince cover the board's items, the open issues of the board's scopes
     * that are no items, and the issues off the board that an item waits on; Issue.onBoard tells
     * them apart. WholeBoard answers the board from the cache alone, asking the tracker nothing,
     * with a token that is the cache time of the answer; a cache that holds nothing, or one whose
     * data structures changed version, is read anew first.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public WholeBoardAnswer wholeBoard(final WholeBoardRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.WHOLE_BOARD, request, WholeBoardAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }

    /**
     * WholeBoard and ChangedSince cover the board's items, the open issues of the board's scopes
     * that are no items, and the issues off the board that an item waits on; Issue.onBoard tells
     * them apart. WholeBoard answers the board from the cache alone, asking the tracker nothing,
     * with a token that is the cache time of the answer; a cache that holds nothing, or one whose
     * data structures changed version, is read anew first.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable WholeBoardAnswer wholeBoard(
            final WholeBoardRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<WholeBoardAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<WholeBoardAnswer> last =
                    http.stream(
                            Operation.WHOLE_BOARD, request, WholeBoardAnswer::read, limits, more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw IssuesErrors.typed(ex);
        }
    }
}
