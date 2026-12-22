package org.fuin.porelo.contracts.planner;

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
 * One harm a batch can do. ISSUES_ALONG - a story's move carries issues along: item is the story,
 * issues each issue a move to the completed state takes, or, for any other move, each issue it
 * carries that stands in a working state or in another repository than the project's own.
 * SKIPS_STATES - a move forward past waiting states: item is the story or issue, from and to its
 * states, skipped the states passed.
 *
 * @param kind The member kind.
 * @param item The story or issue the warning is about.
 * @param from The item's state now.
 * @param to The state the batch moves the item to.
 * @param issues The member issues.
 * @param skipped The member skipped.
 */
public record MoveWarning(
        String kind,
        String item,
        String from,
        String to,
        List<MovedIssue> issues,
        List<String> skipped)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<MoveWarning> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String item = members_.required("item", Shapes.TEXT);
                        final String from = members_.required("from", Shapes.TEXT);
                        final String to = members_.required("to", Shapes.TEXT);
                        final List<MovedIssue> issues =
                                members_.required("issues", Shapes.list(MovedIssue.SHAPE));
                        final List<String> skipped =
                                members_.required("skipped", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || kind == null
                                || item == null
                                || from == null
                                || to == null
                                || issues == null
                                || skipped == null) {
                            return null;
                        }
                        return new MoveWarning(kind, item, from, to, issues, skipped);
                    });

    /** Refuses a missing member and copies the lists. */
    public MoveWarning {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(item, "item");
        Objects.requireNonNull(from, "from");
        Objects.requireNonNull(to, "to");
        issues = List.copyOf(issues);
        skipped = List.copyOf(skipped);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<MoveWarning> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("kind", this.kind);
        document.put("item", this.item);
        document.put("from", this.from);
        document.put("to", this.to);
        document.put("issues", Shapes.each(this.issues, each1 -> each1.toDocument()));
        document.put("skipped", this.skipped);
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
                .kind(this.kind)
                .item(this.item)
                .from(this.from)
                .to(this.to)
                .issues(this.issues)
                .skipped(this.skipped);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "MoveWarning[kind, item, from, to, issues, skipped]";
    }

    /** The words {@code kind} has today; a reader passes over one it does not know. */
    public static final class KindWords {
        /** ISSUES_ALONG. */
        public static final String ISSUES_ALONG = "ISSUES_ALONG";

        /** SKIPS_STATES. */
        public static final String SKIPS_STATES = "SKIPS_STATES";

        private KindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String kind;
        private @Nullable String item;
        private @Nullable String from;
        private @Nullable String to;
        private @Nullable List<MovedIssue> issues;
        private @Nullable List<String> skipped;

        private Builder() {}

        /**
         * Sets kind.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder kind(final String value) {
            this.kind = value;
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
         * Sets from.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder from(final String value) {
            this.from = value;
            return this;
        }

        /**
         * Sets to.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder to(final String value) {
            this.to = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<MovedIssue> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets skipped.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder skipped(final List<String> value) {
            this.skipped = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public MoveWarning build() {
            return new MoveWarning(
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.item, "item"),
                    Objects.requireNonNull(this.from, "from"),
                    Objects.requireNonNull(this.to, "to"),
                    Objects.requireNonNull(this.issues, "issues"),
                    Objects.requireNonNull(this.skipped, "skipped"));
        }
    }
}
