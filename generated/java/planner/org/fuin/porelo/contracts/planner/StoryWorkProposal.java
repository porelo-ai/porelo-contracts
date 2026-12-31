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
 * The record StoryWorkProposal.
 *
 * @param modes The member modes.
 * @param repositories The member repositories.
 * @param coordinator START until the run supplies an active coordinator record; otherwise TELL.
 * @param comment The member comment.
 * @param readingRounds The member readingRounds.
 * @param issueReadingRounds The member issueReadingRounds.
 * @param revision The store's revision the answer was read at; opaque to the window, which compares
 *     it only for equality. At most 200 printable characters without spaces, however many
 *     repositories the project has, since the window sends it back as the `Last-Event-ID` header.
 * @param manual The story's open issues a person works (worker MANUAL), in story order: no task of
 *     this proposal names them, and a person moves them through the work by hand.
 * @param held The story's open issues held back, in story order, each with why: by a warning about
 *     their state, parent, blockers or id, as the run of another story began it and goes on with
 *     it, or, for the building work alone, by an open blocker or wait. No task of this proposal
 *     names them. A Start naming one is refused; a plan's release gives one that only a blocker or
 *     a wait holds to the task of its blockers or keeps it waiting in its run.
 * @param noModel The agents of the planner's machine that take no model, by name, sorted: Porelo
 *     lists them without a model flag and refuses any model for them. The planner starts them with
 *     none, whatever a rule or an order names; the window asks no model for them and sends the one
 *     their rule offers. Empty where Porelo could not list its agents.
 * @param releaseRepositories What the release of the Start's stock has to name, before a run
 *     exists, in the order of the names: each repository of the first tasks the order offers and of
 *     the story's open issues an agent works, those held back included, once. `wanted` counts the
 *     first tasks an unattended order starts without a press; `left` is absent, as no stock exists
 *     yet. `repositories` names only the repositories whose work starts now.
 * @param wholeProject Whether a first task of the order reads every repository of the project.
 * @param issue The one issue the work is for: the one the Start names, where it names exactly one
 *     and the run would hold back no other issue of the story; absent for the work of a story.
 * @param analysis The analysis the Start makes, present exactly for a working state whose rule's
 *     `result` is ANALYSIS or ESTIMATE. The Start then starts no task of a run: `repositories` is
 *     empty, `modes` keeps its values only since an order names a `mode`, and that mode,
 *     `readingRounds` and `issueReadingRounds` have no effect. `releaseRepositories` and
 *     `wholeProject` name what the analysis's agents need, reviewers included.
 */
