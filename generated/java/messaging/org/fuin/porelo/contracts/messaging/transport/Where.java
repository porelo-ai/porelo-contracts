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
 * Where a person signs in to read the conversation.
 *
 * @param homeserver The member homeserver.
 * @param loopback Whether that server listens on this machine's loopback; absent means it does not.
 * @param port The port, 1 to 65535; given when loopback is true, and the answer is refused without
 *     it then.
 */
public record Where(String homeserver, @Nullable Boolean loopback, @Nullable Long port)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Where> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String homeserver = members_.required("homeserver", Shapes.TEXT);
                        final Boolean loopback = members_.optional("loopback", Shapes.TRUTH);
                        final Long port = members_.optional("port", Shapes.WHOLE);
                        if (!members_.sound() || homeserver == null) {
                            return null;
                        }
                        return new Where(homeserver, loopback, port);
                    });

    /** Refuses a missing member and copies the lists. */
    public Where {
        Objects.requireNonNull(homeserver, "homeserver");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Where> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("homeserver", this.homeserver);
        if (this.loopback != null) {
            document.put("loopback", this.loopback);
        }
        if (this.port != null) {
            document.put("port", this.port);
        }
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
        return new Builder().homeserver(this.homeserver).loopback(this.loopback).port(this.port);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Where[homeserver, loopback, port]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String homeserver;
        private @Nullable Boolean loopback;
        private @Nullable Long port;

        private Builder() {}

        /**
         * Sets homeserver.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder homeserver(final String value) {
            this.homeserver = value;
            return this;
        }

        /**
         * Sets loopback.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder loopback(final @Nullable Boolean value) {
            this.loopback = value;
            return this;
        }

        /**
         * Sets port.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder port(final @Nullable Long value) {
            this.port = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Where build() {
            return new Where(
                    Objects.requireNonNull(this.homeserver, "homeserver"),
                    this.loopback,
                    this.port);
        }
    }
}
