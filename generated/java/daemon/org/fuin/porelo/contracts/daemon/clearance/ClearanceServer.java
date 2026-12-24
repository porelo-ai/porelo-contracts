package org.fuin.porelo.contracts.daemon.clearance;

import java.io.IOException;
import org.fuin.porelo.contracts.http.Answers;
import org.fuin.porelo.contracts.http.Call;

/** What serves Clearance. */
public interface ClearanceServer {
    /**
     * Reports one connection the task's network block stopped, and answers when it is decided: when
     * a person answers or the question runs out. Called by the reader of the blocked packets, which
     * runs inside the container's network namespace and cannot reach the session bus from there.
     * The question goes out to every subscriber before it is decided.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ReportAnswer report(Call<ReportRequest> call) throws IOException;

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
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void subscribe(Call<SubscribeRequest> call, Answers<? super SubscribeAnswer> answers)
            throws IOException;

    /**
     * Answers a question, so a decision can come from somewhere other than the notification Porelo
     * itself raised. It may arrive for a destination nobody asked about, and after a question ran
     * out, which is the only way an expired one is ever answered. The first answer of a person
     * stands.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    VerdictAnswer verdict(Call<VerdictRequest> call) throws IOException;
}
