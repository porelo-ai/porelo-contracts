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
 * An open issue of the story no task of the proposal names, since the board holds it back. A
 * warning holds it back from every work; a blocker or a wait not done only from the building work,
 * the one that builds and pushes and takes work from the backlog state, so analysis, estimation and
 * every other work take it.
 *
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param reason Why, in the words of its warnings, of its id that names two issues, of the blockers
 *     it waits on, or of a held parent above it, named as "it stands under" the parent followed by
 *     the parent's own reason.
 */
public record HeldIssue(String issue, String reason) implements WireRecord {

    /** How it is read. */
    public static final Shape<HeldIssue> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String issue = members_.required("issue", Shapes.TEXT);
                        final String reason = members_.required("reason", Shapes.TEXT);
                        if (!members_.sound() || issue == null || reason == null) {
                            return null;
                        }
                        return new HeldIssue(issue, reason);
                    });

    /** Refuses a missing member and copies the lists. */
    public HeldIssue {
        Objects.requireNonNull(issue, "issue");
        Objects.requireNonNull(reason, "reason");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<HeldIssue> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("issue", this.issue);
        document.put("reason", this.reason);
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
        return new Builder().issue(this.issue).reason(this.reason);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "HeldIssue[issue, reason]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String issue;
        private @Nullable String reason;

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
         * Sets reason.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reason(final String value) {
            this.reason = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public HeldIssue build() {
            return new HeldIssue(
                    Objects.requireNonNull(this.issue, "issue"),
                    Objects.requireNonNull(this.reason, "reason"));
        }
    }
}
