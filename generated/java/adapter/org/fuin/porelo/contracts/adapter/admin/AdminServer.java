package org.fuin.porelo.contracts.adapter.admin;

import java.io.IOException;
import org.fuin.porelo.contracts.http.Call;

/** What serves Admin. */
public interface AdminServer {
    /**
     * Adds a deploy key; one with the same key already there is answered as it is, added false.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    AddDeployKeyAnswer addDeployKey(Call<AddDeployKeyRequest> call) throws IOException;

    /**
     * Creates a repository in an organization, or answers the one already there (created false):
     * url its https address. It is created empty, with no initial commit, and private as asked; its
     * default branch is main where the forge takes one at creation (Forgejo), and on GitHub the
     * first pushed branch becomes the default.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    CreateRepositoryAnswer createRepository(Call<CreateRepositoryRequest> call) throws IOException;

    /**
     * A repository's deploy keys; every page is read, and a list the forge repeats or does not end
     * is Failed.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    DeployKeysAnswer deployKeys(Call<DeployKeysRequest> call) throws IOException;

    /**
     * Removes a deploy key by id; one already gone is done.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    RemoveDeployKeyAnswer removeDeployKey(Call<RemoveDeployKeyRequest> call) throws IOException;
}
