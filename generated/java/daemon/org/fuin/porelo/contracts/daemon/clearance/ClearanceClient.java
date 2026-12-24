package org.fuin.porelo.contracts.daemon.clearance;

import java.util.function.Predicate;
import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;
import org.jspecify.annotations.Nullable;

/**
 * Calls Clearance.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record ClearanceClient(HttpClient http) {

    /**
     * Reports one connection the task's network block stopped, and answers when it is decided: when
     * a person answers or the question runs out. Called by the reader of the blocked packets, which
     * runs inside the container's network namespace and cannot reach the session bus from there.
     * The question goes out to every subscriber before it is decided.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ReportAnswer report(final ReportRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.REPORT, request, ReportAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw ClearanceErrors.typed(ex);
        }
    }

    /**
     * Every blocked connection of the task to a bare address, as it happens, for whatever wants to
     * watch - a desktop client, a terminal, the daemon. Both the questions and the answers go out:
     * an answer is the same event carrying a verdict, and a question that ran out is told the same
     * way. Only a stream: one event alone would look like it worked and then deliver nothing ever
     * again.
     *
     * <p>A subscriber is first told the questions put and not yet decided, then what comes, each
     * question and its answer in order. The watcher never waits for a subscriber that stopped
     * reading: what does not fit is counted and told in missed.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable SubscribeAnswer subscribe(
            final SubscribeRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<SubscribeAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<SubscribeAnswer> last =
                    http.stream(Operation.SUBSCRIBE, request, SubscribeAnswer::read, limits, more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw ClearanceErrors.typed(ex);
        }
    }

    /**
     * Answers a question, so a decision can come from somewhere other than the notification Porelo
     * itself raised. It may arrive for a destination nobody asked about, and after a question ran
     * out, which is the only way an expired one is ever answered. The first answer of a person
     * stands.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public VerdictAnswer verdict(final VerdictRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.VERDICT, request, VerdictAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw ClearanceErrors.typed(ex);
        }
    }
}
