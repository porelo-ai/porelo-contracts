package org.fuin.porelo.contracts.adapter.agent;

import java.io.IOException;
import org.fuin.porelo.contracts.http.Answers;
import org.fuin.porelo.contracts.http.Call;

/** What serves Agent. */
public interface AgentServer {
    /**
     * build-command assembles a sandboxed command for the requested run.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    BuildCommandAnswer buildCommand(Call<BuildCommandRequest> call) throws IOException;

    /**
     * container-setup returns files to place before the agent runs; it writes nothing itself.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ContainerSetupAnswer containerSetup(Call<ContainerSetupRequest> call) throws IOException;

    /**
     * The definition's data, including resume support and session id locations.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    DefinitionAnswer definition(Call<DefinitionRequest> call) throws IOException;

    /**
     * ended reads one line; an absent ended member means this line is not the end of a run.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    EndedAnswer ended(Call<EndedRequest> call) throws IOException;

    /**
     * extract-credential reads a sign-in from the supplied directory; no credential is found when
     * found is false.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ExtractCredentialAnswer extractCredential(Call<ExtractCredentialRequest> call)
            throws IOException;

    /**
     * find reports what the agent recognizes on this machine, never a credential's value.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    FindAnswer find(Call<FindRequest> call) throws IOException;

    /**
     * format-log covers both batch formatting and streaming a file. A null batch line is hidden.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    FormatAnswer format(Call<FormatRequest> call) throws IOException;

    /**
     * Answers as a stream alone. Each event holds one shown line; an empty file answers no line.
     *
     * @param call The call.
     * @param answers Where its answers go.
     * @throws IOException If it cannot be answered.
     */
    void formatLog(Call<FormatLogRequest> call, Answers<? super FormatLogAnswer> answers)
            throws IOException;

    /**
     * headless returns the command-line flags for a non-interactive run.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    HeadlessAnswer headless(Call<HeadlessRequest> call) throws IOException;

    /**
     * image-layer returns the container-build fragments the agent contributes.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ImageLayerAnswer imageLayer(Call<ImageLayerRequest> call) throws IOException;

    /**
     * read-usage reads one answer's usage. target: the request's path and query. request: the
     * request body as sent upstream, after any rewrite, its content coding undone, as UTF-8 text.
     * stream: whether the answer was an event stream. events: the stream's event blocks in order,
     * each with its event: and data: lines as received and without its closing blank line, or one
     * element holding the whole body of an answer not streamed. usage is absent when the answer is
     * none the adapter reads. status: the answer's HTTP status as the provider sent it (a 429 stays
     * 429 where Porelo withheld the body). headers: the answer's response headers the definition's
     * usage section names, by lower case name; a declared header the answer did not carry is
     * absent, and no other header is passed.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ReadUsageAnswer readUsage(Call<ReadUsageRequest> call) throws IOException;

    /**
     * tool-events returns each event with the index of its line in the supplied batch.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ToolEventsAnswer toolEvents(Call<ToolEventsRequest> call) throws IOException;
}
