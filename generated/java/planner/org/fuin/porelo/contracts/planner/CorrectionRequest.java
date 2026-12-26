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
 * The correction of one warning on one story, issue or repository, with what the person picked,
 * previewed against the board as the planner reads it; it names exactly one story, one issue or one
 * repository and carries no versions.
 *
 * @param story A story's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param repository The name of a project or a repository.
 * @param warning The kind of the warning it sets right.
 * @param choice What the person picked among the correction's `choices`: a state's name for a Move,
 *     a priority for a Priority; left out for a Labels, which offers none. The planner checks it
 *     against the choices it offers and refuses any other, and a missing one, (CorrectionRefused).
 */
public record CorrectionRequest(
        @Nullable String story,
        @Nullable String issue,
        @Nullable String repository,
        String warning,
        @Nullable String choice)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<CorrectionRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String story = members_.optional("story", Shapes.TEXT);
                        final String issue = members_.optional("issue", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String warning = members_.required("warning", Shapes.TEXT);
                        final String choice = members_.optional("choice", Shapes.TEXT);
                        if (!members_.sound() || warning == null) {
                            return null;
                        }
                        return new CorrectionRequest(story, issue, repository, warning, choice);
                    });

    /** Refuses a missing member and copies the lists. */
    public CorrectionRequest {
        Objects.requireNonNull(warning, "warning");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<CorrectionRequest> read(final @Nullable Object document) {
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
        if (this.story != null) {
            document.put("story", this.story);
        }
        if (this.issue != null) {
            document.put("issue", this.issue);
        }
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        document.put("warning", this.warning);
        if (this.choice != null) {
            document.put("choice", this.choice);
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
        return new Builder()
                .story(this.story)
                .issue(this.issue)
                .repository(this.repository)
                .warning(this.warning)
                .choice(this.choice);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "CorrectionRequest[story, issue, repository, warning, choice]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param story As {@link CorrectionRequest#story}.
     * @param issue As {@link CorrectionRequest#issue}.
     * @param repository As {@link CorrectionRequest#repository}.
     * @param warning As {@link CorrectionRequest#warning}.
     * @param choice As {@link CorrectionRequest#choice}.
     */
    public record Draft(
            @Nullable String story,
            @Nullable String issue,
            @Nullable String repository,
            @Nullable String warning,
            @Nullable String choice) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.optional("story", Shapes.TEXT),
                                        members_.optional("issue", Shapes.TEXT),
                                        members_.optional("repository", Shapes.TEXT),
                                        members_.required("warning", Shapes.TEXT),
                                        members_.optional("choice", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "CorrectionRequest.Draft[story, issue, repository, warning, choice]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String story;
        private @Nullable String issue;
        private @Nullable String repository;
        private @Nullable String warning;
        private @Nullable String choice;

        private Builder() {}

        /**
         * Sets story.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder story(final @Nullable String value) {
            this.story = value;
            return this;
        }

        /**
         * Sets issue.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issue(final @Nullable String value) {
            this.issue = value;
            return this;
        }

        /**
         * Sets repository.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repository(final @Nullable String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets warning.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder warning(final String value) {
            this.warning = value;
            return this;
        }

        /**
         * Sets choice.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder choice(final @Nullable String value) {
            this.choice = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public CorrectionRequest build() {
            return new CorrectionRequest(
                    this.story,
                    this.issue,
                    this.repository,
                    Objects.requireNonNull(this.warning, "warning"),
                    this.choice);
        }
    }
}
