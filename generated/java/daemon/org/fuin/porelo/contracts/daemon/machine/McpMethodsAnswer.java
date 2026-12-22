package org.fuin.porelo.contracts.daemon.machine;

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
 * The answer of McpMethods.
 *
 * @param never The member never.
 */
public record McpMethodsAnswer(List<String> never) implements WireRecord {

    /** How it is read. */
    public static final Shape<McpMethodsAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> never =
                                members_.required("never", Shapes.list(Shapes.TEXT));
                        if (!members_.sound() || never == null) {
                            return null;
                        }
                        return new McpMethodsAnswer(never);
                    });

    /** Refuses a missing member and copies the lists. */
    public McpMethodsAnswer {
        never = List.copyOf(never);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<McpMethodsAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("never", this.never);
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
        return new Builder().never(this.never);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "McpMethodsAnswer[never]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> never;

        private Builder() {}

        /**
         * Sets never.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder never(final List<String> value) {
            this.never = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public McpMethodsAnswer build() {
            return new McpMethodsAnswer(Objects.requireNonNull(this.never, "never"));
        }
    }
}
