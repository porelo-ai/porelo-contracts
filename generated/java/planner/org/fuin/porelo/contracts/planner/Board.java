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
 * The whole board at one revision, as an event of the stream carries it - the workflow, the
 * project's repositories, the stories and the issues in no story.
 *
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param confirmedAt When the tracker last confirmed the board, by a whole read or by a look at its
 *     changes that answered. Null while the source has not confirmed the board. A start reads the
 *     adapter's WholeBoard view from its cache; the planner keeps the board in memory. A look that
 *     fails keeps the time, and lookFailure says why.
 * @param lookFailure Why the planner's last look at the tracker failed. The board stays as
 *     confirmedAt says; the planner looks again by itself, for a rate limit not before retryAt.
 *     Absent after a look that answered.
 * @param tracker Where the planner keeps a project's stories and issues.
 * @param priorities The priorities the tracker offers, the highest first; only these can be set.
 *     Empty where it has none.
 * @param attachments What the board takes as attachments, or null where it takes none: a project
 *     kept in a local directory, the mock mode, and a tracker that keeps no files. While it is null
 *     attachFile, fetchAttachment and removeAttachment answer NotOffered. A change of it sends the
 *     board whole.
 * @param vaultLocked True while the Porelo-Vault the planner takes the forge token from is locked:
 *     the board is the one last read, held in memory, and a call that needs the tracker answers
 *     VaultLocked. Absent otherwise, which means false. The planner notices an unlock by itself and
 *     reads the board again.
 * @param repositories The project's repositories, its own first, the others in the order
 *     project.yml names them; a new issue may be added in each of them, whether or not a story
 *     names an issue of it.
 * @param repositoryWarnings What the store found wrong in the project's repositories themselves, at
 *     most one warning of a kind per repository, in the order of `repositories`; empty when
 *     nothing. A tracker's store compares each repository's labels with the topic labels at the
 *     project's first read and at each Refresh, and one repository's again at the preview and the
 *     confirm of its correction, and keeps what it found between them, so a plain read of the board
 *     reads no repository's labels. Neither the first read nor a Refresh waits for the labels:
 *     until they are read the board carries the warnings last read, and then the board with the new
 *     ones follows on the stream. A store that holds no repository's labels, the Git and the local
 *     store, answers it empty.
 * @param states The states in workflow order.
 * @param phases The board's columns in order.
 * @param faults What was found wrong reading the workflow, and each story, issue or reference left
 *     out because it could not be read, in the planner's words. The rest of the board is answered.
 * @param reasons Whether the store keeps a move's `reason` with the item it closes; a window offers
 *     the reason only when true and reads an answer without it as false.
 * @param stories Every story, without its description.
 * @param unlisted The open issues of the project's repositories that are no items of the project,
 *     as one made by hand on the tracker is, in the order of the repositories. None of them is on
 *     the board. Empty when there are none; a store without a tracker answers it empty, and a
 *     window reads an answer without it as empty.
 * @param rules Every breach of the stories' rules on this board, the stories' in the board's order
 *     and then the issues', the same rules whichever store keeps the project. Unlike `faults`, a
 *     breach leaves nothing out, and it is only shown: no move, preview or save reads it, and none
 *     is refused or warned for it. The whole board carries it, and a delta replaces the list when
 *     it changes; a window that reads none shows none.
 * @param pendingSaves Every save of the project's queue not yet ended, oldest first: queued, or
 *     being written; empty when none is, and on a store whose saves go through no outbox. A save
 *     written whole leaves the list; one refused or held moves to `GET /projects/{project}/saves`
 *     with its reason.
 * @param noStory The issues in no story, directly or through a parent, exactly as listIssues with
 *     story=none answers them at this revision: by workflow state, then the store's priority and
 *     rank, including warned rows with duplicate ids.
 */
