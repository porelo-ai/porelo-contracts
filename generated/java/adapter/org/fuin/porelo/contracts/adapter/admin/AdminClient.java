package org.fuin.porelo.contracts.adapter.admin;

import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;

/**
 * Calls Admin.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record AdminClient(HttpClient http) {

    /**
     * Adds a deploy key; one with the same key already there is answered as it is, added false.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public AddDeployKeyAnswer addDeployKey(final AddDeployKeyRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.ADD_DEPLOY_KEY, request, AddDeployKeyAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw AdminErrors.typed(ex);
        }
    }

    /**
     * Creates a repository in an organization, or answers the one already there (created false):
     * url its https address. It is created empty, with no initial commit, and private as asked; its
     * default branch is main where the forge takes one at creation (Forgejo), and on GitHub the
     * first pushed branch becomes the default.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public CreateRepositoryAnswer createRepository(
            final CreateRepositoryRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.CREATE_REPOSITORY,
                            request,
                            CreateRepositoryAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw AdminErrors.typed(ex);
        }
    }

    /**
     * A repository's deploy keys; every page is read, and a list the forge repeats or does not end
     * is Failed.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public DeployKeysAnswer deployKeys(final DeployKeysRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.DEPLOY_KEYS, request, DeployKeysAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw AdminErrors.typed(ex);
        }
    }

    /**
     * Removes a deploy key by id; one already gone is done.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public RemoveDeployKeyAnswer removeDeployKey(
            final RemoveDeployKeyRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.REMOVE_DEPLOY_KEY,
                            request,
                            RemoveDeployKeyAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw AdminErrors.typed(ex);
        }
    }
}