public record StoryWorkProposal(
        List<String> modes,
        List<PlanRepositoryWork> repositories,
        String coordinator,
        String comment,
        long readingRounds,
        List<IssueReadingRounds> issueReadingRounds,
        String revision,
        List<String> manual,
        List<HeldIssue> held,
        List<String> noModel,
        List<ReleaseRepository> releaseRepositories,
        boolean wholeProject,
        @Nullable String issue,
        @Nullable ProposedAnalysis analysis)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<StoryWorkProposal> SHAPE =
            Shapes.object(
                    members_ -> {
                        final List<String> modes =
                                members_.required("modes", Shapes.list(Shapes.TEXT));
                        final List<PlanRepositoryWork> repositories =
                                members_.required(
                                        "repositories", Shapes.list(PlanRepositoryWork.SHAPE));
                        final String coordinator = members_.required("coordinator", Shapes.TEXT);
                        final String comment = members_.required("comment", Shapes.TEXT);
                        final Long readingRounds = members_.required("readingRounds", Shapes.WHOLE);
                        final List<IssueReadingRounds> issueReadingRounds =
                                members_.required(
                                        "issueReadingRounds",
                                        Shapes.list(IssueReadingRounds.SHAPE));
                        final String revision = members_.required("revision", Shapes.TEXT);
                        final List<String> manual =
                                members_.required("manual", Shapes.list(Shapes.TEXT));
                        final List<HeldIssue> held =
                                members_.required("held", Shapes.list(HeldIssue.SHAPE));
                        final List<String> noModel =
                                members_.required("noModel", Shapes.list(Shapes.TEXT));
                        final List<ReleaseRepository> releaseRepositories =
                                members_.required(
                                        "releaseRepositories",
                                        Shapes.list(ReleaseRepository.SHAPE));
                        final Boolean wholeProject =
                                members_.required("wholeProject", Shapes.TRUTH);
                        final String issue = members_.optional("issue", Shapes.TEXT);
                        final ProposedAnalysis analysis =
                                members_.optional("analysis", ProposedAnalysis.SHAPE);
                        if (!members_.sound()
                                || modes == null
                                || repositories == null
                                || coordinator == null
                                || comment == null
                                || readingRounds == null
                                || issueReadingRounds == null
                                || revision == null
                                || manual == null
                                || held == null
                                || noModel == null
                                || releaseRepositories == null
                                || wholeProject == null) {
                            return null;
                        }
                        return new StoryWorkProposal(
                                modes,
                                repositories,
                                coordinator,
                                comment,
                                readingRounds,
                                issueReadingRounds,
                                revision,
                                manual,
                                held,
                                noModel,
                                releaseRepositories,
                                wholeProject,
                                issue,
                                analysis);
                    });

    /** Refuses a missing member and copies the lists. */
    public StoryWorkProposal {
        modes = List.copyOf(modes);
        repositories = List.copyOf(repositories);
        Objects.requireNonNull(coordinator, "coordinator");
        Objects.requireNonNull(comment, "comment");
        issueReadingRounds = List.copyOf(issueReadingRounds);
        Objects.requireNonNull(revision, "revision");
        manual = List.copyOf(manual);
        held = List.copyOf(held);
        noModel = List.copyOf(noModel);
        releaseRepositories = List.copyOf(releaseRepositories);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<StoryWorkProposal> read(final @Nullable Object document) {
        return Shapes.read(SHAPE, document);
    }

    @Override
    public Map<String, @Nullable Object> toDocument() {
        final Map<String, @Nullable Object> document = new LinkedHashMap<>();
        document.put("modes", this.modes);
        document.put("repositories", Shapes.each(this.repositories, each1 -> each1.toDocument()));
        document.put("coordinator", this.coordinator);
        document.put("comment", this.comment);
        document.put("readingRounds", this.readingRounds);
        document.put(
                "issueReadingRounds",
                Shapes.each(this.issueReadingRounds, each1 -> each1.toDocument()));
        document.put("revision", this.revision);
        document.put("manual", this.manual);
        document.put("held", Shapes.each(this.held, each1 -> each1.toDocument()));
        document.put("noModel", this.noModel);
        document.put(
                "releaseRepositories",
                Shapes.each(this.releaseRepositories, each1 -> each1.toDocument()));
        document.put("wholeProject", this.wholeProject);
        if (this.issue != null) {
            document.put("issue", this.issue);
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
                .modes(this.modes)
                .repositories(this.repositories)
                .coordinator(this.coordinator)
                .comment(this.comment)
                .readingRounds(this.readingRounds)
                .issueReadingRounds(this.issueReadingRounds)
                .revision(this.revision)
                .manual(this.manual)
                .held(this.held)
                .noModel(this.noModel)
                .releaseRepositories(this.releaseRepositories)
                .wholeProject(this.wholeProject)
                .issue(this.issue)
                .analysis(this.analysis);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "StoryWorkProposal[modes, repositories, coordinator, comment, readingRounds,"
                   + " issueReadingRounds, revision, manual, held, noModel, releaseRepositories,"
                   + " wholeProject, issue, analysis]";
    }

    /** The words {@code coordinator} has today; a reader passes over one it does not know. */
    public static final class CoordinatorWords {
        /** START. */
        public static final String START = "START";

        /** TELL. */
        public static final String TELL = "TELL";

        private CoordinatorWords() {
            throw new UnsupportedOperationException("Utility class");
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable List<String> modes;
        private @Nullable List<PlanRepositoryWork> repositories;
        private @Nullable String coordinator;
        private @Nullable String comment;
        private @Nullable Long readingRounds;
        private @Nullable List<IssueReadingRounds> issueReadingRounds;
        private @Nullable String revision;
        private @Nullable List<String> manual;
        private @Nullable List<HeldIssue> held;
        private @Nullable List<String> noModel;
        private @Nullable List<ReleaseRepository> releaseRepositories;
        private @Nullable Boolean wholeProject;
        private @Nullable String issue;
        private @Nullable ProposedAnalysis analysis;

        private Builder() {}

        /**
         * Sets modes.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder modes(final List<String> value) {
            this.modes = value;
            return this;
        }

        /**
         * Sets repositories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repositories(final List<PlanRepositoryWork> value) {
            this.repositories = value;
            return this;
        }

        /**
         * Sets coordinator.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder coordinator(final String value) {
            this.coordinator = value;
            return this;
        }

        /**
         * Sets comment.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder comment(final String value) {
            this.comment = value;
            return this;
        }

        /**
         * Sets readingRounds.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder readingRounds(final long value) {
            this.readingRounds = value;
            return this;
        }

        /**
         * Sets issueReadingRounds.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issueReadingRounds(final List<IssueReadingRounds> value) {
            this.issueReadingRounds = value;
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
         * Sets manual.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder manual(final List<String> value) {
            this.manual = value;
            return this;
        }

        /**
         * Sets held.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder held(final List<HeldIssue> value) {
            this.held = value;
            return this;
        }

        /**
         * Sets noModel.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder noModel(final List<String> value) {
            this.noModel = value;
            return this;
        }

        /**
         * Sets releaseRepositories.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder releaseRepositories(final List<ReleaseRepository> value) {
            this.releaseRepositories = value;
            return this;
        }

        /**
         * Sets wholeProject.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder wholeProject(final boolean value) {
            this.wholeProject = value;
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
         * Sets analysis.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder analysis(final @Nullable ProposedAnalysis value) {
            this.analysis = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public StoryWorkProposal build() {
            return new StoryWorkProposal(
                    Objects.requireNonNull(this.modes, "modes"),
                    Objects.requireNonNull(this.repositories, "repositories"),
                    Objects.requireNonNull(this.coordinator, "coordinator"),
                    Objects.requireNonNull(this.comment, "comment"),
                    Objects.requireNonNull(this.readingRounds, "readingRounds"),
                    Objects.requireNonNull(this.issueReadingRounds, "issueReadingRounds"),
                    Objects.requireNonNull(this.revision, "revision"),
                    Objects.requireNonNull(this.manual, "manual"),
                    Objects.requireNonNull(this.held, "held"),
                    Objects.requireNonNull(this.noModel, "noModel"),
                    Objects.requireNonNull(this.releaseRepositories, "releaseRepositories"),
                    Objects.requireNonNull(this.wholeProject, "wholeProject"),
                    this.issue,
                    this.analysis);
        }
    }
}
