package org.fuin.porelo.contracts.daemon.taskcertificates;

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
 * The request of ToolsGranted.
 *
 * @param service The member service.
 * @param operations The operations asked about, in any order.
 */
public record ToolsGrantedRequest(String service, List<ToolOperation> operations)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ToolsGrantedRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String service = members_.required("service", Shapes.TEXT);
                        final List<ToolOperation> operations =
                                members_.required("operations", Shapes.list(ToolOperation.SHAPE));
                        if (!members_.sound() || service == null || operations == null) {
                            return null;
                        }
                        return new ToolsGrantedRequest(service, operations);
                    });

    /** Refuses a missing member and copies the lists. */
    public ToolsGrantedRequest {
        Objects.requireNonNull(service, "service");
        operations = List.copyOf(operations);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ToolsGrantedRequest> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("service", this.service);
        document.put("operations", Shapes.each(this.operations, each1 -> each1.toDocument()));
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
        return new Builder().service(this.service).operations(this.operations);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ToolsGrantedRequest[service, operations]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String service;
        private @Nullable List<ToolOperation> operations;

        private Builder() {}

        /**
         * Sets service.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder service(final String value) {
            this.service = value;
            return this;
        }

        /**
         * Sets operations.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder operations(final List<ToolOperation> value) {
            this.operations = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ToolsGrantedRequest build() {
            return new ToolsGrantedRequest(
                    Objects.requireNonNull(this.service, "service"),
                    Objects.requireNonNull(this.operations, "operations"));
        }
    }
}
