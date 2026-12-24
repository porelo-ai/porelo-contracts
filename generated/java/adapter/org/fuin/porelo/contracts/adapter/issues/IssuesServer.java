package org.fuin.porelo.contracts.adapter.issues;

import java.io.IOException;
import org.fuin.porelo.contracts.http.Answers;
import org.fuin.porelo.contracts.http.Call;

/** What serves Issues. */
public interface IssuesServer {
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
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void attach(Call<AttachRequest> call, Answers<? super AttachAnswer> answers) throws IOException;

    /**
     * The poll, one call: runs the soft refresh (one quick check of the tracker, reads of only what
     * moved), then answers from the cache the issues whose cache time is after the token's time,
     * the issues that left after it, and a new token. whole is true when the token is from before
     * the last hard refresh or one the adapter never gave; then changed is the whole board. failed
     * names the scopes whose read the tracker refused, read again by the next soft refresh; a
     * failure of the quick check itself is an error, and the caller keeps its token.
     *
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void changedSince(Call<ChangedSinceRequest> call, Answers<? super ChangedSinceAnswer> answers)
            throws IOException;

    /**
     * The comments of one issue.
     *
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void comments(Call<CommentsRequest> call, Answers<? super CommentsAnswer> answers)
            throws IOException;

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
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void execute(Call<ExecuteRequest> call, Answers<? super ExecuteAnswer> answers)
            throws IOException;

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
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void fetch(Call<FetchRequest> call, Answers<? super FetchAnswer> answers) throws IOException;

    /**
     * The issues named and, as related asks, those that stand to them; missing names the references
     * the tracker does not know.
     *
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void issues(Call<IssuesRequest> call, Answers<? super IssuesAnswer> answers) throws IOException;

    /**
     * The labels of one scope, answered once.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    LabelsAnswer labels(Call<LabelsRequest> call) throws IOException;

    /**
     * The hard refresh, for a person's reload alone: throws the cache away, reads every
     * repository's issues, the project's items with their values, the project fields and the
     * organization's issue field definitions anew into it, and answers the board as WholeBoard
     * does, with a token that is the cache time of that read.
     *
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void reload(Call<ReloadRequest> call, Answers<? super ReloadAnswer> answers) throws IOException;

    /**
     * What the board holds, answered once.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    SchemaAnswer schema(Call<SchemaRequest> call) throws IOException;

    /**
     * Every open issue of the board's scopes that is no item: the whole picture only, never a
     * change.
     *
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void unlisted(Call<UnlistedRequest> call, Answers<? super UnlistedAnswer> answers)
            throws IOException;

    /**
     * WholeBoard and ChangedSince cover the board's items, the open issues of the board's scopes
     * that are no items, and the issues off the board that an item waits on; Issue.onBoard tells
     * them apart. WholeBoard answers the board from the cache alone, asking the tracker nothing,
     * with a token that is the cache time of the answer; a cache that holds nothing, or one whose
     * data structures changed version, is read anew first.
     *
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void wholeBoard(Call<WholeBoardRequest> call, Answers<? super WholeBoardAnswer> answers)
            throws IOException;
}
