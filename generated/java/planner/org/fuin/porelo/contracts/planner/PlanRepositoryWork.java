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
 * @param goesOnIn The standing tasks this repository's rework goes on in, by their container names,
 *     as Porelo answered when the work was proposed; more than one where its issues were built by
 *     different tasks. In a proposal alone: absent in a run's record, and never read from an order.
 *     Absent where the work starts in new tasks, and where Porelo gave no whole answer.
 */
public record PlanRepositoryWork(
        String repository, List<String> issues, PlanWorker main, @Nullable List<String> goesOnIn)
        implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanRepositoryWork> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String repository = members_.required("repository", Shapes.TEXT);
                        final List<String> issues =
                                members_.required("issues", Shapes.list(Shapes.TEXT));
                        final PlanWorker main = members_.required("main", PlanWorker.SHAPE);
                        final List<String> goesOnIn =
                                members_.optional("goesOnIn", Shapes.list(Shapes.TEXT));
                        if (!members_.sound()
                                || repository == null
                                || issues == null
                                || main == null) {
                            return null;
                        }
                        return new PlanRepositoryWork(repository, issues, main, goesOnIn);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanRepositoryWork {
        Objects.requireNonNull(repository, "repository");
        issues = List.copyOf(issues);
        Objects.requireNonNull(main, "main");
        goesOnIn = goesOnIn == null ? null : List.copyOf(goesOnIn);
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
        if (this.goesOnIn != null) {
            document.put("goesOnIn", this.goesOnIn);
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
                .repository(this.repository)
                .issues(this.issues)
                .main(this.main)
                .goesOnIn(this.goesOnIn);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanRepositoryWork[repository, issues, main, goesOnIn]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param repository As {@link PlanRepositoryWork#repository}.
     * @param issues As {@link PlanRepositoryWork#issues}.
     * @param main As {@link PlanRepositoryWork#main}.
     * @param goesOnIn As {@link PlanRepositoryWork#goesOnIn}.
     */
    public record Draft(
            @Nullable String repository,
            @Nullable List<@Nullable String> issues,
            PlanWorker.@Nullable Draft main,
            @Nullable List<@Nullable String> goesOnIn) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("repository", Shapes.TEXT),
                                        members_.required("issues", Shapes.draftList(Shapes.TEXT)),
                                        members_.required("main", PlanWorker.Draft.SHAPE),
                                        members_.optional(
                                                "goesOnIn", Shapes.draftList(Shapes.TEXT))));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null, null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanRepositoryWork.Draft[repository, issues, main, goesOnIn]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String repository;
        private @Nullable List<String> issues;
        private @Nullable PlanWorker main;
        private @Nullable List<String> goesOnIn;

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
         * Sets goesOnIn.
         *
         * @param value The value, or {@code null} for none.
         * @return This builder.
         */
        public Builder goesOnIn(final @Nullable List<String> value) {
            this.goesOnIn = value;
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
                    this.goesOnIn);
        }
    }
}
