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
 * The record OwnSectionEdit.
 *
 * @param heading The heading's text after the two hashes: one line without control characters or #,
 *     with no space at either end. It is none of a part's, nor Also needs, nor Attachments.
 * @param as A new heading for this existing section, renamed in place. It must be absent from the
 *     body and from the other section entries, and must not be a part's heading, Also needs or
 *     Attachments. Requires a non-null text. Its text follows the same one-line rules as heading.
 * @param text The section's text without its heading, or null to remove the section.
 */
public record OwnSectionEdit(String heading, @Nullable String as, @Nullable String text)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<OwnSectionEdit> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String heading = members_.required("heading", Shapes.TEXT);
                        final String as = members_.optional("as", Shapes.TEXT);
                        final String text = members_.nullable("text", Shapes.TEXT);
                        if (!members_.sound() || heading == null) {
                            return null;
                        }
                        return new OwnSectionEdit(heading, as, text);
                    });

    /** Refuses a missing member and copies the lists. */
    public OwnSectionEdit {
        Objects.requireNonNull(heading, "heading");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<OwnSectionEdit> read(final @Nullable Object document) {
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
        document.put("heading", this.heading);
        if (this.as != null) {
            document.put("as", this.as);
        }
        document.put("text", this.text);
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
        return new Builder().heading(this.heading).as(this.as).text(this.text);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "OwnSectionEdit[heading, as, text]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param heading As {@link OwnSectionEdit#heading}.
     * @param as As {@link OwnSectionEdit#as}.
     * @param text As {@link OwnSectionEdit#text}.
     */
    public record Draft(@Nullable String heading, @Nullable String as, @Nullable String text) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("heading", Shapes.TEXT),
                                        members_.optional("as", Shapes.TEXT),
                                        members_.nullable("text", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "OwnSectionEdit.Draft[heading, as, text]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String heading;
        private @Nullable String as;
        private @Nullable String text;

        private Builder() {}

        /**
         * Sets heading.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder heading(final String value) {
            this.heading = value;
            return this;
        }

        /**
         * Sets as.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder as(final @Nullable String value) {
            this.as = value;
            return this;
        }

        /**
         * Sets text.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder text(final @Nullable String value) {
            this.text = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public OwnSectionEdit build() {
            return new OwnSectionEdit(
                    Objects.requireNonNull(this.heading, "heading"), this.as, this.text);
        }
    }
}
