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
 * One point of an agent's newest result, by `kind`: ISSUE, an issue's analysis (`issue`, `plan`,
 * `size`, `estimate`, `toCheck`, and `acceptance` where the agent gave one); FINDING, a finding
 * across issues (`findingKind`, `issues`, `text`, `blocks`); PROPOSAL, a proposed change on the
 * board (`proposalKind`, and as it needs `issue`, `story`, `repository`, `title`, `text`, `size`,
 * `estimate`, `blocker`).
 *
 * @param key The point's key, which an answer and an acceptance name. It stands for the point as it
 *     reads: one a newer result changed has another key, so an answer or a yes never counts for
 *     content the person was not shown; one that stayed as it was keeps its key.
 * @param id The point's id in its agent's result.
 * @param agent The member agent.
 * @param task An agent's Porelo task, absent before its start: its machine, its project on Porelo
 *     and its name, which together open its terminal.
 * @param kind The member kind.
 * @param standing The member standing.
 * @param reason Why the person rejected it.
 * @param revision The revision an accepted proposal formed.
 * @param filed An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param issue An issue's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param issues The member issues.
 * @param plan The member plan.
 * @param size The member size.
 * @param estimate Minutes.
 * @param toCheck The member toCheck.
 * @param acceptance An ISSUE point's proposed Acceptance, apart from its plan, written into the
 *     issue's Acceptance section at the analysis's acceptance. Absent where the agent gave none,
 *     which is missing, not empty: the issue's Acceptance section then stays as it is.
 * @param findingKind The member findingKind.
 * @param blocks Whether the finding holds the acceptance until it is rejected.
 * @param text The member text.
 * @param proposalKind The member proposalKind.
 * @param story A story's identifier, as the project's tracker or its local store names it, such as
 *     `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#` and
 *     `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 * @param repository The name of a project or a repository.
 * @param title The member title.
 * @param blocker An issue's identifier, as the project's tracker or its local store names it, such
 *     as `web#502` or `NOMBA-123456`: a letter or digit first, then letters, digits, `.`, `_`, `#`
 *     and `-`, without `..`, at most 128 characters. Only the store knows its form, so a reader
 *     compares it as a whole and takes nothing out of it; the order is its `sortKey`, the short
 *     form to show its `shortName`.
 */
