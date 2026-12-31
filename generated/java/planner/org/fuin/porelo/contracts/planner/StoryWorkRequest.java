package org.fuin.porelo.contracts.planner;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.fuin.porelo.contracts.base.DraftReading;
import org.fuin.porelo.contracts.base.Reading;
import org.fuin.porelo.contracts.base.Shape;
import org.fuin.porelo.contracts.base.Shapes;
import org.fuin.porelo.contracts.base.WireRecord;
import org.jspecify.annotations.Nullable;

/**
 * The record StoryWorkRequest.
 *
 * @param project The name of a project or a repository.
 * @param story A story's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param to The member to.
 * @param mode The member mode.
 * @param seen The versions the person saw, by item id: the edit basis a write is checked against.
 *     The planner determines the write's targets, the items whose own stored state it changes, each
 *     request schema naming them; a target whose version here differs from the one it stands at is
 *     refused (ItemChanged), and a target without an entry is refused (BasisIncomplete), never
 *     taken as one not to check. An entry for an item that is no target is not checked, so a window
 *     may send the version of every item it showed. Always present; `{}` for a write without
 *     targets. At most 2000 entries, so the check of one write never holds an unbounded map: the
 *     most targets a write can name, a full batch of moves each carrying its story's issues, is far
 *     larger, while a window sends the versions of the items it acts on; an object of more entries
 *     is refused like one that names no versions.
 * @param repositories The member repositories.
 * @param comment The member comment.
 * @param findings What the person found, for a rework from outside its reading, such as a story
 *     dropped from Review onto Reworking: such a start needs it, nonblank, and is refused without
 *     it as ReworkNeedsFindings; every other start is refused with it as InvalidSettings. It is
 *     written as each such issue's Findings, one bullet a line, before the offers, and handed to
 *     the task's order as a reading's findings are.
 * @param readingRounds The member readingRounds.
 * @param issueReadingRounds Only proposal issues, each at most once.
 * @param issues The story's issues the work is for, each an open issue of the story an agent works,
 *     standing in a state the target's rule takes work from, or in the target itself where the
 *     story's run raised it with the reason the Start passes over, or for a proposal with any
 *     reason a Start may pass over, and it is worked there again; absent for the story's own work,
 *     its least advanced open issues the rule takes from. A list naming any other issue is refused
 *     whole.
 * @param replaces A story's run, drawn by the planner when the run starts and kept while it stands;
 *     opaque to the window, which compares it only for equality.
 * @param passOver The reason of one issue a Start answers with a new run in place of the run named,
 *     as the person saw it.
 * @param analysis What the person chose for the analysis the Start makes; without it the proposal's
 *     values hold. At a Start into a state whose rule asks for no analysis or estimate it is
 *     refused as InvalidSettings.
 */
