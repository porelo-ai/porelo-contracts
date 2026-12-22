package org.fuin.porelo.contracts.daemon.taskcare;

import java.util.function.Predicate;
import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;
import org.jspecify.annotations.Nullable;

/**
 * Calls TaskCare.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record TaskCareClient(HttpClient http) {

    /**
     * What a task's image was built with, as the image recorded it at its build, whatever the
     * settings say now.
     *
     * <p>Answered for the image the task's container was made from, also after the project's image
     * was built anew. A task whose image recorded nothing - built before Porelo recorded this -
     * answers known false, with every value "" and every list empty: it does not know, and nothing
     * is read from the project's file in its place. A label over 1 MiB answers the same. One limit
     * stays: an image built before this, from a base image that itself carries this label, answers
     * with the base image's claim, as nothing covered it. Empty lists with known true are an
     * answer. A name that is no task here is NoSuchTask.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ImageSettingsAnswer imageSettings(
            final ImageSettingsRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(Operation.IMAGE_SETTINGS, request, ImageSettingsAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw TaskCareErrors.typed(ex);
        }
    }

    /**
     * Gives a task a changeable caption, or removes one.
     *
     * <p>NOT a rename. A task's name is its identity in four places - the container, the gate ref
     * it pushes to, the workspace and the log files - and moving a ref that may have unreviewed
     * pushes behind it is a different and much larger thing. This changes what a person reads in a
     * list and nothing else.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public LabelAnswer label(final LabelRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.LABEL, request, LabelAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskCareErrors.typed(ex);
        }
    }

    /**
     * The person's Go on: lifts the hold kind/id for this account alone; no other account on the
     * host is released. For kind restart it keeps the host's present boot as the one the person let
     * go on, and every unattended task of the account that the restart interrupted comes back with
     * its own rights, certificate and session (afterRestart on its row says how it fares); listed
     * names those tasks. A second lift of the same hold brings nothing back twice. For kind
     * emergency it ends that hold alone and starts nothing again: listed is empty. NotHeld when
     * kind/id no longer stands, NotLiftable when kind is none a person lifts (host), NotAllowed
     * over a task's endpoint.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public LiftStartsHoldAnswer liftStartsHold(
            final LiftStartsHoldRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(
                            Operation.LIFT_STARTS_HOLD, request, LiftStartsHoldAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw TaskCareErrors.typed(ex);
        }
    }

    /**
     * Stops every running task and every helper any of them started, and holds the account's
     * unattended starts until the person lifts the hold (see hold below); a stop with nothing
     * running holds them too.
     *
     * <p>No task names, on purpose: somebody reaching for this is not in a position to list what is
     * running first, and a stop that needs an inventory is one they will get wrong.
     *
     * <p>IT STOPS; IT NEVER REMOVES. Every workspace, log and unpushed commit survives, and Start
     * brings a task back with the work it had. An interface that presented this as a cleanup would
     * send somebody looking for work that is still exactly where it was. Discarding is a separate
     * decision, made afterwards, by name, with Remove.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public PanicAnswer panic(final PanicRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.PANIC, request, PanicAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskCareErrors.typed(ex);
        }
    }

    /**
     * Builds a project's task image without starting anything.
     *
     * <p>The first task in a project otherwise waits minutes for something that has nothing to do
     * with the work. Ask for a stream: a build takes minutes, and showing nothing for that long is
     * indistinguishable from having hung.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public PrepareAnswer prepare(final PrepareRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.PREPARE, request, PrepareAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskCareErrors.typed(ex);
        }
    }

    /**
     * Builds a project's task image without starting anything.
     *
     * <p>The first task in a project otherwise waits minutes for something that has nothing to do
     * with the work. Ask for a stream: a build takes minutes, and showing nothing for that long is
     * indistinguishable from having hung.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable PrepareAnswer prepare(
            final PrepareRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<PrepareAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<PrepareAnswer> last =
                    http.stream(Operation.PREPARE, request, PrepareAnswer::read, limits, more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw TaskCareErrors.typed(ex);
        }
    }

    /**
     * Brings a task's repository at the gate up to its source - the checkout it was started in, or
     * its remote - and, when a branch moved, tells its agent through its mailbox, so 'git fetch
     * porelo' in the task brings it. Starting a stopped task does the same on its own. outcome:
     * MOVED (moved names each branch that moved and the commit it names now; told says whether the
     * agent heard), UNCHANGED, NOT_GATED (an online task, which fetches its upstream itself),
     * FAILED (detail says why). A name that is no task here is NoSuchTask.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public RefreshTaskAnswer refreshTask(final RefreshTaskRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.REFRESH_TASK, request, RefreshTaskAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw TaskCareErrors.typed(ex);
        }
    }

    /**
     * What a task holds that never reached the gate.
     *
     * <p>Asked for ONE task, never on a listing. Every other field about a task comes from one 'ps'
     * and the state directory; this one runs git inside the container, which on a list a client
     * redraws would be a call per row - the cost 'since' and 'behindMeasured' both exist to avoid.
     *
     * <p>'readable' is not "holds nothing". Holding nothing is readable with two zeros. Unreadable
     * means nobody could look: a task killed, or stopped by a Porelo that left no note. Absence
     * rendering as nothing-to-worry-about is the failure this separation exists to prevent - the
     * same one that put 'readable' on Credentials and Providers.
     *
     * <p>'asOf' is absent while the task runs, because the answer is current. For a stopped task it
     * is when the answer was true: the workspace lives inside the container, so once it stops the
     * only source is what the stop wrote down.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public WorkHeldAnswer workHeld(final WorkHeldRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.WORK_HELD, request, WorkHeldAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw TaskCareErrors.typed(ex);
        }
    }
}
