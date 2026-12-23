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
 * The difference from the last Board answer sent on this connection. Apply only when both `after`
 * and `before` match the frame and revision held; otherwise read the whole Board again by
 * reconnecting. The initial Board, and each Board the stream sends whole again, is frame 0. Each
 * sent change increments frame by one. The new revision can equal before when only what stands
 * beside the items changed, such as a failed look. Stories and noStory replace all rows of each id
 * supplied, in occurrence order; removed ids remove every row of that id. A changed group includes
 * every current row of its id, preserving duplicate ids. Order lists give the whole new order,
 * repeating duplicate ids; consume each id's rows in their supplied occurrence order. Without an
 * order list retain the old order. Other absent members retain their old values; present members
 * replace them whole, including empty lists and false.
 *
 * @param frame The member frame.
 * @param after The member after.
 * @param before The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param stories New or changed stories, each whole with its issues; empty when none changed.
 * @param removedStories The member removedStories.
 * @param vaultLocked Present when the vault's state changed since the last answer sent: true once
 *     it was found locked, false once the planner read the board again after an unlock; as
 *     `Board.vaultLocked` says.
 * @param noStory New or changed issues in no story; empty when none changed.
 * @param removedIssues Ids no longer in noStory, including issues that joined a story.
 * @param storyOrder The member storyOrder.
 * @param noStoryOrder The member noStoryOrder.
 * @param states The member states.
 * @param phases The member phases.
 * @param faults The member faults.
 * @param reasons The member reasons.
 * @param repositories The member repositories.
 * @param repositoryWarnings The member repositoryWarnings.
 * @param unlisted The member unlisted.
 * @param rules The member rules.
 * @param pendingSaves Present when the pending saves changed, the whole list; as
 *     `Board.pendingSaves` says.
 * @param tracker Where the planner keeps a project's stories and issues.
 * @param priorities The priorities as Board has them, present when they changed since the last
 *     answer sent.
 * @param confirmedAt Present when the board's confirmedAt changed; as `Board.confirmedAt` says. A
 *     later time alone sends no event: the next change carries it. A board whose confirmedAt or
 *     lookFailure went away is sent whole as a board event instead, since a change cannot clear a
 *     member.
 * @param lookFailure Present when the board's lookFailure changed to another; as
 *     `Board.lookFailure` says.
 */
