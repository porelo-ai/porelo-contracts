package org.fuin.porelo.contracts.adapter.build;

import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;

/**
 * Calls Build.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record BuildClient(HttpClient http) {

    /**
     * What the build of one commit did. runs names each run of the commit at every answer, also
     * while queued or running; absent from a reader from before, which Porelo hears as none. jobs
     * is every job the forge reports for the commit, in its order, once the verdict is "failure" or
     * final - empty while queued or running, and for "unknown" - at most 50. logs says which of
     * them carry their log: "none" downloads no log, "failure" each failed job's, "all" every job's
     * once the verdict is final; absent, "failure".
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public BuildAnswer build(final BuildRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.BUILD, request, BuildAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw BuildErrors.typed(ex);
        }
    }

    /**
     * The commit a branch points at; "" when the forge has no such branch.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public HeadAnswer head(final HeadRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.HEAD, request, HeadAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw BuildErrors.typed(ex);
        }
    }
}
