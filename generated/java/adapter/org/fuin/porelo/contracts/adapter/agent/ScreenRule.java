package org.fuin.porelo.contracts.adapter.agent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * One text looked for on a screen.
 *
 * @param contains The text, one line, matched without regard to case.
 * @param inLastLines How many of the last non-empty lines it is looked for in; absent for the whole
 *     screen.
 * @param for_ What the agent is waiting for, as a person reads it.
 */
public record ScreenRule(String contains, @Nullable Long inLastLines, @Nullable String for_)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<ScreenRule> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String contains = members_.required("contains", Shapes.TEXT);
                        final Long inLastLines = members_.optional("inLastLines", Shapes.WHOLE);
                        final String for_ = members_.optional("for", Shapes.TEXT);
                        if (!members_.sound() || contains == null) {
                            return null;
                        }
                        return new ScreenRule(contains, inLastLines, for_);
                    });

    /** Refuses a missing member and copies the lists. */
    public ScreenRule {
        Objects.requireNonNull(contains, "contains");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ScreenRule> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("contains", this.contains);
        if (this.inLastLines != null) {
            document.put("inLastLines", this.inLastLines);
        }
        if (this.for_ != null) {
            document.put("for", this.for_);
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
        return new Builder().contains(this.contains).inLastLines(this.inLastLines).for_(this.for_);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ScreenRule[contains, inLastLines, for_]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String contains;
        private @Nullable Long inLastLines;
        private @Nullable String for_;

        private Builder() {}

        /**
         * Sets contains.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder contains(final String value) {
            this.contains = value;
            return this;
        }

        /**
         * Sets inLastLines.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder inLastLines(final @Nullable Long value) {
            this.inLastLines = value;
            return this;
        }

        /**
         * Sets for_.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder for_(final @Nullable String value) {
            this.for_ = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ScreenRule build() {
            return new ScreenRule(
                    Objects.requireNonNull(this.contains, "contains"), this.inLastLines, this.for_);
        }
    }
}
