package org.fuin.porelo.contracts.messaging.transport;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * A socket the transport serves on.
 *
 * @param role A lower-case word of at most 32 letters, digits and hyphens, each role once.
 * @param path The socket's absolute path, in normal form.
 */
public record Socket(String role, String path) implements WireRecord {

    /** How it is read. */
    public static final Shape<Socket> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String role = members_.required("role", Shapes.TEXT);
                        final String path = members_.required("path", Shapes.TEXT);
                        if (!members_.sound() || role == null || path == null) {
                            return null;
                        }
                        return new Socket(role, path);
                    });

    /** Refuses a missing member and copies the lists. */
    public Socket {
        Objects.requireNonNull(role, "role");
        Objects.requireNonNull(path, "path");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Socket> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("role", this.role);
        document.put("path", this.path);
        return document;
    }

    /**
     * Starts a builder with nothing set.
     *
     * @return The builder.
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Starts a builder with this record's members.
     *
     * @return The builder.
     */
    public Builder toBuilder() {
        return new Builder().role(this.role).path(this.path);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Socket[role, path]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String role;
        private @Nullable String path;

        private Builder() {}

        /**
         * Sets role.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder role(final String value) {
            this.role = value;
            return this;
        }

        /**
         * Sets path.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder path(final String value) {
            this.path = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Socket build() {
            return new Socket(
                    Objects.requireNonNull(this.role, "role"),
                    Objects.requireNonNull(this.path, "path"));
        }
    }
}
