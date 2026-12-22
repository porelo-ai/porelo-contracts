package org.fuin.porelo.contracts.messaging.filter;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.fuin.porelo.contracts.messaging.common.Service;
import org.jspecify.annotations.Nullable;

/**
 * What `describe` prints, on one line.
 *
 * @param adapter The program's name, which is the name of its directory.
 * @param services One service, `filter`, of the contract `Filter`; it takes no credential.
 */
public record DescribeAnswer(String adapter, List<Service> services) implements WireRecord {

    /** How it is read. */
    public static final Shape<DescribeAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String adapter = members_.required("adapter", Shapes.TEXT);
                        final List<Service> services =
                                members_.required("services", Shapes.list(Service.SHAPE));
                        if (!members_.sound() || adapter == null || services == null) {
                            return null;
                        }
                        return new DescribeAnswer(adapter, services);
                    });

    /** Refuses a missing member and copies the lists. */
    public DescribeAnswer {
        Objects.requireNonNull(adapter, "adapter");
        services = List.copyOf(services);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<DescribeAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("adapter", this.adapter);
        document.put("services", Shapes.each(this.services, each1 -> each1.toDocument()));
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
        return new Builder().adapter(this.adapter).services(this.services);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "DescribeAnswer[adapter, services]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String adapter;
        private @Nullable List<Service> services;

        private Builder() {}

        /**
         * Sets adapter.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder adapter(final String value) {
            this.adapter = value;
            return this;
        }

        /**
         * Sets services.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder services(final List<Service> value) {
            this.services = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public DescribeAnswer build() {
            return new DescribeAnswer(
                    Objects.requireNonNull(this.adapter, "adapter"),
                    Objects.requireNonNull(this.services, "services"));
        }
    }
}
