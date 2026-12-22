package org.fuin.porelo.contracts.http.standin;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.http.HttpClient.Header;
import org.jspecify.annotations.Nullable;

/** Writes one request's answer as its script says. */
final class Answered implements Answering {

    private static final int FAILED = 500;

    private final SocketChannel channel;

    private final OutputStream out;

    private final Requests requests;

    /** Whether a stream has begun and not ended. */
    private boolean streaming;

    /** Whether nothing more can be answered. */
    private boolean over;

    /** Whether the connection serves another request. */
    private boolean kept = true;

    /** Takes a script's failure that no answer can carry any more. */
    private final Consumer<Throwable> late;

    Answered(
            final SocketChannel channel,
            final OutputStream out,
            final Requests requests,
            final Consumer<Throwable> late) {
        this.late = late;
        this.channel = channel;
        this.out = out;
        this.requests = requests;
    }

    /** Runs the script and completes what it left open. */
    boolean by(final Script script, final Received received) throws IOException {
        try {
            script.answer(received, this);
            if (streaming) {
                end();
            } else if (!over) {
                error("Failed", FAILED, Map.of("message", "The script gave no answer"));
            }
        } catch (final RuntimeException | Error ex) {
            if (over) {
                late.accept(ex);
                return false;
            }
            // An assertion of the script's reaches the test through the answer.
            error("Failed", FAILED, Map.of("message", String.valueOf(ex)));
        }
        return kept;
    }

    @Override
    public void document(final Map<String, ? extends @Nullable Object> document)
            throws IOException {
        raw(200, List.of(new Header("Content-Type", "application/json")), json(document));
    }

    @Override
    public void error(
            final String name,
            final int status,
            final Map<String, ? extends @Nullable Object> parameters)
            throws IOException {
        final Map<String, @Nullable Object> error = new LinkedHashMap<>();
        error.put("error", name);
        error.put("parameters", parameters);
        if (streaming) {
            event("error", Json.write(error));
            end();
        } else {
            raw(status, List.of(new Header("Content-Type", "application/json")), json(error));
        }
    }

    @Override
    public void raw(final int status, final List<Header> headers, final byte[] body)
            throws IOException {
        begin();
        over = true;
        boolean framed = false;
        for (final Header header : headers) {
            if (header.name().equalsIgnoreCase("Content-Length")) {
                framed = true;
                // Another length than the body's leaves nobody knowing where the next one starts.
                kept &= header.value().equals(String.valueOf(body.length));
            } else if (header.name().equalsIgnoreCase("Transfer-Encoding")) {
                framed = true;
            } else if (header.name().equalsIgnoreCase("Connection")) {
                kept &= !header.value().equalsIgnoreCase("close");
            }
        }
        write(head(status, headers, framed ? null : body.length), body);
    }

    @Override
    public void more(final Map<String, ? extends @Nullable Object> document) throws IOException {
        event("more", Json.write(document));
    }

    @Override
    public void last(final Map<String, ? extends @Nullable Object> document) throws IOException {
        event("last", Json.write(document));
        end();
    }

    @Override
    public void event(final String name, final String data) throws IOException {
        final byte[] event = utf8(lines(name, data) + "\n\n");
        write(streamHead(), chunk(event.length), event, utf8("\r\n"));
        streaming = true;
    }

    @Override
    public void nothing() {
        over = true;
        kept = false;
        streaming = false;
        try {
            requests.untilTheEnd();
        } catch (final IOException ex) {
            // Closed by the stand-in, or by a caller that did not read all it was sent.
        }
    }

    @Override
    public void breakOff() {
        over = true;
        kept = false;
        streaming = false;
        try {
            channel.close();
        } catch (final IOException ex) {
            // It is gone either way.
        }
    }

    @Override
    public void breakOffInAnswer(
            final int status, final List<Header> headers, final byte[] body, final int sent)
            throws IOException {
        begin();
        final byte[] part = new byte[sent];
        System.arraycopy(body, 0, part, 0, sent);
        write(head(status, headers, body.length), part);
        breakOff();
    }

    @Override
    public void breakOffInEvent(final String name, final String data, final int sent)
            throws IOException {
        final int whole = utf8(lines(name, data) + "\n\n").length;
        write(streamHead(), chunk(whole), utf8(lines(name, data.substring(0, sent))));
        breakOff();
    }

    private void begin() {
        if (over || streaming) {
            throw new IllegalStateException("The request is answered already");
        }
    }

    private void end() throws IOException {
        streaming = false;
        over = true;
        write(utf8("0\r\n\r\n"));
    }

    private byte[] streamHead() {
        if (streaming) {
            return new byte[0];
        }
        begin();
        return head(
                200,
                List.of(
                        new Header("Content-Type", "text/event-stream"),
                        new Header("Transfer-Encoding", "chunked")),
                null);
    }

    private static String lines(final String name, final String data) {
        return "event: " + name + "\ndata: " + data.replace("\n", "\ndata: ");
    }

    private static byte[] chunk(final int length) {
        return utf8(Integer.toHexString(length) + "\r\n");
    }

    private static byte[] head(
            final int status, final List<Header> headers, final @Nullable Integer length) {
        final StringBuilder head = new StringBuilder("HTTP/1.1 ").append(status).append(" \r\n");
        for (final Header header : headers) {
            head.append(header.name()).append(": ").append(header.value()).append("\r\n");
        }
        if (length != null) {
            head.append("Content-Length: ").append(length).append("\r\n");
        }
        return head.append("\r\n").toString().getBytes(StandardCharsets.ISO_8859_1);
    }

    /** Writes the parts as one, so that a caller never meets half of them by chance. */
    private void write(final byte[]... parts) throws IOException {
        final ByteArrayOutputStream whole = new ByteArrayOutputStream();
        for (final byte[] part : parts) {
            whole.writeBytes(part);
        }
        out.write(whole.toByteArray());
    }

    private static byte[] json(final Map<String, ? extends @Nullable Object> document) {
        return utf8(Json.write(document));
    }

    private static byte[] utf8(final String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }
}
