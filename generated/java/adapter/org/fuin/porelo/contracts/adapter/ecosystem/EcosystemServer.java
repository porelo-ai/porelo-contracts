package org.fuin.porelo.contracts.adapter.ecosystem;

import java.io.IOException;
import org.fuin.porelo.contracts.http.Call;

/** What serves Ecosystem. */
public interface EcosystemServer {
    /**
     * The files the tool's settings need so that it reaches these repositories. Given no directory,
     * since nothing reads a task's workspace from the host, it answers whenever a repository is
     * declared, and it writes nothing itself. extension is what the project keeps for this adapter
     * alone, unread by Porelo and absent when it keeps nothing: plain JSON values, at most 16384
     * bytes as compact JSON and 8 levels deep. It never widens what a task reaches. A number may
     * arrive as a decimal (3 as 3.0); a setting that needs exact digits is text.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ConfigureAnswer configure(Call<ConfigureRequest> call) throws IOException;

    /**
     * What the adapter recognizes of its tool in a directory, and in the files of the home the
     * person's own settings are in. It reads them and writes nothing.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    DetectAnswer detect(Call<DetectRequest> call) throws IOException;

    /**
     * The credentials the tool's own settings hold for repositories and mirrors, asked when a
     * project file is made. It reads the files of the directory and the home, writes nothing, opens
     * no connection but the telemetry's and answers no secret. An adapter that does not serve
     * offered-credentials answers NotSupported("offered-credentials") without calling its
     * implementation.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    OfferedCredentialsAnswer offeredCredentials(Call<OfferedCredentialsRequest> call)
            throws IOException;

    /**
     * The plain secret of one server id, asked only after the person confirmed an offer of that id,
     * once for the id however many offers share it, and answered by it for every one: a basic
     * credential's password alone, a header credential's value. Porelo writes it to the vault at
     * once, once for each record; it is never shown, logged or put on a command line. An id that is
     * gone from the settings, that is typed, or that has no plain secret is answered OfferGone. An
     * adapter that does not serve offered-secret answers NotSupported("offered-secret").
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    OfferedSecretAnswer offeredSecret(Call<OfferedSecretRequest> call) throws IOException;

    /**
     * Looks up, once, what Detect read: called only when a project file is made, never for a start
     * with a file. findings are this adapter's own Detect findings for the directory and home, and
     * no other adapter's. The answer replaces them whole. Two kinds of key are placed by their
     * prefix alone: run.&lt;name&gt;, Containerfile lines for the image, RUN, ARG and ENV only and
     * a COPY from an image pinned by its digest, joined in the order of the names; and
     * env.&lt;NAME&gt;, a variable's value for the image. A name Porelo sets in every task, PATH
     * among them, is refused. This is the one method that may open a connection for its answer: the
     * adapter is started for it with HTTP_PROXY, HTTPS_PROXY, NO_PROXY and their lower-case forms
     * where the person has them set, beside the telemetry settings it has for every call,
     * OTEL_EXPORTER_OTLP_ENDPOINT and OTEL_SDK_DISABLED where they are set, and nothing else. It
     * keeps each request within 5 seconds, and Porelo waits 20 seconds for the whole answer; a
     * value it cannot look up in time is unknown. A proxy setting never goes into an answer. An
     * adapter that does not serve resolve answers NotSupported("resolve") without calling its
     * implementation.
     *
     * @param call The call.
     * @return The answer.
     * @throws IOException If it cannot be answered.
     */
    ResolveAnswer resolve(Call<ResolveRequest> call) throws IOException;
}
