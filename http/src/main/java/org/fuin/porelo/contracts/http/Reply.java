package org.fuin.porelo.contracts.http;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.Serial;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * Writes what one call is answered: one JSON answer, or a stream whose status line goes out with
 * its first event. An answer or an event over the bound is not written: the call is answered {@code
 * Failed} in its place.
 */
final class Reply implements Answers<WireRecord> {

    /** The caller cannot be written to any more. */
    static final class CallerGone extends IOException {

        @Serial private static final long serialVersionUID = 1L;

        CallerGone(final IOException cause) {
            super("The caller is gone", cause);
        }
    }

    /** An answer was over the bound, and the call is answered already. */
    static final class TooLarge extends IllegalStateException {

        @Serial private static final long serialVersionUID = 1L;

        TooLarge(final String message) {
            super(message);
        }
    }

    /** An error up to this size is sent whatever the bound: it says that something was not. */
    private static final int LEAST = 256;

    private static final byte[] LAST_CHUNK = ascii("0\r\n\r\n");

    private static final byte[] LINE_END = ascii("\r\n");

    private final ServerConnection connection;

    private final boolean streaming;

    /** The watch of its caller, or {@code null} for a call that does not end with it. */
    private final @Nullable CallerWatch watch;

    private final int largest;

    /** Takes a line about an answer that was too large. */
    private final Consumer<String> log;

    /** Whether the connection ends after this answer, which its head then says. */
    private boolean closing;

    /** Whether the first event was written. */
    private boolean begun;

    /** Whether nothing more is written for this call. */
    private boolean finished;

    /** Whether the call's own answer was written whole. */
    private boolean answered;

    /** Whether the caller was found gone. */
    private boolean gone;

    private boolean asked;

    Reply(
            final ServerConnection connection,
            final boolean streaming,
            final @Nullable CallerWatch watch,
            final int largest,
            final Consumer<String> log,
            final boolean closing) {
        this.connection = connection;
        this.streaming = streaming;
        this.watch = watch;
        this.largest = largest;
        this.log = log;
        this.closing = closing;
    }

    boolean finished() {
        return finished;
    }

    boolean answered() {
        return answered;
    }

    boolean gone() {
        return gone;
    }

    /** Has the connection end after this answer. */
    void closeAfterwards() {
        closing = true;
    }

    /** Tells whether the watched call was told that its caller went; the watch ends with it. */
    boolean stopped() {
        return watch != null && watch.end();
    }

    @Override
    public boolean streaming() {
        return streaming;
    }

    @Override
    public void more(final WireRecord answer) throws IOException {
        mayAnswer();
        if (!streaming) {
            throw new IllegalStateException("The caller asked for one answer, not for a stream");
        }
        final ByteBuffer json = fitting(answer.toDocument());
        write(event("more", json, false));
        begun = true;
    }

    @Override
    public void last(final WireRecord answer) throws IOException {
        mayAnswer();
        final ByteBuffer json = fitting(answer.toDocument());
        // Ended before the answer goes, so a caller that reads it and leaves at once is not taken
        // for one that went during the call.
        if (stopped()) {
            finished = true;
            gone = true;
            return;
        }
        write(streaming ? event("last", json, true) : whole(200, json));
        finished = true;
        answered = true;
    }

    @Override
    public boolean open() {
        // The first time always: a client that has said all it will say and ended its half reads
        // exactly like one that has gone, and still hears what is open now. After that, the end of
        // its half ends the stream.
        if (!asked) {
            asked = true;
            return true;
        }
        // A watched call's connection is read by its watch alone.
        final boolean there = watch == null ? !connection.peerGone() : !watch.callerGone();
        if (!there) {
            gone = true;
        }
        return there;
    }

    private void mayAnswer() {
        if (finished) {
            throw new IllegalStateException("The call is answered already");
        }
    }

    private ByteBuffer fitting(final Object document) throws IOException {
        final ByteBuffer json = json(document);
        if (json.limit() > largest) {
            throw tooLarge();
        }
        return json;
    }

    private TooLarge tooLarge() throws IOException {
        final String message = "The answer is larger than " + largest + " bytes and was not sent";
        log.accept(message);
        error("Failed", ErrorKind.FAILED.status(), Map.of("message", message));
        return new TooLarge(message);
    }

