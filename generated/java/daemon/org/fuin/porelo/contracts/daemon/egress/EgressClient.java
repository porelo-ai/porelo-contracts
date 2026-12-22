package org.fuin.porelo.contracts.daemon.egress;

import java.util.function.Predicate;
import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;
import org.jspecify.annotations.Nullable;

/**
 * Calls Egress.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record EgressClient(HttpClient http) {

    /**
     * Answers one prompt.
     *
     * <p>A task that is not running has no watcher to tell, and that is refused rather than
     * accepted and dropped: an answer that goes nowhere leaves the operator believing they
     * unblocked something.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public DecideAnswer decide(final DecideRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.DECIDE, request, DecideAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw EgressErrors.typed(ex);
        }
    }

    /**
     * What a project may reach, and who granted each host.
     *
     * <p>The agent's own hosts and its provider's are included, because what an operator wants to
     * know is what a task will reach and half of it is not in the project file. Which agent that is
     * follows the same rule a run does: the one named, the repository's, or the only one installed.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public EgressAnswer egress(final EgressRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.EGRESS, request, EgressAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw EgressErrors.typed(ex);
        }
    }

    /**
     * Takes names back from a running task, and optionally says what to write into its project
     * file.
     *
     * <p>THIS STOPS NEW CONNECTIONS AND NOT THE ONES ALREADY RUNNING. The name stops resolving and
     * its recorded addresses come out of the firewall, so nothing new can be reached - but the
     * ruleset accepts established traffic without consulting the set again, so a transfer in
     * progress runs to its end. Do not render this as "the host is now unreachable": it is not,
     * yet. If a transfer has to stop, stopping the task is what does that.
     *
     * <p>The addresses removed are the ones recorded when each grant was applied, never the answer
     * to resolving the name again now - a CDN or round-robin answers the daemon and the container
     * differently, and the addresses that differ are exactly the ones that would be left open.
     *
     * <p>'scope' is required, exactly as for WidenTask. Narrowing only the run when somebody meant
     * the project too leaves the next task starting with the host still open.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public NarrowTaskAnswer narrowTask(final NarrowTaskRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.NARROW_TASK, request, NarrowTaskAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw EgressErrors.typed(ex);
        }
    }

    /**
     * Blocked connections from every running task, as they happen.
     *
     * <p>Streaming only: answering this once would look like it worked and then deliver nothing
     * ever again, so a call that asks for no stream is refused.
     *
     * <p>One subscription covers every task, including tasks started after the call - an interface
     * does not discover and connect to each task's own socket.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable PromptsAnswer prompts(
            final PromptsRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<PromptsAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<PromptsAnswer> last =
                    http.stream(Operation.PROMPTS, request, PromptsAnswer::read, limits, more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw EgressErrors.typed(ex);
        }
    }

    /**
     * What a task on this machine can reach, hold, spend and produce, and what bounds each.
     *
     * <p>The rows are the page "How far a task can get", in its order: its tables' rows, then the
     * paths it says are not bounded. A test holds the two together, so an interface showing this
     * shows what an operator reading the page is told.
     *
     * <p>With a task, every row is answered for that task: the names its run was granted and not
     * taken back, what its clearance mode does with an undeclared reach, and an authority it was
     * handed.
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
            throw EgressErrors.typed(ex);
        }
    }

    /**
     * Turns enforcement on or off on a task that is already running.
     *
     * <p>Deliberately not WidenTask with a special value. Those grant and withdraw names, and that
     * the firewall stays loaded is what they mean; folding "stop asking about anything" into them
     * would make one method mean two unrelated things, and the quiet one would be the dangerous
     * one.
     *
     * <p>What it cannot undo: turning enforcement off does not recall a connection that was already
     * refused - the packet was dropped and nothing retries it - and turning it back on does not
     * recall anything waved through while it was off. The ruleset is loaded throughout, so this
     * never opens a destination by itself; what changes is whether a blocked connection produces a
     * question.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public SetClearanceAnswer setClearance(final SetClearanceRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.SET_CLEARANCE, request, SetClearanceAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw EgressErrors.typed(ex);
        }
    }

    /**
     * Says what a change to what a project may reach would do, and the egress section a person
     * writes for it.
     *
     * <p>The highest-consequence change in the product, so it answers in hosts rather than in set
     * names: a set is a name for several hosts and whoever adds one is entitled to see them. Porelo
     * changes no project file: with dryRun the answer is PREVIEWED and entry holds the egress
     * section as the file must read, checked in the whole file by the reader that would read it
     * later. Without dryRun a change is refused with Failed, whose message names the file and holds
     * the same section.
     *
     * <p>Nothing here applies to a task that is already running: a container's ruleset and resolver
     * are built when it starts.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public SetEgressAnswer setEgress(final SetEgressRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.SET_EGRESS, request, SetEgressAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw EgressErrors.typed(ex);
        }
    }

    /**
     * The curated egress sets installed on this machine.
     *
     * <p>What a chooser offers, so nobody has to author a host list. Scanned from a directory each
     * time it is asked, so a set an operator dropped in appears without anything being rebuilt -
     * and theirs wins over a packaged one of the same name, which is why the locations are given in
     * the order they are searched.
     *
     * <p>Not every set can be complete: os-packages-fedora reaches mirrors named by a mirrorlist,
     * which differ by region and by day, so hosts beyond the list arrive as clearance prompts. An
     * interface should not present it as equivalent to the others.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public SetsAnswer sets(final SetsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.SETS, request, SetsAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw EgressErrors.typed(ex);
        }
    }

    /**
     * Gives a task that is already running somewhere new to reach.
     *
     * <p>The alternative is to stop the run and start another one, which throws away a workspace, a
     * gate token, commits that never reached the gate and an agent halfway through something - to
     * add one host. This changes it in place: the resolver is told without being restarted, and the
     * name is recorded so the clearance watcher lets it through without asking anybody.
     *
     * <p>Names only. A set is a name for several hosts and granting one would be the same operation
     * repeated.
     *
     * <p>**The attempt that was already refused is not retried.** The packet was dropped; whether
     * the agent tries again is the agent's business. An interface may say the host is now reachable
     * and must not say that the request which just failed will now succeed.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public WidenTaskAnswer widenTask(final WidenTaskRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.WIDEN_TASK, request, WidenTaskAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw EgressErrors.typed(ex);
        }
    }
}
