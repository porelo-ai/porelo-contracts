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
 * The work mode the person chose for one story, or one issue of no story, of a draft.
 *
 * @param run The story's id, or the issue's id for an issue of no story.
 * @param mode One of the modes the draft answer offers for the run.
 */
public record PlanDraftModeChoice(String run, String mode) implements WireRecord {

    /** How it is read. */
    public static final Shape<PlanDraftModeChoice> SHAPE =
            Shapes.object(
                    members_ -> {
                        final String run = members_.required("run", Shapes.TEXT);
                        final String mode = members_.required("mode", Shapes.TEXT);
                        if (!members_.sound() || run == null || mode == null) {
                            return null;
                        }
                        return new PlanDraftModeChoice(run, mode);
                    });

    /** Refuses a missing member and copies the lists. */
    public PlanDraftModeChoice {
        Objects.requireNonNull(run, "run");
        Objects.requireNonNull(mode, "mode");
    }

    /**
     * Reads a document already parsed.
     *
     * @param document What Json parsed.
     * @return The record or every fault.
     */
    public static Reading<PlanDraftModeChoice> read(final @Nullable Object document) {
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
        document.put("run", this.run);
        document.put("mode", this.mode);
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
        return new Builder().run(this.run).mode(this.mode);
    }

    /** Names the members, never a value. */
    @Override
    public String toString() {
        return "PlanDraftModeChoice[run, mode]";
    }

    /**
     * What could be read; a member is absent when it was missing or unreadable, and the faults say
     * which.
     *
     * @param run As {@link PlanDraftModeChoice#run}.
     * @param mode As {@link PlanDraftModeChoice#mode}.
     */
    public record Draft(@Nullable String run, @Nullable String mode) {

        /** How it is read. */
        public static final Shape<Draft> SHAPE =
                Shapes.object(
                        members_ ->
                                new Draft(
                                        members_.required("run", Shapes.TEXT),
                                        members_.required("mode", Shapes.TEXT)));

        /** The draft with nothing in it. */
        public static final Draft EMPTY = new Draft(null, null);

        /** Names the members, never a value. */
        @Override
        public String toString() {
            return "PlanDraftModeChoice.Draft[run, mode]";
        }
    }

    /** Builds the record. */
    public static final class Builder {
        private @Nullable String run;
        private @Nullable String mode;

        private Builder() {}

        /**
         * Sets run.
         *
         * @param value The value.
         * @return This builder.
         */
        public Builder run(final String value) {
            this.run = value;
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
         * Builds the record.
         *
         * @return The record.
         * @throws NullPointerException If a required member is not set; it names the member.
         */
        public PlanDraftModeChoice build() {
            return new PlanDraftModeChoice(
                    Objects.requireNonNull(this.run, "run"),
                    Objects.requireNonNull(this.mode, "mode"));
        }
    }
}
