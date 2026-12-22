package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The request of ReadUsage.
 *
 * @param target The member target.
 * @param request The member request.
 * @param stream The member stream.
 * @param events The member events.
 * @param status The member status.
 * @param headers The member headers.
 */
public record ReadUsageRequest(
        String target,
        String request,
        boolean stream,
        List<String> events,
        long status,
        Map<String, String> headers)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ReadUsageRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String target = members_.required("target", Shapes.TEXT);
                        final String request = members_.required("request", Shapes.TEXT);
                        final Boolean stream = members_.required("stream", Shapes.TRUTH);
                        final List<String> events =
                                members_.required("events", Shapes.list(Shapes.TEXT));
                        final Long status = members_.required("status", Shapes.WHOLE);
                        final Map<String, String> headers =
                                members_.required("headers", Shapes.map(Shapes.TEXT));
                        if (!members_.sound()
                                || target == null
                                || request == null
                                || stream == null
                                || events == null
                                || status == null
                                || headers == null) {
                            return null;
                        }
                        return new ReadUsageRequest(
                                target, request, stream, events, status, headers);
                    });

    /** Refuses a missing member and copies the lists. */
    public ReadUsageRequest {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(request, "request");
        events = List.copyOf(events);
        headers = Shapes.copy(headers);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ReadUsageRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("target", this.target);
        document.put("request", this.request);
        document.put("stream", this.stream);
        document.put("events", this.events);
        document.put("status", this.status);
        document.put("headers", this.headers);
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
                .target(this.target).request(this.request).stream(this.stream)
                        .events(this.events)
                        .status(this.status)
                        .headers(this.headers);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ReadUsageRequest[target, request, stream, events, status, headers]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String target;
        private @Nullable String request;
        private @Nullable Boolean stream;
        private @Nullable List<String> events;
        private @Nullable Long status;
        private @Nullable Map<String, String> headers;

        private Builder() {}

        /**
         * Sets target.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder target(final String value) {
            this.target = value;
            return this;
        }

        /**
         * Sets request.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder request(final String value) {
            this.request = value;
            return this;
        }

        /**
         * Sets stream.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder stream(final boolean value) {
            this.stream = value;
            return this;
        }

        /**
         * Sets events.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder events(final List<String> value) {
            this.events = value;
            return this;
        }

        /**
         * Sets status.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder status(final long value) {
            this.status = value;
            return this;
        }

        /**
         * Sets headers.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder headers(final Map<String, String> value) {
            this.headers = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ReadUsageRequest build() {
            return new ReadUsageRequest(
                    Objects.requireNonNull(this.target, "target"),
                    Objects.requireNonNull(this.request, "request"),
                    Objects.requireNonNull(this.stream, "stream"),
                    Objects.requireNonNull(this.events, "events"),
                    Objects.requireNonNull(this.status, "status"),
                    Objects.requireNonNull(this.headers, "headers"));
        }
    }
}
