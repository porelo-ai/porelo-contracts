package org.fuin.porelo.contracts.daemon.taskhistory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The answer of Usage.
 *
 * @param usage Local hours include the UTC offset so repeated hours remain separate.
 */
public record UsageAnswer(Usage usage) implements WireRecord {

    /** How it is read. */
    public static final Shape<UsageAnswer> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Usage usage = members_.required("usage", Usage.SHAPE);
                        if (!members_.sound() || usage == null) {
                            return null;
                        }
                        return new UsageAnswer(usage);
                    });

    /** Refuses a missing member and copies the lists. */
    public UsageAnswer {
        Objects.requireNonNull(usage, "usage");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<UsageAnswer> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("usage", this.usage.toDocument());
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
        return new Builder().usage(this.usage);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "UsageAnswer[usage]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Usage usage;

        private Builder() {}

        /**
         * Sets usage.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder usage(final Usage value) {
            this.usage = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public UsageAnswer build() {
            return new UsageAnswer(Objects.requireNonNull(this.usage, "usage"));
        }
    }
}