public record StoryWorkRequest(
        String project,
        String story,
        String to,
        String mode,
        Map<String, String> seen,
        @Nullable List<PlanRepositoryWork> repositories,
        @Nullable String comment,
        @Nullable String findings,
        @Nullable Long readingRounds,
        @Nullable List<IssueReadingRounds> issueReadingRounds,
        @Nullable List<String> issues,
        @Nullable String replaces,
        @Nullable PassOver passOver,
        @Nullable ChosenAnalysis analysis)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StoryWorkRequest> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String project = members_.required("project", Shapes.TEXT);
                        final String story = members_.required("story", Shapes.TEXT);
                        final String to = members_.required("to", Shapes.TEXT);
                        final String mode = members_.required("mode", Shapes.TEXT);
                        final Map<String, String> seen =
                                members_.required("seen", Shapes.map(Shapes.TEXT));
                        final List<PlanRepositoryWork> repositories =
                                members_.optional(
                                        "repositories", Shapes.list(PlanRepositoryWork.SHAPE));
                        final String comment = members_.optional("comment", Shapes.TEXT);
                        final String findings = members_.optional("findings", Shapes.TEXT);
                        final Long readingRounds = members_.optional("readingRounds", Shapes.WHOLE);
                        final List<IssueReadingRounds> issueReadingRounds =
                                members_.optional(
                                        "issueReadingRounds",
                                        Shapes.list(IssueReadingRounds.SHAPE));
                        final List<String> issues =
                                members_.optional("issues", Shapes.list(Shapes.TEXT));
                        final String replaces = members_.optional("replaces", Shapes.TEXT);
                        final PassOver passOver = members_.optional("passOver", PassOver.SHAPE);
                        final ChosenAnalysis analysis =
                                members_.optional("analysis", ChosenAnalysis.SHAPE);
                        if (!members_.sound()
                                || project == null
                                || story == null
                                || to == null
                                || mode == null
                                || seen == null) {
                            return null;
                        }
                        return new StoryWorkRequest(
                                project,
                                story,
                                to,
                                mode,
                                seen,
                                repositories,
                                comment,
                                findings,
                                readingRounds,
                                issueReadingRounds,
                                issues,
                                replaces,
                                passOver,
                                analysis);
                    });

    /** Refuses a missing member and copies the lists. */
    public StoryWorkRequest {
        Objects.requireNonNull(project, "project");
        Objects.requireNonNull(story, "story");
        Objects.requireNonNull(to, "to");
        Objects.requireNonNull(mode, "mode");
        seen = Shapes.copy(seen);
        repositories = repositories == null ? null : List.copyOf(repositories);
        issueReadingRounds = issueReadingRounds == null ? null : List.copyOf(issueReadingRounds);
        issues = issues == null ? null : List.copyOf(issues);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StoryWorkRequest> read(final @Nullable Object document) {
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
        document.put("project", this.project);
        document.put("story", this.story);
        document.put("to", this.to);
        document.put("mode", this.mode);
        document.put("seen", this.seen);
        if (this.repositories != null) {
            document.put(
                    "repositories", Shapes.each(this.repositories, each1 -> each1.toDocument()));
        }
        if (this.comment != null) {
            document.put("comment", this.comment);
        }
        if (this.findings != null) {
            document.put("findings", this.findings);
        }
        if (this.readingRounds != null) {
            document.put("readingRounds", this.readingRounds);
        }
        if (this.issueReadingRounds != null) {
            document.put(
                    "issueReadingRounds",
                    Shapes.each(this.issueReadingRounds, each1 -> each1.toDocument()));
        }
        if (this.issues != null) {
            document.put("issues", this.issues);
        }
        if (this.replaces != null) {
            document.put("replaces", this.replaces);
        }
        if (this.passOver != null) {
            document.put("passOver", this.passOver.toDocument());
        }
        if (this.analysis != null) {
            document.put("analysis", this.analysis.toDocument());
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
                .project(this.project)
                .story(this.story)
                .to(this.to)
                .mode(this.mode)
                .seen(this.seen)
                .repositories(this.repositories)
                .comment(this.comment)
                .findings(this.findings)
                .readingRounds(this.readingRounds)
                .issueReadingRounds(this.issueReadingRounds)
                .issues(this.issues)
                .replaces(this.replaces)
                .passOver(this.passOver)
                .analysis(this.analysis);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StoryWorkRequest[project, story, to, mode, seen, repositories, comment, findings,"
                   + " readingRounds, issueReadingRounds, issues, replaces, passOver, analysis]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param project As {@link StoryWorkRequest#project}.
     * @param story As {@link StoryWorkRequest#story}.
     * @param to As {@link StoryWorkRequest#to}.
     * @param mode As {@link StoryWorkRequest#mode}.
     * @param seen As {@link StoryWorkRequest#seen}.
     * @param repositories As {@link StoryWorkRequest#repositories}.
     * @param comment As {@link StoryWorkRequest#comment}.
     * @param findings As {@link StoryWorkRequest#findings}.
     * @param readingRounds As {@link StoryWorkRequest#readingRounds}.
     * @param issueReadingRounds As {@link StoryWorkRequest#issueReadingRounds}.
     * @param issues As {@link StoryWorkRequest#issues}.
     * @param replaces As {@link StoryWorkRequest#replaces}.
     * @param passOver As {@link StoryWorkRequest#passOver}.
     * @param analysis As {@link StoryWorkRequest#analysis}.
     */
    public record Draft(
            @Nullable String project,
            @Nullable String story,
            @Nullable String to,
            @Nullable String mode,
            @Nullable Map<String, @Nullable String> seen,
            @Nullable List<PlanRepositoryWork.@Nullable Draft> repositories,
            @Nullable String comment,
            @Nullable String findings,
            @Nullable Long readingRounds,
            @Nullable List<IssueReadingRounds.@Nullable Draft> issueReadingRounds,
            @Nullable List<@Nullable String> issues,
            @Nullable String replaces,
            PassOver.@Nullable Draft passOver,
            ChosenAnalysis.@Nullable Draft analysis) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("project", Shapes.TEXT),
                                        members_.required("story", Shapes.TEXT),
                                        members_.required("to", Shapes.TEXT),
                                        members_.required("mode", Shapes.TEXT),
                                        members_.required("seen", Shapes.draftMap(Shapes.TEXT)),
                                        members_.optional(
                                                "repositories",
                                                Shapes.draftList(PlanRepositoryWork.Draft.SHAPE)),
                                        members_.optional("comment", Shapes.TEXT),
                                        members_.optional("findings", Shapes.TEXT),
                                        members_.optional("readingRounds", Shapes.WHOLE),
                                        members_.optional(
                                                "issueReadingRounds",
                                                Shapes.draftList(IssueReadingRounds.Draft.SHAPE)),
                                        members_.optional("issues", Shapes.draftList(Shapes.TEXT)),
                                        members_.optional("replaces", Shapes.TEXT),
                                        members_.optional("passOver", PassOver.Draft.SHAPE),
                                        members_.optional("analysis", ChosenAnalysis.Draft.SHAPE)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY =
                new Draft(
                        null, null, null, null, null, null, null, null, null, null, null, null,
                        null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "StoryWorkRequest.Draft[project, story, to, mode, seen, repositories, comment,"
                       + " findings, readingRounds, issueReadingRounds, issues, replaces, passOver,"
                       + " analysis]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String project;
        private @Nullable String story;
        private @Nullable String to;
        private @Nullable String mode;
        private @Nullable Map<String, String> seen;
        private @Nullable List<PlanRepositoryWork> repositories;
        private @Nullable String comment;
        private @Nullable String findings;
        private @Nullable Long readingRounds;
        private @Nullable List<IssueReadingRounds> issueReadingRounds;
        private @Nullable List<String> issues;
        private @Nullable String replaces;
        private @Nullable PassOver passOver;
        private @Nullable ChosenAnalysis analysis;

        private Builder() {}

        /**
         * Sets project.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder project(final String value) {
            this.project = value;
            return this;
        }

        /**
         * Sets story.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder story(final String value) {
            this.story = value;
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
         * Sets mode.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder mode(final String value) {
            this.mode = value;
            return this;
        }

        /**
         * Sets seen.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder seen(final Map<String, String> value) {
            this.seen = value;
            return this;
        }

        /**
         * Sets repositories.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repositories(final @Nullable List<PlanRepositoryWork> value) {
            this.repositories = value;
            return this;
        }

        /**
         * Sets comment.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder comment(final @Nullable String value) {
            this.comment = value;
            return this;
        }

        /**
         * Sets findings.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder findings(final @Nullable String value) {
            this.findings = value;
            return this;
        }

        /**
         * Sets readingRounds.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder readingRounds(final @Nullable Long value) {
            this.readingRounds = value;
            return this;
        }

        /**
         * Sets issueReadingRounds.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issueReadingRounds(final @Nullable List<IssueReadingRounds> value) {
            this.issueReadingRounds = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder issues(final @Nullable List<String> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets replaces.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder replaces(final @Nullable String value) {
            this.replaces = value;
            return this;
        }

        /**
         * Sets passOver.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder passOver(final @Nullable PassOver value) {
            this.passOver = value;
            return this;
        }

        /**
         * Sets analysis.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder analysis(final @Nullable ChosenAnalysis value) {
            this.analysis = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StoryWorkRequest build() {
            return new StoryWorkRequest(
                    Objects.requireNonNull(this.project, "project"),
                    Objects.requireNonNull(this.story, "story"),
                    Objects.requireNonNull(this.to, "to"),
                    Objects.requireNonNull(this.mode, "mode"),
                    Objects.requireNonNull(this.seen, "seen"),
                    this.repositories,
                    this.comment,
                    this.findings,
                    this.readingRounds,
                    this.issueReadingRounds,
                    this.issues,
                    this.replaces,
                    this.passOver,
                    this.analysis);
        }
    }
}
