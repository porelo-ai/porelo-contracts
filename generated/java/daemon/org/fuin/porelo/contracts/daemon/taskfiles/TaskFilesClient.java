package org.fuin.porelo.contracts.daemon.taskfiles;

import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;

/**
 * Calls TaskFiles.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record TaskFilesClient(HttpClient http) {

    /**
     * Hands a file to a running task. It appears in the container as /porelo/files/&lt;name&gt;,
     * owned by root and readable by the agent, which cannot change or remove it, and it appears
     * whole or not at all: nothing reaches the task until the last part has arrived and the
     * content's sha256 is what the caller said.
     *
     * <p>In parts, because a reply is one message: a whole request, the JSON around 'part'
     * included, may be at most 8 MiB (8 388 608 bytes), so a part's base64 stays below about 8 000
     * 000 characters. Any part from 1 byte up is accepted; parts of at most 2 MiB decoded are
     * recommended, and a client on a slow link sends smaller ones. Every part repeats name, bytes
     * and sha256, and 'offset' is where it starts. A client on another machine carries bytes over
     * this, never a path, so the same call works from anywhere the socket reaches.
     *
     * <p>A part whose offset is not what the daemon holds for that name, bytes and sha256 is
     * refused as PartOutOfOrder, which says where to go on: a client resumes there after a lost
     * connection. A hand-in nobody continues for 10 minutes is dropped, and the record says nothing
     * of it - it never reached the task. A second hand-in of the same name with other bytes or
     * sha256 while one is in flight is refused as HandInInProgress. A file HandInFetched is handing
     * in never holds this call back, whatever its name.
     *
     * <p>A name already in /porelo/files is replaced, and the record says so. The task must be
     * running. Nothing comes back out of a task through this or any other method here.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public HandInAnswer handIn(final HandInRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.HAND_IN, request, HandInAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskFilesErrors.typed(ex);
        }
    }

    /**
     * Hands a file a task's porelo-mcp fetched into that task, and says from which address. Served
     * only on a task's own socket, and only for that task, which is the socket's and never a
     * parameter; any other socket answers MethodNotFound and its description lacks the call.
     *
     * <p>The file appears, its parts are sent and resumed, and a call is refused as HandIn says.
     * Every part repeats from too. One fetched file at a time is handed into a task: while one is
     * unfinished, a part of another name, or of the same name with other bytes, sha256 or from, is
     * refused as HandInInProgress, which names the unfinished one. One nobody continues for 10
     * minutes is dropped, as with HandIn. from is kept and shown as porelo-mcp said it, never
     * checked against what was fetched.
     *
     * <p>A fetched file replaces only a fetched one: a name that holds a person's or Porelo's file
     * is refused as FileNameRefused, also with the last part when that file came while the parts
     * were sent.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public HandInFetchedAnswer handInFetched(
            final HandInFetchedRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(Operation.HAND_IN_FETCHED, request, HandInFetchedAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw TaskFilesErrors.typed(ex);
        }
    }

    /**
     * Every hand-in, replacement and removal under a task's name, oldest first: of every run that
     * carried the name, told apart by 'run' - and also after the task is gone, since the record is
     * kept in the state directory. It names the files and never holds their content. It records
     * what these methods did; a file copied into a container by other means is not in it.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public HandInsAnswer handIns(final HandInsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.HAND_INS, request, HandInsAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskFilesErrors.typed(ex);
        }
    }

    /**
     * Takes a handed-in file out of /porelo/files again. The task must be running.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public TakeBackAnswer takeBack(final TakeBackRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.TAKE_BACK, request, TakeBackAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskFilesErrors.typed(ex);
        }
    }
}
