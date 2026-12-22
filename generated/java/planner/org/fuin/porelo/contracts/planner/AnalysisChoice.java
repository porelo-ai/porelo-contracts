package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The record AnalysisChoice.
 *
 * @param id The member id.
 * @param text The member text.
 * @param line The member line.
 * @param recommended The member recommended.
 */
public record AnalysisChoice(String id, String text, String line, boolean recommended)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisChoice> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String id = members_.required("id", Shapes.TEXT);
                        final String text = members_.required("text", Shapes.TEXT);
                        final String line = members_.required("line", Shapes.TEXT);
                        final Boolean recommended = members_.required("recommended", Shapes.TRUTH);
                        if (!members_.sound()
                                || id == null
                                || text == null
                                || line == null
                                || recommended == null) {
                            return null;
                        }
                        return new AnalysisChoice(id, text, line, recommended);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisChoice {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(text, "text");
        Objects.requireNonNull(line, "line");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisChoice> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("id", this.id);
        document.put("text", this.text);
        document.put("line", this.line);
        document.put("recommended", this.recommended);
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
                .id(this.id)
                .text(this.text)
                .line(this.line)
                .recommended(this.recommended);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisChoice[id, text, line, recommended]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String id;
        private @Nullable String text;
        private @Nullable String line;
        private @Nullable Boolean recommended;

        private Builder() {}

        /**
         * Sets id.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder id(final String value) {
            this.id = value;
            return this;
        }

        /**
         * Sets text.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder text(final String value) {
            this.text = value;
            return this;
        }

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
         * Sets recommended.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder recommended(final boolean value) {
            this.recommended = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisChoice build() {
            return new AnalysisChoice(
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.text, "text"),
                    Objects.requireNonNull(this.line, "line"),
                    Objects.requireNonNull(this.recommended, "recommended"));
        }
    }
}