    /** Answers a document that is written already. */
    void document(final byte[] json) throws IOException {
        if (json.length > largest) {
            throw tooLarge();
        }
        write(whole(200, ByteBuffer.wrap(json)));
        finished = true;
        answered = true;
    }

    /**
     * Answers an error: plainly before the first event, as the event {@code error} after it. Writes
     * nothing when the call is answered already or its caller went.
     */
    void error(final String name, final int status, final Map<String, ?> parameters)
            throws IOException {
        if (finished) {
            return;
        }
        if (stopped()) {
            finished = true;
            gone = true;
            return;
        }
        final Map<String, Object> error = new LinkedHashMap<>();
        error.put("error", name);
        error.put("parameters", parameters);
        ByteBuffer json = json(error);
        int sent = status;
        if (json.limit() > Math.max(largest, LEAST)) {
            final String message =
                    "The error is larger than " + largest + " bytes and was not sent";
            log.accept(message);
            sent = ErrorKind.FAILED.status();
            error.put("error", "Failed");
            error.put("parameters", Map.of("message", message));
            json = json(error);
        }
        write(begun ? event("error", json, true) : whole(sent, json));
        finished = true;
    }

    private void write(final ByteArrayOutputStream bytes) throws IOException {
        try {
            connection.write(bytes.toByteArray(), bytes.size());
        } catch (final IOException ex) {
            finished = true;
            gone = true;
            throw new CallerGone(ex);
        } catch (final UncheckedIOException ex) {
            // Part of the answer may be written: a second one behind it would be read as its rest.
            finished = true;
            gone = true;
            connection.close();
            log.accept(
                    "the answer was not written whole: " + ex.getMessage() + ": " + ex.getCause());
            throw new CallerGone(Objects.requireNonNull(ex.getCause()));
        }
    }

    private ByteArrayOutputStream whole(final int status, final ByteBuffer json) {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream(json.limit() + 128);
        head(bytes, status, "application/json", "Content-Length: " + json.limit());
        bytes.write(json.array(), 0, json.limit());
        return bytes;
    }

    private ByteArrayOutputStream event(
            final String name, final ByteBuffer json, final boolean ends) {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream(json.limit() + 192);
        if (!begun) {
            head(bytes, 200, "text/event-stream", "Transfer-Encoding: chunked");
        }
        // JSON as it is written here holds no line end, so an event has one line of data.
        final byte[] before = ascii("event: " + name + "\ndata: ");
        bytes.writeBytes(ascii(Integer.toHexString(before.length + json.limit() + 2)));
        bytes.writeBytes(LINE_END);
        bytes.writeBytes(before);
        bytes.write(json.array(), 0, json.limit());
        bytes.write('\n');
        bytes.write('\n');
        bytes.writeBytes(LINE_END);
        if (ends) {
            bytes.writeBytes(LAST_CHUNK);
        }
        return bytes;
    }

    private void head(
            final ByteArrayOutputStream bytes,
            final int status,
            final String type,
            final String framing) {
        bytes.writeBytes(
                ascii(
                        statusLine(status)
                                + "Content-Type: "
                                + type
                                + "\r\n"
                                + framing
                                + "\r\n"
                                + (closing ? "Connection: close\r\n" : "")
                                + "\r\n"));
    }

    /** An answer with no body that ends the connection: what a request that is no HTTP gets. */
    static byte[] refusal(final int status) {
        return ascii(statusLine(status) + "Content-Length: 0\r\nConnection: close\r\n\r\n");
    }

    private static String statusLine(final int status) {
        final String words =
                switch (status) {
                    case 200 -> "OK";
                    case 400 -> "Bad Request";
                    case 403 -> "Forbidden";
                    case 404 -> "Not Found";
                    case 409 -> "Conflict";
                    case 413 -> "Content Too Large";
                    case 422 -> "Unprocessable Content";
                    case 431 -> "Request Header Fields Too Large";
                    case 500 -> "Internal Server Error";
                    case 501 -> "Not Implemented";
                    case 503 -> "Service Unavailable";
                    default -> "";
                };
        return "HTTP/1.1 " + status + " " + words + "\r\n";
    }

    /** The document's bytes, without the byte that ends them in the writer. */
    private static ByteBuffer json(final Object document) {
        final ByteBuffer json = Json.writeUtf8(document, (byte) 0);
        return json.limit(json.limit() - 1);
    }

    private static byte[] ascii(final String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }
}
