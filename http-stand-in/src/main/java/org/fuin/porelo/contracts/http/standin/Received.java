package org.fuin.porelo.contracts.http.standin;

import java.util.List;
import java.util.Map;
import org.fuin.porelo.contracts.base.Json;
import org.fuin.porelo.contracts.http.HttpClient.Header;
import org.jspecify.annotations.Nullable;

/**
 * A request as it came.
 *
 * @param method The HTTP method.
 * @param target The target, with its query.
 * @param headers Every header in the order sent, {@code Host} and {@code Content-Length} included.
 * @param body The body's bytes, empty for none.
 */
public record Received(String method, String target, List<Header> headers, byte[] body) {

    /** Copies the headers. */
    public Received {
        headers = List.copyOf(headers);
    }

    /**
     * Gives a header's value.
     *
     * @param name The header's name, in any case.
     * @return The first value, or {@code null} when it was not sent.
     */
    public @Nullable String header(final String name) {
        for (final Header header : headers) {
            if (header.name().equalsIgnoreCase(name)) {
                return header.value();
            }
        }
        return null;
    }

    /**
     * Reads the body as a JSON object.
     *
     * @return The document.
     * @throws org.fuin.porelo.contracts.base.JsonException If it is no JSON.
     * @throws ClassCastException If it is no object.
     */
    @SuppressWarnings("unchecked")
    public Map<String, @Nullable Object> document() {
        return (Map<String, @Nullable Object>)
                java.util.Objects.requireNonNull(Json.parseExact(body, body.length));
    }

    /** Names no header's value and no body. */
    @Override
    public String toString() {
        return "Received[" + method + "]";
    }
}