public record Board(
        String revision,
        @Nullable String confirmedAt,
        @Nullable LookFailure lookFailure,
        Tracker tracker,
        List<Priority> priorities,
        @Nullable AttachmentLimits attachments,
        @Nullable Boolean vaultLocked,
        List<String> repositories,
        List<RepositoryWarning> repositoryWarnings,
        List<State> states,
        List<Phase> phases,
        List<String> faults,
        boolean reasons,
        List<Story> stories,
        @Nullable List<UnlistedIssue> unlisted,
        @Nullable List<RuleBreach> rules,
        List<PendingSave> pendingSaves,
        List<Issue> noStory)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<Board> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final String confirmedAt = members_.nullable("confirmedAt", Shapes.TEXT);
                        final LookFailure lookFailure =
                                members_.optional("lookFailure", LookFailure.SHAPE);
                        final Tracker tracker = members_.required("tracker", Tracker.SHAPE);
                        final List<Priority> priorities =
                                members_.required(
                                        "priorities", Shapes.list(Shapes.word(Priority::of)));
                        final AttachmentLimits attachments =
                                members_.nullable("attachments", AttachmentLimits.SHAPE);
                        final Boolean vaultLocked = members_.optional("vaultLocked", Shapes.TRUTH);
                        final List<String> repositories =
                                members_.required("repositories", Shapes.list(Shapes.TEXT));
                        final List<RepositoryWarning> repositoryWarnings =
                                members_.required(
                                        "repositoryWarnings", Shapes.list(RepositoryWarning.SHAPE));
                        final List<State> states =
                                members_.required("states", Shapes.list(State.SHAPE));
                        final List<Phase> phases =
                                members_.required("phases", Shapes.list(Phase.SHAPE));
                        final List<String> faults =
                                members_.required("faults", Shapes.list(Shapes.TEXT));
                        final Boolean reasons = members_.required("reasons", Shapes.TRUTH);
                        final List<Story> stories =
                                members_.required("stories", Shapes.list(Story.SHAPE));
                        final List<UnlistedIssue> unlisted =
                                members_.optional("unlisted", Shapes.list(UnlistedIssue.SHAPE));
                        final List<RuleBreach> rules =
                                members_.optional("rules", Shapes.list(RuleBreach.SHAPE));
                        final List<PendingSave> pendingSaves =
                                members_.required("pendingSaves", Shapes.list(PendingSave.SHAPE));
                        final List<Issue> noStory =
                                members_.required("noStory", Shapes.list(Issue.SHAPE));
                        if (!members_.sound()
                                || revision == null
                                || tracker == null
                                || priorities == null
                                || repositories == null
                                || repositoryWarnings == null
                                || states == null
                                || phases == null
                                || faults == null
                                || reasons == null
                                || stories == null
                                || pendingSaves == null
                                || noStory == null) {
                            return null;
                        }
                        return new Board(
                                revision,
                                confirmedAt,
                                lookFailure,
                                tracker,
                                priorities,
                                attachments,
                                vaultLocked,
                                repositories,
                                repositoryWarnings,
                                states,
                                phases,
                                faults,
                                reasons,
                                stories,
                                unlisted,
                                rules,
                                pendingSaves,
                                noStory);
                    });

    /** Refuses a missing member and copies the lists. */
    public Board {
        Objects.requireNonNull(revision, "revision");
        Objects.requireNonNull(tracker, "tracker");
        priorities = List.copyOf(priorities);
        repositories = List.copyOf(repositories);
        repositoryWarnings = List.copyOf(repositoryWarnings);
        states = List.copyOf(states);
        phases = List.copyOf(phases);
        faults = List.copyOf(faults);
        stories = List.copyOf(stories);
        unlisted = unlisted == null ? null : List.copyOf(unlisted);
        rules = rules == null ? null : List.copyOf(rules);
        pendingSaves = List.copyOf(pendingSaves);
        noStory = List.copyOf(noStory);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<Board> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("revision", this.revision);
        document.put("confirmedAt", this.confirmedAt);
        if (this.lookFailure != null) {
            document.put("lookFailure", this.lookFailure.toDocument());
        }
        document.put("tracker", this.tracker.toDocument());
        document.put("priorities", Shapes.each(this.priorities, each1 -> each1.text()));
        document.put(
                "attachments", this.attachments == null ? null : this.attachments.toDocument());
        if (this.vaultLocked != null) {
            document.put("vaultLocked", this.vaultLocked);
        }
        document.put("repositories", this.repositories);
        document.put(
                "repositoryWarnings",
                Shapes.each(this.repositoryWarnings, each1 -> each1.toDocument()));
        document.put("states", Shapes.each(this.states, each1 -> each1.toDocument()));
        document.put("phases", Shapes.each(this.phases, each1 -> each1.toDocument()));
        document.put("faults", this.faults);
        document.put("reasons", this.reasons);
        document.put("stories", Shapes.each(this.stories, each1 -> each1.toDocument()));
        if (this.unlisted != null) {
            document.put("unlisted", Shapes.each(this.unlisted, each1 -> each1.toDocument()));
        }
        if (this.rules != null) {
            document.put("rules", Shapes.each(this.rules, each1 -> each1.toDocument()));
        }
        document.put("pendingSaves", Shapes.each(this.pendingSaves, each1 -> each1.toDocument()));
        document.put("noStory", Shapes.each(this.noStory, each1 -> each1.toDocument()));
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
                .revision(this.revision)
                .confirmedAt(this.confirmedAt)
                .lookFailure(this.lookFailure)
                .tracker(this.tracker)
                .priorities(this.priorities)
                .attachments(this.attachments)
                .vaultLocked(this.vaultLocked)
                .repositories(this.repositories)
                .repositoryWarnings(this.repositoryWarnings)
                .states(this.states)
                .phases(this.phases)
                .faults(this.faults)
                .reasons(this.reasons)
                .stories(this.stories)
                .unlisted(this.unlisted)
                .rules(this.rules)
                .pendingSaves(this.pendingSaves)
                .noStory(this.noStory);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "Board[revision, confirmedAt, lookFailure, tracker, priorities, attachments,"
                   + " vaultLocked, repositories, repositoryWarnings, states, phases, faults,"
                   + " reasons, stories, unlisted, rules, pendingSaves, noStory]";
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String revision;
        private @Nullable String confirmedAt;
        private @Nullable LookFailure lookFailure;
        private @Nullable Tracker tracker;
        private @Nullable List<Priority> priorities;
        private @Nullable AttachmentLimits attachments;
        private @Nullable Boolean vaultLocked;
        private @Nullable List<String> repositories;
        private @Nullable List<RepositoryWarning> repositoryWarnings;
        private @Nullable List<State> states;
        private @Nullable List<Phase> phases;
        private @Nullable List<String> faults;
        private @Nullable Boolean reasons;
        private @Nullable List<Story> stories;
        private @Nullable List<UnlistedIssue> unlisted;
        private @Nullable List<RuleBreach> rules;
        private @Nullable List<PendingSave> pendingSaves;
        private @Nullable List<Issue> noStory;

        private Builder() {}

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
         * Sets tracker.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder tracker(final Tracker value) {
            this.tracker = value;
            return this;
        }

        /**
         * Sets priorities.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder priorities(final List<Priority> value) {
            this.priorities = value;
            return this;
        }

        /**
         * Sets attachments.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder attachments(final @Nullable AttachmentLimits value) {
            this.attachments = value;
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
         * Sets repositories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repositories(final List<String> value) {
            this.repositories = value;
            return this;
        }

        /**
         * Sets repositoryWarnings.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repositoryWarnings(final List<RepositoryWarning> value) {
            this.repositoryWarnings = value;
            return this;
        }

        /**
         * Sets states.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder states(final List<State> value) {
            this.states = value;
            return this;
        }

        /**
         * Sets phases.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder phases(final List<Phase> value) {
            this.phases = value;
            return this;
        }

        /**
         * Sets faults.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder faults(final List<String> value) {
            this.faults = value;
            return this;
        }

        /**
         * Sets reasons.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder reasons(final boolean value) {
            this.reasons = value;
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
         * @param value The value.
         * @return This builder.
         */
        public Builder pendingSaves(final List<PendingSave> value) {
            this.pendingSaves = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public Board build() {
            return new Board(
                    Objects.requireNonNull(this.revision, "revision"),
                    this.confirmedAt,
                    this.lookFailure,
                    Objects.requireNonNull(this.tracker, "tracker"),
                    Objects.requireNonNull(this.priorities, "priorities"),
                    this.attachments,
                    this.vaultLocked,
                    Objects.requireNonNull(this.repositories, "repositories"),
                    Objects.requireNonNull(this.repositoryWarnings, "repositoryWarnings"),
                    Objects.requireNonNull(this.states, "states"),
                    Objects.requireNonNull(this.phases, "phases"),
                    Objects.requireNonNull(this.faults, "faults"),
                    Objects.requireNonNull(this.reasons, "reasons"),
                    Objects.requireNonNull(this.stories, "stories"),
                    this.unlisted,
                    this.rules,
                    Objects.requireNonNull(this.pendingSaves, "pendingSaves"),
                    Objects.requireNonNull(this.noStory, "noStory"));
        }
    }
}
