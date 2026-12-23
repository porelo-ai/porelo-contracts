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
 * The versions an answer is checked against, as getPlanWork gave them.
 *
 * @param issue The issue's own version.
 * @param item The item's mark.
 */
public record NeedVersions(String issue, String item) implements WireRecord {

    /** How it is read. */
    public static final Shape<NeedVersions> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String item = members_.required("item", Shapes.TEXT);
                        if (!members_.sound() || issue == null || item == null) {
                            return null;
                        }
                        return new NeedVersions(issue, item);
                    });

    /** Refuses a missing member and copies the lists. */
    public NeedVersions {
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(item, "item");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<NeedVersions> read(final @Nullable Object document) {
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
        document.put("issue", this.issue);
        document.put("item", this.item);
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
        return new Builder().issue(this.issue).item(this.item);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "NeedVersions[issue, item]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param issue As {@link NeedVersions#issue}.
     * @param item As {@link NeedVersions#item}.
     */
    public record Draft(@Nullable String issue, @Nullable String item) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("issue", Shapes.TEXT),
                                        members_.required("item", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "NeedVersions.Draft[issue, item]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String issue;
        private @Nullable String item;

        private Builder() {}

        /**
         * Sets issue.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issue(final String value) {
            this.issue = value;
            return this;
        }

        /**
         * Sets item.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder item(final String value) {
            this.item = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public NeedVersions build() {
            return new NeedVersions(
                    Objects.requireNonNull(this.issue, "issue"),
                    Objects.requireNonNull(this.item, "item"));
        }
    }
}
