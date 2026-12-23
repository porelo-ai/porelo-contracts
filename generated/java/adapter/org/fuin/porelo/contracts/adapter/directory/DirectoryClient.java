package org.fuin.porelo.contracts.adapter.directory;

import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;

/**
 * Calls Directory.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record DirectoryClient(HttpClient http) {

    /**
     * The SSH host keys the forge publishes for the host its repositories are reached at over ssh,
     * of every type, each as "&lt;type&gt; &lt;base64&gt;", such as "ssh-ed25519 &lt;base64&gt;".
     * It takes no token, since a forge publishes them openly, and asks over https, never by ssh. An
     * empty list means that the forge publishes none; keys that could not be read are an error,
     * never an empty list. An adapter whose forge publishes none leaves the function out.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public HostKeysAnswer hostKeys(final HostKeysRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.HOST_KEYS, request, HostKeysAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw DirectoryErrors.typed(ex);
        }
    }

    /**
     * Whether an installation token sees at least one repository; GitHub only (a forge without
     * installations leaves the function out).
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public InstallationAnswer installation(final InstallationRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.INSTALLATION, request, InstallationAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw DirectoryErrors.typed(ex);
        }
    }

    /**
     * A person's public SSH keys of one kind; only Ed25519 keys, each as "ssh-ed25519
     * &lt;base64&gt;". With a token the adapter may ask the forge's API with it; a forge that
     * answers without one may be asked without it. Without one it reads what the instance shows
     * without a token, and where it cannot it answers CredentialRefused. authentication: the keys
     * the person signs in with; signing: the keys the forge lists for commit signing. A forge that
     * lists no signing keys leaves kind signing out: such a call answers
     * NotSupported("keys:signing").
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public KeysAnswer keys(final KeysRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.KEYS, request, KeysAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw DirectoryErrors.typed(ex);
        }
    }

    /**
     * How a person stands in an organization. login absent asks for the account the token stands
     * for.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public MembershipAnswer membership(final MembershipRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.MEMBERSHIP, request, MembershipAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw DirectoryErrors.typed(ex);
        }
    }

    /**
     * A person's public profile. With a token the adapter may ask the forge's API with it; a forge
     * that answers without one may be asked without it. Without one it reads what the instance
     * shows without a token, and where it cannot (such as a Forgejo profile) it answers
     * CredentialRefused. Absent fields are those the forge does not show.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ProfileAnswer profile(final ProfileRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.PROFILE, request, ProfileAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw DirectoryErrors.typed(ex);
        }
    }

    /**
     * How far the token reaches for each thing a move asks of it in an organization, changing
     * nothing; one entry per need, in the order members, administration, contents, workflows.
     * permission is the forge's own name for it, for display only. A refusal for want of the
     * permission is missing; a rate limit or a single sign-on refusal is unknown. The adapter
     * decides which read answers each need.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ReachAnswer reach(final ReachRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.REACH, request, ReachAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw DirectoryErrors.typed(ex);
        }
    }

    /**
     * One page of the repositories the token's account reaches, its own and those of others and of
     * organizations alike; cursor absent for the first page, absent in the answer after the last
     * one. search keeps the repositories whose fullName holds it, case ignored. The adapter applies
     * it to each page the forge answered, so a page may hold fewer rows or none and still carry a
     * cursor: only an absent cursor ends the listing. A cursor the adapter did not give answers
     * Failed before any request.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ReachableAnswer reachable(final ReachableRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.REACHABLE, request, ReachableAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw DirectoryErrors.typed(ex);
        }
    }

    /**
     * One page of an organization's repositories; cursor absent for the first page, absent in the
     * answer after the last. originalUrl is the address a mirror was made from, absent for one that
     * is no mirror.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public RepositoriesAnswer repositories(final RepositoriesRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.REPOSITORIES, request, RepositoriesAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw DirectoryErrors.typed(ex);
        }
    }

    /**
     * The newest commit of a repository's default branch, a full commit id; absent for an empty
     * repository. repository is the repository's https or ssh address.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public RevisionAnswer revision(final RevisionRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.REVISION, request, RevisionAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw DirectoryErrors.typed(ex);
        }
    }
}