public record AnalysisPoint(
        String key,
        String id,
        String agent,
        @Nullable AnalysisTask task,
        String kind,
        String standing,
        @Nullable String reason,
        @Nullable Long revision,
        @Nullable String filed,
        @Nullable String issue,
        @Nullable List<String> issues,
        @Nullable String plan,
        @Nullable String size,
        @Nullable Long estimate,
        @Nullable List<String> toCheck,
        @Nullable String acceptance,
        @Nullable String findingKind,
        @Nullable Boolean blocks,
        @Nullable String text,
        @Nullable String proposalKind,
        @Nullable String story,
        @Nullable String repository,
        @Nullable String title,
        @Nullable String blocker)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<AnalysisPoint> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String key = members_.required("key", Shapes.TEXT);
                        final String id = members_.required("id", Shapes.TEXT);
                        final String agent = members_.required("agent", Shapes.TEXT);
                        final AnalysisTask task = members_.optional("task", AnalysisTask.SHAPE);
                        final String kind = members_.required("kind", Shapes.TEXT);
                        final String standing = members_.required("standing", Shapes.TEXT);
                        final String reason = members_.optional("reason", Shapes.TEXT);
                        final Long revision = members_.optional("revision", Shapes.WHOLE);
                        final String filed = members_.optional("filed", Shapes.TEXT);
                        final String issue = members_.optional("issue", Shapes.TEXT);
                        final List<String> issues =
                                members_.optional("issues", Shapes.list(Shapes.TEXT));
                        final String plan = members_.optional("plan", Shapes.TEXT);
                        final String size = members_.optional("size", Shapes.TEXT);
                        final Long estimate = members_.optional("estimate", Shapes.WHOLE);
                        final List<String> toCheck =
                                members_.optional("toCheck", Shapes.list(Shapes.TEXT));
                        final String acceptance = members_.optional("acceptance", Shapes.TEXT);
                        final String findingKind = members_.optional("findingKind", Shapes.TEXT);
                        final Boolean blocks = members_.optional("blocks", Shapes.TRUTH);
                        final String text = members_.optional("text", Shapes.TEXT);
                        final String proposalKind = members_.optional("proposalKind", Shapes.TEXT);
                        final String story = members_.optional("story", Shapes.TEXT);
                        final String repository = members_.optional("repository", Shapes.TEXT);
                        final String title = members_.optional("title", Shapes.TEXT);
                        final String blocker = members_.optional("blocker", Shapes.TEXT);
                        if (!members_.sound()
                                || key == null
                                || id == null
                                || agent == null
                                || kind == null
                                || standing == null) {
                            return null;
                        }
                        return new AnalysisPoint(
                                key,
                                id,
                                agent,
                                task,
                                kind,
                                standing,
                                reason,
                                revision,
                                filed,
                                issue,
                                issues,
                                plan,
                                size,
                                estimate,
                                toCheck,
                                acceptance,
                                findingKind,
                                blocks,
                                text,
                                proposalKind,
                                story,
                                repository,
                                title,
                                blocker);
                    });

    /** Refuses a missing member and copies the lists. */
    public AnalysisPoint {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(agent, "agent");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(standing, "standing");
        issues = issues == null ? null : List.copyOf(issues);
        toCheck = toCheck == null ? null : List.copyOf(toCheck);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<AnalysisPoint> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("key", this.key);
        document.put("id", this.id);
        document.put("agent", this.agent);
        if (this.task != null) {
            document.put("task", this.task.toDocument());
        }
        document.put("kind", this.kind);
        document.put("standing", this.standing);
        if (this.reason != null) {
            document.put("reason", this.reason);
        }
        if (this.revision != null) {
            document.put("revision", this.revision);
        }
        if (this.filed != null) {
            document.put("filed", this.filed);
        }
        if (this.issue != null) {
            document.put("issue", this.issue);
        }
        if (this.issues != null) {
            document.put("issues", this.issues);
        }
        if (this.plan != null) {
            document.put("plan", this.plan);
        }
        if (this.size != null) {
            document.put("size", this.size);
        }
        if (this.estimate != null) {
            document.put("estimate", this.estimate);
        }
        if (this.toCheck != null) {
            document.put("toCheck", this.toCheck);
        }
        if (this.acceptance != null) {
            document.put("acceptance", this.acceptance);
        }
        if (this.findingKind != null) {
            document.put("findingKind", this.findingKind);
        }
        if (this.blocks != null) {
            document.put("blocks", this.blocks);
        }
        if (this.text != null) {
            document.put("text", this.text);
        }
        if (this.proposalKind != null) {
            document.put("proposalKind", this.proposalKind);
        }
        if (this.story != null) {
            document.put("story", this.story);
        }
        if (this.repository != null) {
            document.put("repository", this.repository);
        }
        if (this.title != null) {
            document.put("title", this.title);
        }
        if (this.blocker != null) {
            document.put("blocker", this.blocker);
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
                .key(this.key)
                .id(this.id)
                .agent(this.agent)
                .task(this.task)
                .kind(this.kind)
                .standing(this.standing)
                .reason(this.reason)
                .revision(this.revision)
                .filed(this.filed)
                .issue(this.issue)
                .issues(this.issues)
                .plan(this.plan)
                .size(this.size)
                .estimate(this.estimate)
                .toCheck(this.toCheck)
                .acceptance(this.acceptance)
                .findingKind(this.findingKind)
                .blocks(this.blocks)
                .text(this.text)
                .proposalKind(this.proposalKind)
                .story(this.story)
                .repository(this.repository)
                .title(this.title)
                .blocker(this.blocker);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "AnalysisPoint[key, id, agent, task, kind, standing, reason, revision, filed, issue,"
                   + " issues, plan, size, estimate, toCheck, acceptance, findingKind, blocks,"
                   + " text, proposalKind, story, repository, title, blocker]";
    }

    /** The words {@code kind} has today; a reader passes over one it does not know. */
    public static final class KindWords {
        /** ISSUE. */
        public static final String ISSUE = "ISSUE";

        /** FINDING. */
        public static final String FINDING = "FINDING";

        /** PROPOSAL. */
        public static final String PROPOSAL = "PROPOSAL";

        private KindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** The words {@code standing} has today; a reader passes over one it does not know. */
    public static final class StandingWords {
        /** OPEN. */
        public static final String OPEN = "OPEN";

        /** IN_DISCUSSION. */
        public static final String IN_DISCUSSION = "IN_DISCUSSION";

        /** ACCEPTED. */
        public static final String ACCEPTED = "ACCEPTED";

        /** REJECTED. */
        public static final String REJECTED = "REJECTED";

        private StandingWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** The words {@code size} has today; a reader passes over one it does not know. */
    public static final class SizeWords {
        /** XS. */
        public static final String XS = "XS";

        /** S. */
        public static final String S = "S";

        /** M. */
        public static final String M = "M";

        /** L. */
        public static final String L = "L";

        /** XL. */
        public static final String XL = "XL";

        private SizeWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** The words {@code findingKind} has today; a reader passes over one it does not know. */
    public static final class FindingKindWords {
        /** CONTRACT. */
        public static final String CONTRACT = "CONTRACT";

        /** OVERLAP. */
        public static final String OVERLAP = "OVERLAP";

        /** SCOPE. */
        public static final String SCOPE = "SCOPE";

        /** TIME. */
        public static final String TIME = "TIME";

        private FindingKindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** The words {@code proposalKind} has today; a reader passes over one it does not know. */
    public static final class ProposalKindWords {
        /** NEW_ISSUE. */
        public static final String NEW_ISSUE = "NEW_ISSUE";

        /** SIZE. */
        public static final String SIZE = "SIZE";

        /** ESTIMATE. */
        public static final String ESTIMATE = "ESTIMATE";

        /** BLOCKER_ADDED. */
        public static final String BLOCKER_ADDED = "BLOCKER_ADDED";

        /** BLOCKER_REMOVED. */
        public static final String BLOCKER_REMOVED = "BLOCKER_REMOVED";

        private ProposalKindWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String key;
        private @Nullable String id;
        private @Nullable String agent;
        private @Nullable AnalysisTask task;
        private @Nullable String kind;
        private @Nullable String standing;
        private @Nullable String reason;
        private @Nullable Long revision;
        private @Nullable String filed;
        private @Nullable String issue;
        private @Nullable List<String> issues;
        private @Nullable String plan;
        private @Nullable String size;
        private @Nullable Long estimate;
        private @Nullable List<String> toCheck;
        private @Nullable String acceptance;
        private @Nullable String findingKind;
        private @Nullable Boolean blocks;
        private @Nullable String text;
        private @Nullable String proposalKind;
        private @Nullable String story;
        private @Nullable String repository;
        private @Nullable String title;
        private @Nullable String blocker;

        private Builder() {}

        /**
         * Sets key.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder key(final String value) {
            this.key = value;
            return this;
        }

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
         * Sets agent.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder agent(final String value) {
            this.agent = value;
            return this;
        }

        /**
         * Sets task.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder task(final @Nullable AnalysisTask value) {
            this.task = value;
            return this;
        }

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
         * Sets standing.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder standing(final String value) {
            this.standing = value;
            return this;
        }

        /**
         * Sets reason.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reason(final @Nullable String value) {
            this.reason = value;
            return this;
        }

        /**
         * Sets revision.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder revision(final @Nullable Long value) {
            this.revision = value;
            return this;
        }

        /**
         * Sets filed.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder filed(final @Nullable String value) {
            this.filed = value;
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
         * Sets plan.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder plan(final @Nullable String value) {
            this.plan = value;
            return this;
        }

        /**
         * Sets size.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder size(final @Nullable String value) {
            this.size = value;
            return this;
        }

        /**
         * Sets estimate.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder estimate(final @Nullable Long value) {
            this.estimate = value;
            return this;
        }

        /**
         * Sets toCheck.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder toCheck(final @Nullable List<String> value) {
            this.toCheck = value;
            return this;
        }

        /**
         * Sets acceptance.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder acceptance(final @Nullable String value) {
            this.acceptance = value;
            return this;
        }

        /**
         * Sets findingKind.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder findingKind(final @Nullable String value) {
            this.findingKind = value;
            return this;
        }

        /**
         * Sets blocks.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder blocks(final @Nullable Boolean value) {
            this.blocks = value;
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
         * Sets proposalKind.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder proposalKind(final @Nullable String value) {
            this.proposalKind = value;
            return this;
        }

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
         * Sets title.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder title(final @Nullable String value) {
            this.title = value;
            return this;
        }

        /**
         * Sets blocker.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder blocker(final @Nullable String value) {
            this.blocker = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public AnalysisPoint build() {
            return new AnalysisPoint(
                    Objects.requireNonNull(this.key, "key"),
                    Objects.requireNonNull(this.id, "id"),
                    Objects.requireNonNull(this.agent, "agent"),
                    this.task,
                    Objects.requireNonNull(this.kind, "kind"),
                    Objects.requireNonNull(this.standing, "standing"),
                    this.reason,
                    this.revision,
                    this.filed,
                    this.issue,
                    this.issues,
                    this.plan,
                    this.size,
                    this.estimate,
                    this.toCheck,
                    this.acceptance,
                    this.findingKind,
                    this.blocks,
                    this.text,
                    this.proposalKind,
                    this.story,
                    this.repository,
                    this.title,
                    this.blocker);
        }
    }
}
