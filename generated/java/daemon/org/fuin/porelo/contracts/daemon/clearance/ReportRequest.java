package org.fuin.porelo.contracts.daemon.clearance;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of Report.
 *
 * @param destination Host or address the task asked for.
 * @param protocol tcp or udp.
 * @param port The port; absent or 0 when there is none.
 * @param prefix Where in the ruleset it was stopped. The watcher passes it on to nobody.
 */
public record ReportRequest(
        String destination, String protocol, @Nullable Long port, @Nullable String prefix)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReportRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String destination = members_.required("destination", Shapes.TEXT);
                        final String protocol = members_.required("protocol", Shapes.TEXT);
                        final Long port = members_.optional("port", Shapes.WHOLE);
                        final String prefix = members_.optional("prefix", Shapes.TEXT);
                        if (!members_.sound() || destination == null || protocol == null) {
                            return null;
                        }
                        return new ReportRequest(destination, protocol, port, prefix);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReportRequest {
        Objects.requireNonNull(destination, "destination");
        Objects.requireNonNull(protocol, "protocol");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReportRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("destination", this.destination);
        document.put("protocol", this.protocol);
        if (this.port != null) {
            document.put("port", this.port);
        }
        if (this.prefix != null) {
            document.put("prefix", this.prefix);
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
        return new Builder()
                .destination(this.destination)
                .protocol(this.protocol)
                .port(this.port)
                .prefix(this.prefix);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReportRequest[destination, protocol, port, prefix]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String destination;
        private @Nullable String protocol;
        private @Nullable Long port;
        private @Nullable String prefix;

        private Builder() {}

        /**
         * Sets destination.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder destination(final String value) {
            this.destination = value;
            return this;
        }

        /**
         * Sets protocol.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder protocol(final String value) {
            this.protocol = value;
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
         * Sets prefix.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder prefix(final @Nullable String value) {
            this.prefix = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReportRequest build() {
            return new ReportRequest(
                    Objects.requireNonNull(this.destination, "destination"),
                    Objects.requireNonNull(this.protocol, "protocol"),
                    this.port,
                    this.prefix);
        }
    }
}
