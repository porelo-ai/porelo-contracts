package org.fuin.porelo.contracts.http;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import org.fuin.porelo.contracts.http.HttpClient.Header;
import org.jspecify.annotations.Nullable;

/**
 * A message's first line and its headers, read by the same rules on both sides.
 *
 * @param start The request line or the status line.
 * @param headers The headers in the order sent.
 */
record Head(String start, List<Header> headers) {

    /** The most bytes of a first line. */
    static final int LARGEST_START = 8 * 1024;

    /** The most bytes of all headers together. */
    static final int LARGEST_HEADERS = 64 * 1024;

    /**
     * Reads a head.
     *
     * @param in The connection.
     * @param started Takes the first line before a header is read.
     * @return The head, or {@code null} when the peer ended before a byte of it.
     * @throws WireFault If it is not well-formed or over a bound.
     * @throws IOException If it cannot be read.
     */
    static @Nullable Head read(final Incoming in, final Consumer<String> started)
            throws IOException {
        while (in.buffer().size() == 0) {
            if (in.fill(true) < 0) {
                return null;
            }
        }
        final String start = line(in, LARGEST_START);
        started.accept(start);
        final List<Header> headers = new ArrayList<>();
        int left = LARGEST_HEADERS;
        while (true) {
            final String line = line(in, left);
            if (line.isEmpty()) {
                return new Head(start, List.copyOf(headers));
            }
            headers.add(header(line));
            left = Math.max(0, left - line.length() - 2);
        }
    }

    private static String line(final Incoming in, final int most) throws IOException {
        return Objects.requireNonNull(in.line(most, WireFault.Kind.HEAD_TOO_LARGE, true));
    }

    /**
     * Reads one header's line. A folded line begins with whitespace and whitespace before the colon
     * stands in the name, so neither has a name that is one.
     */
    static Header header(final String line) throws WireFault {
        final int colon = line.indexOf(':');
        if (colon < 1) {
            throw new WireFault(WireFault.Kind.MALFORMED);
        }
        final String name = line.substring(0, colon);
        int from = colon + 1;
        int to = line.length();
        while (from < to && blank(line.charAt(from))) {
            from++;
        }
        while (to > from && blank(line.charAt(to - 1))) {
            to--;
        }
        final String value = line.substring(from, to);
        if (!token(name) || !printable(value)) {
            throw new WireFault(WireFault.Kind.MALFORMED);
        }
        return new Header(name, value);
    }

    private static boolean blank(final char each) {
        return each == ' ' || each == '\t';
    }

    /** Tells whether a text is a name as HTTP has them: a method or a header's name. */
    static boolean token(final String text) {
        for (int i = 0; i < text.length(); i++) {
            final char each = text.charAt(i);
            final boolean word =
                    each >= 'a' && each <= 'z'
                            || each >= 'A' && each <= 'Z'
                            || each >= '0' && each <= '9';
            if (!word && "!#$%&'*+-.^_`|~".indexOf(each) < 0) {
                return false;
            }
        }
        return !text.isEmpty();
    }

    /** Tells whether a header's value holds no control character and nothing past one byte. */
    static boolean printable(final String value) {
        for (int i = 0; i < value.length(); i++) {
            final char each = value.charAt(i);
            if (each < 0x20 && each != '\t' || each == 0x7F || each > 0xFF) {
                return false;
            }
        }
        return true;
    }

    /** Tells whether a request's target is one: visible ASCII and not empty. */
    static boolean target(final String target) {
        for (int i = 0; i < target.length(); i++) {
            if (target.charAt(i) <= 0x20 || target.charAt(i) >= 0x7F) {
                return false;
            }
        }
        return !target.isEmpty();
    }

    /** Gives every value of a header. */
    List<String> values(final String name) {
        final List<String> values = new ArrayList<>();
        for (final Header header : headers) {
            if (header.name().equalsIgnoreCase(name)) {
                values.add(header.value());
            }
        }
        return values;
    }

    /** Tells whether a header that is a list of words names one, its parameters left aside. */
    boolean names(final String header, final String word) {
        for (final String value : values(header)) {
            for (final String each : value.split(",")) {
                final int parameters = each.indexOf(';');
                final String bare = parameters < 0 ? each : each.substring(0, parameters);
                if (bare.strip().toLowerCase(Locale.ROOT).equals(word)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Tells whether the sender closes the connection after this message. */
    boolean closes() {
        return names("Connection", "close");
    }

    /**
     * Tells where the message's body ends. Whatever two readers could read differently is refused:
     * a length beside a transfer coding, two lengths, a length that is not digits, and any coding
     * but one {@code chunked}.
     *
     * @param in The connection, just after the head.
     * @param answer Whether it is an answer, which may end with its connection when it says so.
     * @param none Whether the message has no body whatever its headers say, as the answer to a
     *     {@code HEAD}.
     * @return The body.
     * @throws WireFault If the headers do not say it in one way.
     */
    Body body(final Incoming in, final boolean answer, final boolean none) throws WireFault {
        final List<String> lengths = values("Content-Length");
        final List<String> codings = values("Transfer-Encoding");
        if (lengths.size() + codings.size() > 1) {
            throw new WireFault(WireFault.Kind.MALFORMED);
        }
        if (!codings.isEmpty()) {
            if (!codings.getFirst().equalsIgnoreCase("chunked")) {
                throw new WireFault(WireFault.Kind.MALFORMED);
            }
            return none ? Body.ofLength(in, 0) : Body.chunked(in);
        }
        if (!lengths.isEmpty()) {
            final long length = digits(lengths.getFirst());
            return Body.ofLength(in, none ? 0 : length);
        }
        if (answer && !none) {
            if (!closes()) {
                throw new WireFault(WireFault.Kind.MALFORMED);
            }
            return Body.untilTheEnd(in);
        }
        return Body.ofLength(in, 0);
    }

    private static long digits(final String text) throws WireFault {
        if (text.isEmpty() || text.length() > 18) {
            throw new WireFault(WireFault.Kind.MALFORMED);
        }
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) < '0' || text.charAt(i) > '9') {
                throw new WireFault(WireFault.Kind.MALFORMED);
            }
        }
        return Long.parseLong(text);
    }

    /** Names no header's value and no target. */
    @Override
    public String toString() {
        return "Head[" + headers.size() + " headers]";
    }
}
