package org.fuin.porelo.contracts.daemon.agents;

import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;

/**
 * Calls Agents.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record AgentsClient(HttpClient http) {

    /**
     * Starts an agent's own login on this machine, at most one per agent: one already running -
     * started here or by 'porelo vault login' in a terminal - is answered instead, with started
     * false.
     *
     * <p>The login is no task. It runs detached, the agent's login in the foreground of the
     * container's terminal under a holding process that offers no shell and keeps the container
     * until what the login wrote is collected, on the machine's own network and with the credential
     * being made inside it, so List, Watch and Screen never see it. A window attaches to it with
     * 'attach', run ON THAT MACHINE in a terminal; closing that terminal ends only the watching,
     * never the sign-in, which ends with the login or at its 30-minute limit. The container is
     * removed when the login ends. What the login makes is stored with what opened the vault when
     * it started, under the provider the agent's sign-in names.
     *
     * <p>Returns once the container runs, which the first time includes building the login image; a
     * second call while one is being prepared returns once that one runs. A login nobody finishes
     * within 30 minutes is stopped and removed.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public AgentSignInStartAnswer agentSignInStart(
            final AgentSignInStartRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.AGENT_SIGN_IN_START,
                            request,
                            AgentSignInStartAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw AgentsErrors.typed(ex);
        }
    }

    /**
     * Waits until an agent's sign-in ends, at most 30 minutes, and answers whether the vault holds
     * its credential then - read from the vault, never from how the login exited. At once when none
     * runs: after one that ended here, with its result; otherwise with what the vault holds.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public AgentSignInWaitAnswer agentSignInWait(
            final AgentSignInWaitRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.AGENT_SIGN_IN_WAIT,
                            request,
                            AgentSignInWaitAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw AgentsErrors.typed(ex);
        }
    }

    /**
     * Each installed agent's sign-in state, read from the vault once. A batch start asks this once
     * and signs in each agent that is NOT_SIGNED_IN, one after another, before it starts its tasks.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public AgentSignInsAnswer agentSignIns(final AgentSignInsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.AGENT_SIGN_INS, request, AgentSignInsAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw AgentsErrors.typed(ex);
        }
    }

    /**
     * The ecosystem adapters installed on this machine and, for a checkout, what each would place
     * there at a first start, found as FirstStart finds them: the account's own directory first,
     * then the packaged one, each asked Detect with the checkout's directory and the person's home.
     * Nothing is looked up (no Resolve, so nothing reaches the network but an adapter's telemetry),
     * and nothing is written, in the checkout or on the machine. A checkout of 'default' or of a
     * placed project is asked alike. A checkout in no git repository, or not named by its absolute
     * path, is FirstStartRefused with NOT_A_CHECKOUT.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public EcosystemsAnswer ecosystems(final EcosystemsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.ECOSYSTEMS, request, EcosystemsAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw AgentsErrors.typed(ex);
        }
    }

    /**
     * What this machine could install, from its own package source.
     *
     * <p>Nobody maintains a list: every agent package declares 'Provides: porelo-agent' and every
     * transport 'Provides: porelo-transport', so the repository is the catalogue and a package
     * published today is offered today. The names here are always real packages, never the virtual
     * one - a virtual package with several providers cannot be installed by its own name.
     *
     * <p>The message filter is deliberately absent. It is not one of a kind to choose from: it is
     * the one thing without which nothing leaves, and it is always installed.
     *
     * <p>As fresh as the machine's last index refresh, which needs root and is not done here.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public InstallableAnswer installable(final InstallableRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.INSTALLABLE, request, InstallableAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw AgentsErrors.typed(ex);
        }
    }

    /**
     * The models a provider offers this machine, for a person to pick a start's model from.
     *
     * <p>Asked of the provider with the credential the vault holds for it, at the path and in the
     * shape its provider file's 'models' section names (a provider's paged list, another's with
     * each model's efforts), never with a key a caller hands over. A provider list wins, including
     * an empty one. Where it gives no list or the ask fails, the selected agent's declared models
     * for this provider answer instead. Without either list, "none" has no models. A provider list
     * is kept on this machine for an hour; a provider is asked at most once a minute, one read at a
     * time, and within that minute its last answer or failure is given again. The agent's static
     * list makes no request, needs no vault unlock, and is neither kept nor limited per minute; it
     * is available with a shut vault. Read-only: it starts no task and changes no file.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ModelsAnswer models(final ModelsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.MODELS, request, ModelsAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw AgentsErrors.typed(ex);
        }
    }

    /**
     * Which model providers this machine has, and which of them work could start against.
     *
     * <p>The read half of authentication, and it carries no secret: names, kinds and whether
     * something is stored, never a value.
     *
     * <p>Cheap in the ordinary case. It consults the installed agents only when the vault holds a
     * name that is not a provider's - the one situation where the key below can be an agent's name
     * - so a vault written by a current Porelo costs nothing extra.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ProvidersAnswer providers(final ProvidersRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.PROVIDERS, request, ProvidersAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw AgentsErrors.typed(ex);
        }
    }
}
