package org.fuin.porelo.contracts.adapter.agent;

import java.util.function.Predicate;
import org.fuin.porelo.contracts.http.CallFailedException;
import org.fuin.porelo.contracts.http.ContractException;
import org.fuin.porelo.contracts.http.HttpClient;
import org.fuin.porelo.contracts.http.Limits;
import org.jspecify.annotations.Nullable;

/**
 * Calls Agent.
 *
 * @param http The connection; other contracts' clients may stand on it too.
 */
public record AgentClient(HttpClient http) {

    /**
     * build-command assembles a sandboxed command for the requested run.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public BuildCommandAnswer buildCommand(final BuildCommandRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.BUILD_COMMAND, request, BuildCommandAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw AgentErrors.typed(ex);
        }
    }

    /**
     * container-setup returns files to place before the agent runs; it writes nothing itself.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ContainerSetupAnswer containerSetup(
            final ContainerSetupRequest request, final Limits limits) throws CallFailedException {
        try {
            return http.call(Operation.CONTAINER_SETUP, request, ContainerSetupAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw AgentErrors.typed(ex);
        }
    }

    /**
     * The definition's data, including resume support and session id locations.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public DefinitionAnswer definition(final DefinitionRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.DEFINITION, request, DefinitionAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw AgentErrors.typed(ex);
        }
    }

    /**
     * ended reads one line; an absent ended member means this line is not the end of a run.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public EndedAnswer ended(final EndedRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.ENDED, request, EndedAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw AgentErrors.typed(ex);
        }
    }

    /**
     * extract-credential reads a sign-in from the supplied directory; no credential is found when
     * found is false.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ExtractCredentialAnswer extractCredential(
            final ExtractCredentialRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(
                            Operation.EXTRACT_CREDENTIAL,
                            request,
                            ExtractCredentialAnswer::read,
                            limits)
                    .value();
        } catch (final ContractException ex) {
            throw AgentErrors.typed(ex);
        }
    }

    /**
     * find reports what the agent recognizes on this machine, never a credential's value.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public FindAnswer find(final FindRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.FIND, request, FindAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw AgentErrors.typed(ex);
        }
    }

    /**
     * format-log covers both batch formatting and streaming a file. A null batch line is hidden.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public FormatAnswer format(final FormatRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.FORMAT, request, FormatAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw AgentErrors.typed(ex);
        }
    }

    /**
     * Answers as a stream alone. Each event holds one shown line; an empty file answers no line.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @param more Takes each answer that others follow and answers whether to read on.
     * @return The last answer, or {@code null} when {@code more} ended the stream.
     * @throws CallFailedException If the stream ended without last or error, or at a limit.
     */
    public @Nullable FormatLogAnswer formatLog(
            final FormatLogRequest request,
            final Limits limits,
            final Predicate<HttpClient.Answered<FormatLogAnswer>> more)
            throws CallFailedException {
        try {
            final HttpClient.Answered<FormatLogAnswer> last =
                    http.stream(Operation.FORMAT_LOG, request, FormatLogAnswer::read, limits, more);
            return last == null ? null : last.value();
        } catch (final ContractException ex) {
            throw AgentErrors.typed(ex);
        }
    }

    /**
     * headless returns the command-line flags for a non-interactive run.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public HeadlessAnswer headless(final HeadlessRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.HEADLESS, request, HeadlessAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw AgentErrors.typed(ex);
        }
    }

    /**
     * image-layer returns the container-build fragments the agent contributes.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ImageLayerAnswer imageLayer(final ImageLayerRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.IMAGE_LAYER, request, ImageLayerAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw AgentErrors.typed(ex);
        }
    }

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
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ReadUsageAnswer readUsage(final ReadUsageRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.READ_USAGE, request, ReadUsageAnswer::read, limits).value();
        } catch (final ContractException ex) {
            throw AgentErrors.typed(ex);
        }
    }

    /**
     * tool-events returns each event with the index of its line in the supplied batch.
     *
     * @param request The request.
     * @param limits How long and how much.
     * @return The answer.
     * @throws CallFailedException If no whole answer came.
     */
    public ToolEventsAnswer toolEvents(final ToolEventsRequest request, final Limits limits)
            throws CallFailedException {
        try {
            return http.call(Operation.TOOL_EVENTS, request, ToolEventsAnswer::read, limits)
                    .value();
        } catch (final ContractException ex) {
            throw AgentErrors.typed(ex);
        }
    }
}
