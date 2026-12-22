package org.fuin.porelo.contracts.daemon.machine;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Limits.
 *
 * @param line The limits line, all four in the order services, machines, polling, retries, each
 *     with at least one digit after its dot: services=1.0,machines=1.0,polling=1.0,retries=1.0
 * @param services The member services.
 * @param machines The member machines.
 * @param polling The member polling.
 * @param retries The member retries.
 */
public record LimitsAnswer(
        String line, double services, double machines, double polling, double retries)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<LimitsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String line = members_.required("line", Shapes.TEXT);
                        final Double services = members_.required("services", Shapes.NUMBER);
                        final Double machines = members_.required("machines", Shapes.NUMBER);
                        final Double polling = members_.required("polling", Shapes.NUMBER);
                        final Double retries = members_.required("retries", Shapes.NUMBER);
                        if (!members_.sound()
                                || line == null
                                || services == null
                                || machines == null
                                || polling == null
                                || retries == null) {
                            return null;
                        }
                        return new LimitsAnswer(line, services, machines, polling, retries);
                    });

    /** Refuses a missing member and copies the lists. */
    public LimitsAnswer {
        Objects.requireNonNull(line, "line");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<LimitsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("line", this.line);
        document.put("services", this.services);
        document.put("machines", this.machines);
        document.put("polling", this.polling);
        document.put("retries", this.retries);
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
                .line(this.line)
                .services(this.services)
                .machines(this.machines)
                .polling(this.polling)
                .retries(this.retries);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "LimitsAnswer[line, services, machines, polling, retries]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String line;
        private @Nullable Double services;
        private @Nullable Double machines;
        private @Nullable Double polling;
        private @Nullable Double retries;

        private Builder() {}

        /**
         * Sets line.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder line(final String value) {
            this.line = value;
            return this;
        }

        /**
         * Sets services.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder services(final double value) {
            this.services = value;
            return this;
        }

        /**
         * Sets machines.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder machines(final double value) {
            this.machines = value;
            return this;
        }

        /**
         * Sets polling.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder polling(final double value) {
            this.polling = value;
            return this;
        }

        /**
         * Sets retries.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder retries(final double value) {
            this.retries = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public LimitsAnswer build() {
            return new LimitsAnswer(
                    Objects.requireNonNull(this.line, "line"),
                    Objects.requireNonNull(this.services, "services"),
                    Objects.requireNonNull(this.machines, "machines"),
                    Objects.requireNonNull(this.polling, "polling"),
                    Objects.requireNonNull(this.retries, "retries"));
        }
    }
}
