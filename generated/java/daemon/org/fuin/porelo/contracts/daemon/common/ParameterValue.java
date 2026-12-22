package org.fuin.porelo.contracts.daemon.common;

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
 * A value a task was started with, and where it came from: "command line", "file &lt;path&gt;",
 * "environment", "default", or what a client of Start says, such as "form" - "client" when it says
 * nothing. values holds exactly one value for a parameter project.yml does not declare a list, and
 * 1 to 16 values, in the order given, each once, for one it declares with list: true. Each value is
 * checked against the declaration on its own and holds no control character, so no newline.
 *
 * @param values The member values.
 * @param origin The member origin.
 */
public record ParameterValue(List<String> values, String origin) implements WireRecord {

    /** How it is read. */
    public static final Shape<ParameterValue> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> values =
                                members_.required("values", Shapes.list(Shapes.TEXT));
                        final String origin = members_.required("origin", Shapes.TEXT);
                        if (!members_.sound() || values == null || origin == null) {
                            return null;
                        }
                        return new ParameterValue(values, origin);
                    });

    /** Refuses a missing member and copies the lists. */
    public ParameterValue {
        values = List.copyOf(values);
        Objects.requireNonNull(origin, "origin");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ParameterValue> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("values", this.values);
        document.put("origin", this.origin);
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
        return new Builder().values(this.values).origin(this.origin);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ParameterValue[values, origin]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> values;
        private @Nullable String origin;

        private Builder() {}

        /**
         * Sets values.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder values(final List<String> value) {
            this.values = value;
            return this;
        }

        /**
         * Sets origin.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder origin(final String value) {
            this.origin = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ParameterValue build() {
            return new ParameterValue(
                    Objects.requireNonNull(this.values, "values"),
                    Objects.requireNonNull(this.origin, "origin"));
        }
    }
}