public record BoardDelta(
        long frame,
        long after,
        String before,
        String revision,
        List<Story> stories,
        List<String> removedStories,
        @Nullable Boolean vaultLocked,
        List<Issue> noStory,
        List<String> removedIssues,
        @Nullable List<String> storyOrder,
        @Nullable List<String> noStoryOrder,
        @Nullable List<State> states,
        @Nullable List<Phase> phases,
        @Nullable List<String> faults,
        @Nullable Boolean reasons,
        @Nullable List<String> repositories,
        @Nullable List<RepositoryWarning> repositoryWarnings,
        @Nullable List<UnlistedIssue> unlisted,
        @Nullable List<RuleBreach> rules,
        @Nullable List<PendingSave> pendingSaves,
        @Nullable Tracker tracker,
        @Nullable List<Priority> priorities,
        @Nullable String confirmedAt,
        @Nullable LookFailure lookFailure)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<BoardDelta> SHAPE =
            Shapes.object(
                    members_ -> {
                        final Long frame = members_.required("frame", Shapes.WHOLE);
                        final Long after = members_.required("after", Shapes.WHOLE);
                        final String before = members_.required("before", Shapes.TEXT);
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final List<Story> stories =
                                members_.required("stories", Shapes.list(Story.SHAPE));
                        final List<String> removedStories =
                                members_.required("removedStories", Shapes.list(Shapes.TEXT));
                        final Boolean vaultLocked = members_.optional("vaultLocked", Shapes.TRUTH);
                        final List<Issue> noStory =
                                members_.required("noStory", Shapes.list(Issue.SHAPE));
                        final List<String> removedIssues =
                                members_.required("removedIssues", Shapes.list(Shapes.TEXT));
                        final List<String> storyOrder =
                                members_.optional("storyOrder", Shapes.list(Shapes.TEXT));
                        final List<String> noStoryOrder =
                                members_.optional("noStoryOrder", Shapes.list(Shapes.TEXT));
                        final List<State> states =
                                members_.optional("states", Shapes.list(State.SHAPE));
                        final List<Phase> phases =
                                members_.optional("phases", Shapes.list(Phase.SHAPE));
                        final List<String> faults =
                                members_.optional("faults", Shapes.list(Shapes.TEXT));
                        final Boolean reasons = members_.optional("reasons", Shapes.TRUTH);
                        final List<String> repositories =
                                members_.optional("repositories", Shapes.list(Shapes.TEXT));
                        final List<RepositoryWarning> repositoryWarnings =
                                members_.optional(
                                        "repositoryWarnings", Shapes.list(RepositoryWarning.SHAPE));
                        final List<UnlistedIssue> unlisted =
                                members_.optional("unlisted", Shapes.list(UnlistedIssue.SHAPE));
                        final List<RuleBreach> rules =
                                members_.optional("rules", Shapes.list(RuleBreach.SHAPE));
                        final List<PendingSave> pendingSaves =
                                members_.optional("pendingSaves", Shapes.list(PendingSave.SHAPE));
                        final Tracker tracker = members_.optional("tracker", Tracker.SHAPE);
                        final List<Priority> priorities =
                                members_.optional(
                                        "priorities", Shapes.list(Shapes.word(Priority::of)));
                        final String confirmedAt = members_.optional("confirmedAt", Shapes.TEXT);
                        final LookFailure lookFailure =
                                members_.optional("lookFailure", LookFailure.SHAPE);
                        if (!members_.sound()
                                || frame == null
                                || after == null
                                || before == null
                                || revision == null
                                || stories == null
                                || removedStories == null
                                || noStory == null
                                || removedIssues == null) {
                            return null;
                        }
                        return new BoardDelta(
                                frame,
                                after,
                                before,
                                revision,
                                stories,
                                removedStories,
                                vaultLocked,
                                noStory,
                                removedIssues,
                                storyOrder,
                                noStoryOrder,
                                states,
                                phases,
                                faults,
                                reasons,
                                repositories,
                                repositoryWarnings,
                                unlisted,
                                rules,
                                pendingSaves,
                                tracker,
                                priorities,
                                confirmedAt,
                                lookFailure);
                    });

    /** Refuses a missing member and copies the lists. */
    public BoardDelta {
        Objects.requireNonNull(before, "before");
        Objects.requireNonNull(revision, "revision");
        stories = List.copyOf(stories);
        removedStories = List.copyOf(removedStories);
        noStory = List.copyOf(noStory);
        removedIssues = List.copyOf(removedIssues);
        storyOrder = storyOrder == null ? null : List.copyOf(storyOrder);
        noStoryOrder = noStoryOrder == null ? null : List.copyOf(noStoryOrder);
        states = states == null ? null : List.copyOf(states);
        phases = phases == null ? null : List.copyOf(phases);
        faults = faults == null ? null : List.copyOf(faults);
        repositories = repositories == null ? null : List.copyOf(repositories);
        repositoryWarnings = repositoryWarnings == null ? null : List.copyOf(repositoryWarnings);
        unlisted = unlisted == null ? null : List.copyOf(unlisted);
        rules = rules == null ? null : List.copyOf(rules);
        pendingSaves = pendingSaves == null ? null : List.copyOf(pendingSaves);
        priorities = priorities == null ? null : List.copyOf(priorities);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<BoardDelta> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("frame", this.frame);
        document.put("after", this.after);
        document.put("before", this.before);
        document.put("revision", this.revision);
        document.put("stories", Shapes.each(this.stories, each1 -> each1.toDocument()));
        document.put("removedStories", this.removedStories);
        if (this.vaultLocked != null) {
            document.put("vaultLocked", this.vaultLocked);
        }
        document.put("noStory", Shapes.each(this.noStory, each1 -> each1.toDocument()));
        document.put("removedIssues", this.removedIssues);
        if (this.storyOrder != null) {
            document.put("storyOrder", this.storyOrder);
        }
        if (this.noStoryOrder != null) {
            document.put("noStoryOrder", this.noStoryOrder);
        }
        if (this.states != null) {
            document.put("states", Shapes.each(this.states, each1 -> each1.toDocument()));
        }
        if (this.phases != null) {
            document.put("phases", Shapes.each(this.phases, each1 -> each1.toDocument()));
        }
        if (this.faults != null) {
            document.put("faults", this.faults);
        }
        if (this.reasons != null) {
            document.put("reasons", this.reasons);
        }
        if (this.repositories != null) {
            document.put("repositories", this.repositories);
        }
        if (this.repositoryWarnings != null) {
            document.put(
                    "repositoryWarnings",
                    Shapes.each(this.repositoryWarnings, each1 -> each1.toDocument()));
        }
        if (this.unlisted != null) {
            document.put("unlisted", Shapes.each(this.unlisted, each1 -> each1.toDocument()));
        }
        if (this.rules != null) {
            document.put("rules", Shapes.each(this.rules, each1 -> each1.toDocument()));
        }
        if (this.pendingSaves != null) {
            document.put(
                    "pendingSaves", Shapes.each(this.pendingSaves, each1 -> each1.toDocument()));
        }
        if (this.tracker != null) {
            document.put("tracker", this.tracker.toDocument());
        }
        if (this.priorities != null) {
            document.put("priorities", Shapes.each(this.priorities, each1 -> each1.text()));
        }
        if (this.confirmedAt != null) {
            document.put("confirmedAt", this.confirmedAt);
        }
        if (this.lookFailure != null) {
            document.put("lookFailure", this.lookFailure.toDocument());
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
                .frame(this.frame)
                .after(this.after)
                .before(this.before)
                .revision(this.revision)
                .stories(this.stories)
                .removedStories(this.removedStories)
                .vaultLocked(this.vaultLocked)
                .noStory(this.noStory)
                .removedIssues(this.removedIssues)
                .storyOrder(this.storyOrder)
                .noStoryOrder(this.noStoryOrder)
                .states(this.states)
                .phases(this.phases)
                .faults(this.faults)
                .reasons(this.reasons)
                .repositories(this.repositories)
                .repositoryWarnings(this.repositoryWarnings)
                .unlisted(this.unlisted)
                .rules(this.rules)
                .pendingSaves(this.pendingSaves)
                .tracker(this.tracker)
                .priorities(this.priorities)
                .confirmedAt(this.confirmedAt)
                .lookFailure(this.lookFailure);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "BoardDelta[frame, after, before, revision, stories, removedStories, vaultLocked,"
                   + " noStory, removedIssues, storyOrder, noStoryOrder, states, phases, faults,"
                   + " reasons, repositories, repositoryWarnings, unlisted, rules, pendingSaves,"
                   + " tracker, priorities, confirmedAt, lookFailure]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable Long frame;
        private @Nullable Long after;
        private @Nullable String before;
        private @Nullable String revision;
        private @Nullable List<Story> stories;
        private @Nullable List<String> removedStories;
        private @Nullable Boolean vaultLocked;
        private @Nullable List<Issue> noStory;
        private @Nullable List<String> removedIssues;
        private @Nullable List<String> storyOrder;
        private @Nullable List<String> noStoryOrder;
        private @Nullable List<State> states;
        private @Nullable List<Phase> phases;
        private @Nullable List<String> faults;
        private @Nullable Boolean reasons;
        private @Nullable List<String> repositories;
        private @Nullable List<RepositoryWarning> repositoryWarnings;
        private @Nullable List<UnlistedIssue> unlisted;
        private @Nullable List<RuleBreach> rules;
        private @Nullable List<PendingSave> pendingSaves;
        private @Nullable Tracker tracker;
        private @Nullable List<Priority> priorities;
        private @Nullable String confirmedAt;
        private @Nullable LookFailure lookFailure;

        private Builder() {}

        /**
         * Sets frame.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder frame(final long value) {
            this.frame = value;
            return this;
        }

        /**
         * Sets after.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder after(final long value) {
            this.after = value;
            return this;
        }

        /**
         * Sets before.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder before(final String value) {
            this.before = value;
            return this;
        }

        /**
         * Sets revision.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder revision(final String value) {
            this.revision = value;
            return this;
        }

        /**
         * Sets stories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder stories(final List<Story> value) {
            this.stories = value;
            return this;
        }

        /**
         * Sets removedStories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder removedStories(final List<String> value) {
            this.removedStories = value;
            return this;
        }

        /**
         * Sets vaultLocked.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder vaultLocked(final @Nullable Boolean value) {
            this.vaultLocked = value;
            return this;
        }

        /**
         * Sets noStory.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder noStory(final List<Issue> value) {
            this.noStory = value;
            return this;
        }

        /**
         * Sets removedIssues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder removedIssues(final List<String> value) {
            this.removedIssues = value;
            return this;
        }

        /**
         * Sets storyOrder.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder storyOrder(final @Nullable List<String> value) {
            this.storyOrder = value;
            return this;
        }

        /**
         * Sets noStoryOrder.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder noStoryOrder(final @Nullable List<String> value) {
            this.noStoryOrder = value;
            return this;
        }

        /**
         * Sets states.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder states(final @Nullable List<State> value) {
            this.states = value;
            return this;
        }

        /**
         * Sets phases.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder phases(final @Nullable List<Phase> value) {
            this.phases = value;
            return this;
        }

        /**
         * Sets faults.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder faults(final @Nullable List<String> value) {
            this.faults = value;
            return this;
        }

        /**
         * Sets reasons.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder reasons(final @Nullable Boolean value) {
            this.reasons = value;
            return this;
        }

        /**
         * Sets repositories.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repositories(final @Nullable List<String> value) {
            this.repositories = value;
            return this;
        }

        /**
         * Sets repositoryWarnings.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder repositoryWarnings(final @Nullable List<RepositoryWarning> value) {
            this.repositoryWarnings = value;
            return this;
        }

        /**
         * Sets unlisted.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder unlisted(final @Nullable List<UnlistedIssue> value) {
            this.unlisted = value;
            return this;
        }

        /**
         * Sets rules.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder rules(final @Nullable List<RuleBreach> value) {
            this.rules = value;
            return this;
        }

        /**
         * Sets pendingSaves.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder pendingSaves(final @Nullable List<PendingSave> value) {
            this.pendingSaves = value;
            return this;
        }

        /**
         * Sets tracker.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder tracker(final @Nullable Tracker value) {
            this.tracker = value;
            return this;
        }

        /**
         * Sets priorities.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder priorities(final @Nullable List<Priority> value) {
            this.priorities = value;
            return this;
        }

        /**
         * Sets confirmedAt.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder confirmedAt(final @Nullable String value) {
            this.confirmedAt = value;
            return this;
        }

        /**
         * Sets lookFailure.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder lookFailure(final @Nullable LookFailure value) {
            this.lookFailure = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public BoardDelta build() {
            return new BoardDelta(
                    Objects.requireNonNull(this.frame, "frame"),
                    Objects.requireNonNull(this.after, "after"),
                    Objects.requireNonNull(this.before, "before"),
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.stories, "stories"),
                    Objects.requireNonNull(this.removedStories, "removedStories"),
                    this.vaultLocked,
                    Objects.requireNonNull(this.noStory, "noStory"),
                    Objects.requireNonNull(this.removedIssues, "removedIssues"),
                    this.storyOrder,
                    this.noStoryOrder,
                    this.states,
                    this.phases,
                    this.faults,
                    this.reasons,
                    this.repositories,
                    this.repositoryWarnings,
                    this.unlisted,
                    this.rules,
                    this.pendingSaves,
                    this.tracker,
                    this.priorities,
                    this.confirmedAt,
                    this.lookFailure);
        }
    }
}
