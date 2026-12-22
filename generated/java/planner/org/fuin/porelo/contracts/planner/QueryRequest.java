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
 * A question of the planner's language and, to follow an answer's pages, the cursor; no other
 * member is taken.
 *
 * @param text The question, at most 4000 characters.
 * @param after The `next` of the preceding page of this same text, left out for the first page.
 *     null is read as left out.
 */
public record QueryRequest(String text, @Nullable String after) implements WireRecord {

    /** How it is read. */
    public static final Shape<QueryRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String text = members_.required("text", Shapes.TEXT);
                        final String after = members_.optional("after", Shapes.TEXT);
                        if (!members_.sound() || text == null) {
                            return null;
                        }
                        return new QueryRequest(text, after);
                    });

    /** Refuses a missing member and copies the lists. */
    public QueryRequest {
        Objects.requireNonNull(text, "text");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<QueryRequest> read(final @Nullable Object document) {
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
        if (this.after != null) {
            document.put("after", this.after);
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
        return new Builder().text(this.text).after(this.after);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "QueryRequest[text, after]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param text As {@link QueryRequest#text}.
     * @param after As {@link QueryRequest#after}.
     */
    public record Draft(@Nullable String text, @Nullable String after) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("text", Shapes.TEXT),
                                        members_.optional("after", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "QueryRequest.Draft[text, after]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String text;
        private @Nullable String after;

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
         * Sets after.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder after(final @Nullable String value) {
            this.after = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public QueryRequest build() {
            return new QueryRequest(Objects.requireNonNull(this.text, "text"), this.after);
        }
    }
}
