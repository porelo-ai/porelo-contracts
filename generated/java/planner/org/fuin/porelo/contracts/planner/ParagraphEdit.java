package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The record ParagraphEdit.
 *
 * @param text The whole loose paragraph as getIssueParts gives it, without its final line ending.
 * @param now One paragraph without a lead or heading, or null to remove it with its separating
 *     blank line.
 */
public record ParagraphEdit(String text, @Nullable String now) implements WireRecord {

    /** How it is read. */
    public static final Shape<ParagraphEdit> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String text = members_.required("text", Shapes.TEXT);
                        final String now = members_.nullable("now", Shapes.TEXT);
                        if (!members_.sound() || text == null) {
                            return null;
                        }
                        return new ParagraphEdit(text, now);
                    });

    /** Refuses a missing member and copies the lists. */
    public ParagraphEdit {
        Objects.requireNonNull(text, "text");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<ParagraphEdit> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    /**
     * Reads what can be read of a document already parsed.
     *
     * @param document What Json parsed.
     * @return The draft and every fault, the same as {@link #read} gives.
     */
    public static DraftReading<Draft> readDraft(final @Nullable Object document) {
        return Shapes.readDraft(Draft.SHAPE, Draft.EMPTY, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("text", this.text);
        document.put("now", this.now);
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
        return new Builder().text(this.text).now(this.now);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "ParagraphEdit[text, now]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param text As {@link ParagraphEdit#text}.
     * @param now As {@link ParagraphEdit#now}.
     */
    public record Draft(@Nullable String text, @Nullable String now) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("text", Shapes.TEXT),
                                        members_.nullable("now", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "ParagraphEdit.Draft[text, now]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String text;
        private @Nullable String now;

        private Builder() {}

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
         * Sets now.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder now(final @Nullable String value) {
            this.now = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public ParagraphEdit build() {
            return new ParagraphEdit(Objects.requireNonNull(this.text, "text"), this.now);
        }
    }
}
