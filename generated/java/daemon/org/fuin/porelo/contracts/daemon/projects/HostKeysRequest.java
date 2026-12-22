package org.fuin.porelo.contracts.daemon.projects;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of HostKeys.
 *
 * @param host The host on its port, as a person types it: 'forge.example.org', and off port 22
 *     'forge.example.org:7999' or '[2001:db8::1]:7999' - ssh remembers a host on another port as
 *     another host. A port of 22 written out is the same as none. Answered in that form.
 */
public record HostKeysRequest(String host) implements WireRecord {

    /** How it is read. */
    public static final Shape<HostKeysRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String host = members_.required("host", Shapes.TEXT);
                        if (!members_.sound() || host == null) {
                            return null;
                        }
                        return new HostKeysRequest(host);
                    });

    /** Refuses a missing member and copies the lists. */
    public HostKeysRequest {
        Objects.requireNonNull(host, "host");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HostKeysRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("host", this.host);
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
        return new Builder().host(this.host);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HostKeysRequest[host]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String host;

        private Builder() {}

        /**
         * Sets host.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder host(final String value) {
            this.host = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HostKeysRequest build() {
            return new HostKeysRequest(Objects.requireNonNull(this.host, "host"));
        }
    }
}
