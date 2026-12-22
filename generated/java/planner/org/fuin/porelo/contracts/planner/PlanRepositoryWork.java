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
 * The record PlanRepositoryWork.
 *
 * @param repository The name of a project or a repository.
 * @param issues The proposal's issue identities in order; immutable at acceptance.
 * @param main The member main.
 * @param subAgents The member subAgents.
 */
public record PlanRepositoryWork(
        String repository, List<String> issues, PlanWorker main, List<PlanAssignment> subAgents)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanRepositoryWork> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final List<String> issues =
                                members_.required("issues", Shapes.list(Shapes.TEXT));
                        final PlanWorker main = members_.required("main", PlanWorker.SHAPE);
                        final List<PlanAssignment> subAgents =
                                members_.required("subAgents", Shapes.list(PlanAssignment.SHAPE));
                        if (!members_.sound()
                                || repository == null
                                || issues == null
                                || main == null
                                || subAgents == null) {
                            return null;
                        }
                        return new PlanRepositoryWork(repository, issues, main, subAgents);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanRepositoryWork {
        Objects.requireNonNull(repository, "repository");
        issues = List.copyOf(issues);
        Objects.requireNonNull(main, "main");
        subAgents = List.copyOf(subAgents);
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanRepositoryWork> read(final @Nullable Object document) {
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
        document.put("repository", this.repository);
        document.put("issues", this.issues);
        document.put("main", this.main.toDocument());
        document.put("subAgents", Shapes.each(this.subAgents, each1 -> each1.toDocument()));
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
                .repository(this.repository)
                .issues(this.issues)
                .main(this.main)
                .subAgents(this.subAgents);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanRepositoryWork[repository, issues, main, subAgents]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param repository As {@link PlanRepositoryWork#repository}.
     * @param issues As {@link PlanRepositoryWork#issues}.
     * @param main As {@link PlanRepositoryWork#main}.
     * @param subAgents As {@link PlanRepositoryWork#subAgents}.
     */
    public record Draft(
            @Nullable String repository,
            @Nullable List<@Nullable String> issues,
            PlanWorker.@Nullable Draft main,
            @Nullable List<PlanAssignment.@Nullable Draft> subAgents) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("repository", Shapes.TEXT),
                                        members_.required("issues", Shapes.draftList(Shapes.TEXT)),
                                        members_.required("main", PlanWorker.Draft.SHAPE),
                                        members_.required(
                                                "subAgents",
                                                Shapes.draftList(PlanAssignment.Draft.SHAPE))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanRepositoryWork.Draft[repository, issues, main, subAgents]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String repository;
        private @Nullable List<String> issues;
        private @Nullable PlanWorker main;
        private @Nullable List<PlanAssignment> subAgents;

        private Builder() {}

        /**
         * Sets repository.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder repository(final String value) {
            this.repository = value;
            return this;
        }

        /**
         * Sets issues.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder issues(final List<String> value) {
            this.issues = value;
            return this;
        }

        /**
         * Sets main.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder main(final PlanWorker value) {
            this.main = value;
            return this;
        }

        /**
         * Sets subAgents.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder subAgents(final List<PlanAssignment> value) {
            this.subAgents = value;
            return this;
        }

        /**
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanRepositoryWork build() {
            return new PlanRepositoryWork(
                    Objects.requireNonNull(this.repository, "repository"),
                    Objects.requireNonNull(this.issues, "issues"),
                    Objects.requireNonNull(this.main, "main"),
                    Objects.requireNonNull(this.subAgents, "subAgents"));
        }
    }
}
